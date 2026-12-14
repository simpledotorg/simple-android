package org.simple.clinic.bp.entry

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import io.github.inflationx.viewpump.ViewPumpContextWrapper
import io.reactivex.Observable
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.ClinicApp
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.bp.entry.BloodPressureEntrySheet.ScreenType.BP_ENTRY
import org.simple.clinic.bp.entry.BloodPressureEntrySheet.ScreenType.DATE_ENTRY
import org.simple.clinic.bp.entry.OpenAs.New
import org.simple.clinic.bp.entry.OpenAs.Update
import org.simple.clinic.bp.entry.compose.BloodPressureEntryField
import org.simple.clinic.bp.entry.compose.BloodPressureEntryFocusRequest
import org.simple.clinic.bp.entry.compose.BloodPressureEntrySheetView
import org.simple.clinic.bp.entry.confirmremovebloodpressure.ConfirmRemoveBloodPressureDialog
import org.simple.clinic.bp.entry.confirmremovebloodpressure.ConfirmRemoveBloodPressureDialog.RemoveBloodPressureListener
import org.simple.clinic.bp.entry.di.BloodPressureEntryComponent
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.di.DateFormatter
import org.simple.clinic.di.DateFormatter.Type.Day
import org.simple.clinic.di.DateFormatter.Type.FullYear
import org.simple.clinic.di.DateFormatter.Type.Month
import org.simple.clinic.di.InjectorProviderContextWrapper
import org.simple.clinic.feature.Features
import org.simple.clinic.mobius.MobiusDelegate
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UserInputDatePaddingCharacter
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.util.withLocale
import org.simple.clinic.util.wrap
import org.simple.clinic.widgets.BottomSheetActivity
import org.simple.clinic.widgets.ScreenDestroyed
import org.simple.clinic.widgets.UiEvent
import org.simple.clinic.widgets.ageanddateofbirth.UserInputDateValidator
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

class BloodPressureEntrySheet : BottomSheetActivity(), BloodPressureEntryUi, RemoveBloodPressureListener {

  @Inject
  @Named("full_date")
  lateinit var dateFormatter: DateTimeFormatter

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var features: Features

  private val screenDestroys = PublishSubject.create<ScreenDestroyed>()

  enum class ScreenType {
    BP_ENTRY,
    DATE_ENTRY
  }

  companion object {
    private const val KEY_OPEN_AS = "openAs"
    private const val EXTRA_WAS_BP_SAVED = "wasBpSaved"
    private const val KEY_SYSTOLIC = "systolic"
    private const val KEY_DIASTOLIC = "diastolic"
    private const val KEY_DAY = "day"
    private const val KEY_MONTH = "month"
    private const val KEY_YEAR = "year"

    fun intentForNewBp(context: Context, patientUuid: UUID): Intent {
      return Intent(context, BloodPressureEntrySheet::class.java)
          .putExtra(KEY_OPEN_AS, New(patientUuid))
    }

    fun intentForUpdateBp(context: Context, bloodPressureMeasurementUuid: UUID): Intent {
      return Intent(context, BloodPressureEntrySheet::class.java)
          .putExtra(KEY_OPEN_AS, Update(bloodPressureMeasurementUuid))
    }

    fun wasBloodPressureSaved(data: Intent): Boolean {
      return data.getBooleanExtra(EXTRA_WAS_BP_SAVED, false)
    }
  }

  @Inject
  lateinit var userInputDatePaddingCharacter: UserInputDatePaddingCharacter

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var userTimeZone: ZoneId

  @Inject
  lateinit var dateValidator: UserInputDateValidator

  @Inject
  lateinit var effectHandlerFactory: BloodPressureEntryEffectHandler.Factory

  @Inject
  @DateFormatter(Day)
  lateinit var dayDateFormatter: DateTimeFormatter

  @Inject
  @DateFormatter(Month)
  lateinit var monthDateFormatter: DateTimeFormatter

  @Inject
  @DateFormatter(FullYear)
  lateinit var fullYearDateFormatter: DateTimeFormatter

  private lateinit var component: BloodPressureEntryComponent

  private val uiRenderer = BloodPressureEntryUiRenderer(this)

  private val delegate by unsafeLazy {
    val openAs = intent.extras!!.getParcelable<OpenAs>(KEY_OPEN_AS)!!
    val defaultModel = BloodPressureEntryModel.create(openAs, LocalDate.now(userClock).year)

    MobiusDelegate.forActivity(
        events.ofType(),
        defaultModel,
        BloodPressureEntryUpdate(dateValidator, LocalDate.now(userTimeZone), userInputDatePaddingCharacter),
        effectHandlerFactory.create(this).build(),
        BloodPressureEntryInit(),
        uiRenderer::render
    )
  }

  private val composeUiEvents = PublishSubject.create<UiEvent>()
  private val systolicTextChanges = BehaviorSubject.createDefault("")
  private val diastolicTextChanges = BehaviorSubject.createDefault("")
  private val dayTextChanges = BehaviorSubject.createDefault("")
  private val monthTextChanges = BehaviorSubject.createDefault("")
  private val yearTextChanges = BehaviorSubject.createDefault("")
  private val screenTypeChanges = BehaviorSubject.createDefault(BP_ENTRY)

  private val events: Observable<UiEvent> by unsafeLazy {
    Observable.mergeArray(
        systolicTextChanges.map(::SystolicChanged),
        diastolicTextChanges.map(::DiastolicChanged),
        composeUiEvents,
        screenTypeChanges.map(::ScreenChanged),
        dayTextChanges.map(::DayChanged),
        monthTextChanges.map(::MonthChanged),
        yearTextChanges.map(::YearChanged)
    )
        .compose(ReportAnalyticsEvents())
        .share()
  }

  private var screenType by mutableStateOf(BP_ENTRY)
  private var systolic by mutableStateOf(TextFieldValue(""))
  private var diastolic by mutableStateOf(TextFieldValue(""))
  private var day by mutableStateOf(TextFieldValue(""))
  private var month by mutableStateOf(TextFieldValue(""))
  private var year by mutableStateOf(TextFieldValue(""))
  private var showEnterBloodPressureTitle by mutableStateOf(false)
  private var showEditBloodPressureTitle by mutableStateOf(false)
  private var showRemoveButton by mutableStateOf(false)
  private var isRemoveButtonEnabled by mutableStateOf(true)
  private var showProgress by mutableStateOf(false)
  private var bpError by mutableStateOf<String?>(null)
  private var bpDate by mutableStateOf("")
  private var dateError by mutableStateOf<String?>("")
  private var focusRequest by mutableStateOf<BloodPressureEntryFocusRequest?>(null)
  private var focusRequestCount = 0L

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    restoreTextFields(savedInstanceState)
    requestFocus(BloodPressureEntryField.SYSTOLIC)

    val composeView = ComposeView(this).apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          BloodPressureEntrySheetView(
              screenType = screenType,
              systolic = systolic,
              diastolic = diastolic,
              day = day,
              month = month,
              year = year,
              showEnterBloodPressureTitle = showEnterBloodPressureTitle,
              showEditBloodPressureTitle = showEditBloodPressureTitle,
              showRemoveButton = showRemoveButton,
              isRemoveButtonEnabled = isRemoveButtonEnabled,
              showProgress = showProgress,
              bpError = bpError,
              bpDate = bpDate,
              dateError = dateError,
              focusRequest = focusRequest,
              onFocusRequestHandled = { focusRequest = null },
              onSystolicChange = { systolic = updateTextField(systolic, it, systolicTextChanges) },
              onDiastolicChange = { diastolic = updateTextField(diastolic, it, diastolicTextChanges) },
              onDiastolicBackspace = { composeUiEvents.onNext(DiastolicBackspaceClicked) },
              onDayChange = { day = updateTextField(day, it, dayTextChanges) },
              onMonthChange = { month = updateTextField(month, it, monthTextChanges) },
              onYearChange = { year = updateTextField(year, it, yearTextChanges) },
              onDoneClick = { composeUiEvents.onNext(SaveClicked) },
              onRemoveClick = { composeUiEvents.onNext(RemoveBloodPressureClicked) },
              onChangeDateClick = { composeUiEvents.onNext(ChangeDateClicked) },
              onBackClick = { composeUiEvents.onNext(ShowBpClicked) },
              onHardwareBackPress = { composeUiEvents.onNext(BackPressed) }
          )
        }
      }
    }
    setContentView(composeView)

    delegate.onRestoreInstanceState(savedInstanceState)
  }

  override fun attachBaseContext(baseContext: Context) {
    setupDiGraph()

    val wrappedContext = baseContext
        .wrap { InjectorProviderContextWrapper.wrap(it, component) }
        .wrap { ViewPumpContextWrapper.wrap(it) }

    super.attachBaseContext(wrappedContext)
    applyOverrideConfiguration(Configuration())
  }

  override fun applyOverrideConfiguration(overrideConfiguration: Configuration) {
    super.applyOverrideConfiguration(overrideConfiguration.withLocale(locale, features))
  }

  private fun setupDiGraph() {
    component = ClinicApp.appComponent
        .bloodPressureEntryComponent()
        .create(activity = this)

    component.inject(this)
  }

  override fun onStart() {
    super.onStart()
    delegate.start()
  }

  override fun onStop() {
    delegate.stop()
    super.onStop()
  }

  override fun onSaveInstanceState(outState: Bundle) {
    delegate.onSaveInstanceState(outState)
    outState.putString(KEY_SYSTOLIC, systolic.text)
    outState.putString(KEY_DIASTOLIC, diastolic.text)
    outState.putString(KEY_DAY, day.text)
    outState.putString(KEY_MONTH, month.text)
    outState.putString(KEY_YEAR, year.text)
    super.onSaveInstanceState(outState)
  }

  override fun onDestroy() {
    screenDestroys.onNext(ScreenDestroyed)
    super.onDestroy()
  }

  override fun onBackgroundClick() {
    if (systolic.text.isBlank() && diastolic.text.isBlank()) {
      super.onBackgroundClick()
    }
  }

  override fun changeFocusToDiastolic() {
    requestFocus(BloodPressureEntryField.DIASTOLIC)
  }

  override fun changeFocusToSystolic() {
    requestFocus(BloodPressureEntryField.SYSTOLIC)
  }

  override fun setBpSavedResultAndFinish() {
    markBpAsSavedAndFinish()
  }

  override fun hideBpErrorMessage() {
    bpError = null
  }

  override fun showSystolicLessThanDiastolicError() {
    showBpErrorMessage(getString(R.string.bloodpressureentry_error_systolic_more))
  }

  override fun showSystolicLowError() {
    showBpErrorMessage(getString(R.string.bloodpressureentry_error_systolic_70))
  }

  override fun showSystolicHighError() {
    showBpErrorMessage(getString(R.string.bloodpressureentry_error_systolic_300))
  }

  override fun showDiastolicLowError() {
    showBpErrorMessage(getString(R.string.bloodpressureentry_error_diastolic_40))
  }

  override fun showDiastolicHighError() {
    showBpErrorMessage(getString(R.string.bloodpressureentry_error_diastolic_180))
  }

  override fun showSystolicEmptyError() {
    showBpErrorMessage(getString(R.string.bloodpressureentry_error_systolic_empty))
  }

  override fun showDiastolicEmptyError() {
    showBpErrorMessage(getString(R.string.bloodpressureentry_error_diastolic_empty))
  }

  override fun setSystolic(systolic: String) {
    this.systolic = setTextField(systolic, systolicTextChanges)
  }

  override fun setDiastolic(diastolic: String) {
    this.diastolic = setTextField(diastolic, diastolicTextChanges)
  }

  override fun showRemoveBpButton() {
    showRemoveButton = true
    isRemoveButtonEnabled = true
  }

  override fun hideRemoveBpButton() {
    showRemoveButton = false
    isRemoveButtonEnabled = false
  }

  override fun showEnterNewBloodPressureTitle() {
    showEnterBloodPressureTitle = true
  }

  override fun showEditBloodPressureTitle() {
    showEditBloodPressureTitle = true
  }

  override fun showConfirmRemoveBloodPressureDialog(uuid: UUID) {
    ConfirmRemoveBloodPressureDialog.show(uuid, supportFragmentManager)
  }

  override fun showBpEntryScreen() {
    showScreen(BP_ENTRY)
    requestFocus(BloodPressureEntryField.SYSTOLIC)
  }

  override fun showDateEntryScreen() {
    showScreen(DATE_ENTRY)
    requestFocus(BloodPressureEntryField.YEAR)
  }

  override fun showInvalidDateError() {
    dateError = getString(R.string.bloodpressureentry_error_date_invalid_pattern)
  }

  override fun showDateIsInFutureError() {
    dateError = getString(R.string.bloodpressureentry_error_date_is_in_future)
  }

  override fun hideDateErrorMessage() {
    dateError = null
  }

  override fun setDateOnInputFields(date: LocalDate) {
    day = setTextField(dayDateFormatter.format(date), dayTextChanges)
    month = setTextField(monthDateFormatter.format(date), monthTextChanges)
    year = setTextField(fullYearDateFormatter.format(date), yearTextChanges)
  }

  override fun showBpDate(date: LocalDate) {
    bpDate = dateFormatter.format(date)
  }

  override fun dismiss() {
    finish()
  }

  override fun showProgress() {
    showProgress = true
    showRemoveButton = false
  }

  override fun hideProgress() {
    showProgress = false
    if (isRemoveButtonEnabled)
      showRemoveButton = true
  }

  override fun onBloodPressureRemoved() {
    markBpAsSavedAndFinish()
  }

  private fun markBpAsSavedAndFinish() {
    val intent = Intent()
    intent.putExtra(EXTRA_WAS_BP_SAVED, true)
    setResult(Activity.RESULT_OK, intent)
    finish()
  }

  private fun showBpErrorMessage(message: String) {
    bpError = message
  }

  private fun showScreen(screenType: ScreenType) {
    this.screenType = screenType
    screenTypeChanges.onNext(screenType)
  }

  private fun requestFocus(field: BloodPressureEntryField) {
    focusRequest = BloodPressureEntryFocusRequest(field = field, id = focusRequestCount++)
  }

  private fun updateTextField(
      current: TextFieldValue,
      updated: TextFieldValue,
      textChanges: BehaviorSubject<String>
  ): TextFieldValue {
    if (updated.text != current.text) {
      textChanges.onNext(updated.text)
    }
    return updated
  }

  private fun setTextField(
      text: String,
      textChanges: BehaviorSubject<String>
  ): TextFieldValue {
    textChanges.onNext(text)
    return TextFieldValue(text = text, selection = TextRange(text.length))
  }

  private fun restoreTextFields(savedInstanceState: Bundle?) {
    if (savedInstanceState == null) return

    systolic = setTextField(savedInstanceState.getString(KEY_SYSTOLIC).orEmpty(), systolicTextChanges)
    diastolic = setTextField(savedInstanceState.getString(KEY_DIASTOLIC).orEmpty(), diastolicTextChanges)
    day = setTextField(savedInstanceState.getString(KEY_DAY).orEmpty(), dayTextChanges)
    month = setTextField(savedInstanceState.getString(KEY_MONTH).orEmpty(), monthTextChanges)
    year = setTextField(savedInstanceState.getString(KEY_YEAR).orEmpty(), yearTextChanges)
  }
}
