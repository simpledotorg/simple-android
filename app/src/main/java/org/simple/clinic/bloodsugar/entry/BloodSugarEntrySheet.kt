package org.simple.clinic.bloodsugar.entry

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.fragment.app.Fragment
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.bloodsugar.BloodSugarMeasurementType
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference.Mg
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference.Mmol
import org.simple.clinic.bloodsugar.Fasting
import org.simple.clinic.bloodsugar.HbA1c
import org.simple.clinic.bloodsugar.PostPrandial
import org.simple.clinic.bloodsugar.Random
import org.simple.clinic.bloodsugar.Unknown
import org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet.ScreenType.BLOOD_SUGAR_ENTRY
import org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet.ScreenType.DATE_ENTRY
import org.simple.clinic.bloodsugar.entry.OpenAs.New
import org.simple.clinic.bloodsugar.entry.OpenAs.Update
import org.simple.clinic.bloodsugar.entry.compose.BloodSugarEntrySheetView
import org.simple.clinic.bloodsugar.entry.confirmremovebloodsugar.ConfirmRemoveBloodSugarDialog
import org.simple.clinic.bloodsugar.unitselection.BloodSugarUnitSelectionDialog
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.SheetBloodSugarEntryBinding
import org.simple.clinic.di.DateFormatter
import org.simple.clinic.di.DateFormatter.Type.Day
import org.simple.clinic.di.DateFormatter.Type.FullYear
import org.simple.clinic.di.DateFormatter.Type.Month
import org.simple.clinic.di.injector
import org.simple.clinic.feature.Features
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseBottomSheet
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UserInputDatePaddingCharacter
import org.simple.clinic.util.setFragmentResultListener
import org.simple.clinic.widgets.UiEvent
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

class BloodSugarEntrySheet : BaseBottomSheet<
    BloodSugarEntrySheet.Key,
    SheetBloodSugarEntryBinding,
    BloodSugarEntryModel,
    BloodSugarEntryEvent,
    BloodSugarEntryEffect,
    BloodSugarEntryViewEffect>(), BloodSugarEntryUi, BloodSugarEntryUiActions {

  companion object {
    private const val KEY_BLOOD_SUGAR_READING = "org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet.KEY_BLOOD_SUGAR_READING"
    private const val KEY_DAY = "org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet.KEY_DAY"
    private const val KEY_MONTH = "org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet.KEY_MONTH"
    private const val KEY_YEAR = "org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet.KEY_YEAR"
  }

  enum class ScreenType {
    BLOOD_SUGAR_ENTRY,
    DATE_ENTRY
  }

  @Inject
  @Named("full_date")
  lateinit var dateFormatter: DateTimeFormatter

  @Inject
  lateinit var userInputDatePaddingCharacter: UserInputDatePaddingCharacter

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var userTimeZone: ZoneId

  @Inject
  lateinit var bloodSugarEntryUpdate: BloodSugarEntryUpdate.Factory

  @Inject
  lateinit var bloodSugarEntryEffectHandler: BloodSugarEntryEffectHandler.Factory

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var features: Features

  @Inject
  @DateFormatter(Day)
  lateinit var dayDateFormatter: DateTimeFormatter

  @Inject
  @DateFormatter(Month)
  lateinit var monthDateFormatter: DateTimeFormatter

  @Inject
  @DateFormatter(FullYear)
  lateinit var fullYearDateFormatter: DateTimeFormatter

  @Inject
  lateinit var router: Router

  private val composeUiEvents = PublishSubject.create<UiEvent>()
  private val bloodSugarTextChanges = PublishSubject.create<String>()
  private val dayTextChanges = PublishSubject.create<String>()
  private val monthTextChanges = PublishSubject.create<String>()
  private val yearTextChanges = PublishSubject.create<String>()
  private val screenTypeChanges = BehaviorSubject.createDefault(BLOOD_SUGAR_ENTRY)

  private var activeScreen by mutableStateOf(BLOOD_SUGAR_ENTRY)
  private var title by mutableStateOf("")
  private var isEditing by mutableStateOf(false)
  private var showRemoveButton by mutableStateOf(false)
  private var bloodSugarReading by mutableStateOf(TextFieldValue(""))
  private var isDecimalInput by mutableStateOf(false)
  private var unitButtonText by mutableIntStateOf(R.string.bloodsugarentry_mg_dl)
  private var unitLabelText by mutableIntStateOf(R.string.bloodsugarentry_mg_dl)
  private var showUnitLabel by mutableStateOf(false)
  private var showUnitButton by mutableStateOf(true)
  private var bloodSugarError by mutableStateOf<String?>(null)
  private var bloodSugarDate by mutableStateOf("")
  private var showProgress by mutableStateOf(false)
  private var day by mutableStateOf(TextFieldValue(""))
  private var month by mutableStateOf(TextFieldValue(""))
  private var year by mutableStateOf(TextFieldValue(""))
  private var dateError by mutableStateOf<String?>(null)

  override fun defaultModel() = BloodSugarEntryModel
      .create(LocalDate.now(userClock).year, screenKey.openAs)

  override fun bindView(inflater: LayoutInflater, container: ViewGroup?) = SheetBloodSugarEntryBinding
      .inflate(inflater, container, false)

  override fun uiRenderer() = BloodSugarEntryUiRenderer(this)

  override fun events() = Observable
      .mergeArray<UiEvent>(
          bloodSugarTextChanges(),
          composeUiEvents,
          screenTypeChanges.map(::ScreenChanged),
          dayTextChanges(),
          monthTextChanges(),
          yearTextChanges()
      )
      .compose(ReportAnalyticsEvents())
      .cast<BloodSugarEntryEvent>()

  override fun createInit() = BloodSugarEntryInit()

  override fun createUpdate() = bloodSugarEntryUpdate
      .create(LocalDate.now(userTimeZone))

  override fun createEffectHandler(viewEffectsConsumer: Consumer<BloodSugarEntryViewEffect>) = bloodSugarEntryEffectHandler
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun viewEffectsHandler() = BloodSugarEntryViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    savedInstanceState?.let(::restoreTextFields)
    setFragmentResultListener(RemoveBloodSugar) { _, result ->
      if (result is Succeeded) {
        onBloodSugarRemoved()
      }
    }
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          BloodSugarEntrySheetView(
              activeScreen = activeScreen,
              title = title,
              isEditing = isEditing,
              showRemoveButton = showRemoveButton,
              bloodSugarReading = bloodSugarReading,
              isDecimalInput = isDecimalInput,
              unitButtonText = if (showUnitButton) unitButtonText else null,
              unitLabel = if (showUnitLabel) unitLabelText else null,
              bloodSugarError = bloodSugarError,
              bloodSugarDate = bloodSugarDate,
              showProgress = showProgress,
              day = day,
              month = month,
              year = year,
              dateError = dateError,
              onBloodSugarReadingChange = { bloodSugarReading = updateText(bloodSugarReading, it, bloodSugarTextChanges) },
              onDayChange = { day = updateText(day, it, dayTextChanges) },
              onMonthChange = { month = updateText(month, it, monthTextChanges) },
              onYearChange = { year = updateText(year, it, yearTextChanges) },
              onSaveClick = { composeUiEvents.onNext(SaveClicked) },
              onUnitButtonClick = { composeUiEvents.onNext(BloodSugarReadingUnitButtonClicked) },
              onChangeDateClick = { composeUiEvents.onNext(ChangeDateClicked) },
              onDateBackClick = { composeUiEvents.onNext(ShowBloodSugarEntryClicked) },
              onRemoveClick = { composeUiEvents.onNext(RemoveBloodSugarClicked) },
              onHardwareBackPress = { composeUiEvents.onNext(BackPressed) }
          )
        }
      }
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_BLOOD_SUGAR_READING, bloodSugarReading.text)
    outState.putString(KEY_DAY, day.text)
    outState.putString(KEY_MONTH, month.text)
    outState.putString(KEY_YEAR, year.text)
  }

  private fun restoreTextFields(savedInstanceState: Bundle) {
    bloodSugarReading = textFieldValueWithCursorAtEnd(savedInstanceState.getString(KEY_BLOOD_SUGAR_READING).orEmpty())
    day = textFieldValueWithCursorAtEnd(savedInstanceState.getString(KEY_DAY).orEmpty())
    month = textFieldValueWithCursorAtEnd(savedInstanceState.getString(KEY_MONTH).orEmpty())
    year = textFieldValueWithCursorAtEnd(savedInstanceState.getString(KEY_YEAR).orEmpty())
  }

  private fun bloodSugarTextChanges() = Observable
      .defer { bloodSugarTextChanges.startWith(bloodSugarReading.text) }
      .map(::BloodSugarChanged)

  private fun dayTextChanges() = Observable
      .defer { dayTextChanges.startWith(day.text) }
      .map(::DayChanged)

  private fun monthTextChanges() = Observable
      .defer { monthTextChanges.startWith(month.text) }
      .map(::MonthChanged)

  private fun yearTextChanges() = Observable
      .defer { yearTextChanges.startWith(year.text) }
      .map(::YearChanged)

  private fun updateText(
      currentValue: TextFieldValue,
      newValue: TextFieldValue,
      textChanges: PublishSubject<String>
  ): TextFieldValue {
    if (newValue.text != currentValue.text) {
      textChanges.onNext(newValue.text)
    }
    return newValue
  }

  private fun setTextAndCursor(
      text: String,
      textChanges: PublishSubject<String>
  ): TextFieldValue {
    textChanges.onNext(text)
    return textFieldValueWithCursorAtEnd(text)
  }

  private fun textFieldValueWithCursorAtEnd(text: String) = TextFieldValue(
      text = text,
      selection = TextRange(text.length)
  )

  private fun changeScreen(screenType: ScreenType) {
    activeScreen = screenType
    screenTypeChanges.onNext(screenType)
  }

  override fun setBloodSugarSavedResultAndFinish() {
    router.pop()
  }

  override fun hideBloodSugarErrorMessage() {
    bloodSugarError = null
  }

  override fun showBloodSugarEmptyError() {
    showBloodSugarErrorMessage(getString(R.string.bloodsugarentry_error_empty))
  }

  override fun showBloodSugarHighError(
      measurementType: BloodSugarMeasurementType,
      unitPreference: BloodSugarUnitPreference
  ) {
    when (unitPreference) {
      Mg -> showBloodSugarHighErrorForMg(measurementType)
      Mmol -> showBloodSugarHighErrorForMmol(measurementType)
    }
  }

  private fun showBloodSugarHighErrorForMg(measurementType: BloodSugarMeasurementType) {
    when (measurementType) {
      Random, PostPrandial, Fasting -> showBloodSugarErrorMessage(getString(R.string.bloodsugarentry_error_higher_limit))
      HbA1c -> showBloodSugarErrorMessage(getString(R.string.bloodsugarentry_error_higher_limit_hba1c))
      is Unknown -> {
        /* no-op */
      }
    }
  }

  private fun showBloodSugarHighErrorForMmol(measurementType: BloodSugarMeasurementType) {
    when (measurementType) {
      Random, PostPrandial, Fasting -> showBloodSugarErrorMessage(getString(R.string.bloodsugarentry_error_higher_limit_mmol))
      HbA1c, is Unknown -> {
        /* no-op */
      }
    }
  }

  override fun showBloodSugarLowError(
      measurementType: BloodSugarMeasurementType,
      unitPreference: BloodSugarUnitPreference
  ) {
    when (unitPreference) {
      Mg -> showBloodSugarLowErrorForMg(measurementType)
      Mmol -> showBloodSugarLowErrorForMmol(measurementType)
    }
  }

  private fun showBloodSugarLowErrorForMg(measurementType: BloodSugarMeasurementType) {
    when (measurementType) {
      Random, PostPrandial, Fasting -> showBloodSugarErrorMessage(getString(R.string.bloodsugarentry_error_lower_limit))
      HbA1c -> showBloodSugarErrorMessage(getString(R.string.bloodsugarentry_error_lower_limit_hba1c))
      is Unknown -> {
        /* no-op */
      }
    }
  }

  private fun showBloodSugarLowErrorForMmol(measurementType: BloodSugarMeasurementType) {
    when (measurementType) {
      Random, PostPrandial, Fasting -> showBloodSugarErrorMessage(getString(R.string.bloodsugarentry_error_lower_limit_mmol))
      HbA1c, is Unknown -> {
        /* no-op */
      }
    }
  }

  override fun showBloodSugarEntryScreen() {
    changeScreen(BLOOD_SUGAR_ENTRY)
  }

  override fun showDateEntryScreen() {
    changeScreen(DATE_ENTRY)
  }

  override fun showInvalidDateError() {
    showDateErrorMessage(getString(R.string.bloodsugarentry_error_date_invalid_pattern))
  }

  override fun showDateIsInFutureError() {
    showDateErrorMessage(getString(R.string.bloodsugarentry_error_date_is_in_future))
  }

  override fun hideDateErrorMessage() {
    dateError = null
  }

  override fun setDateOnInputFields(date: LocalDate) {
    day = setTextAndCursor(dayDateFormatter.format(date), dayTextChanges)
    month = setTextAndCursor(monthDateFormatter.format(date), monthTextChanges)
    year = setTextAndCursor(fullYearDateFormatter.format(date), yearTextChanges)
  }

  override fun showBloodSugarDate(date: LocalDate) {
    bloodSugarDate = dateFormatter.format(date)
  }

  override fun showEntryTitle(measurementType: BloodSugarMeasurementType) {
    isEditing = false

    title = when (measurementType) {
      Random -> getString(R.string.bloodsugarentry_random_title)
      PostPrandial -> getString(R.string.bloodsugarentry_post_prandial_title)
      Fasting -> getString(R.string.bloodsugarentry_fasting_title)
      HbA1c -> getString(R.string.bloodsugarentry_hba1c_title)
      is Unknown -> measurementType.actualValue
    }
  }

  override fun showEditTitle(measurementType: BloodSugarMeasurementType) {
    isEditing = true

    title = when (measurementType) {
      Random -> getString(R.string.bloodsugarentry_edit_random_title)
      PostPrandial -> getString(R.string.bloodsugarentry_edit_post_prandial_title)
      Fasting -> getString(R.string.bloodsugarentry_edit_fasting_title)
      HbA1c -> getString(R.string.bloodsugarentry_edit_hba1c_title)
      is Unknown -> measurementType.actualValue
    }
  }

  override fun showProgress() {
    showProgress = true
  }

  override fun hideProgress() {
    showProgress = false
  }

  override fun setBloodSugarUnitPreferenceLabelToMmol() {
    unitButtonText = R.string.bloodsugarentry_mmol_l
  }

  override fun setBloodSugarUnitPreferenceLabelToMg() {
    unitButtonText = R.string.bloodsugarentry_mg_dl
  }

  override fun showBloodSugarUnitPreferenceButton() {
    showUnitButton = true
  }

  override fun hideBloodSugarUnitPreferenceButton() {
    showUnitButton = false
  }

  override fun showBloodSugarUnitPreferenceLabel() {
    showUnitLabel = true
  }

  override fun hideBloodSugarUnitPreferenceLabel() {
    showUnitLabel = false
  }

  override fun decimalOrNumericBloodSugarInputType() {
    isDecimalInput = true
  }

  override fun numericBloodSugarInputType() {
    isDecimalInput = false
  }

  override fun setLabelForHbA1c() {
    unitLabelText = R.string.bloodsugarentry_percentage
  }

  override fun setLabelForUnknown() {
    unitLabelText = R.string.bloodsugarentry_mg_dl
  }

  override fun showBloodSugarUnitSelectionDialog(bloodSugarUnitPreference: BloodSugarUnitPreference) {
    router.push(BloodSugarUnitSelectionDialog.Key(bloodSugarUnitPreference))
  }

  override fun showRemoveButton() {
    showRemoveButton = true
  }

  override fun hideRemoveButton() {
    showRemoveButton = false
  }

  override fun setBloodSugarReading(bloodSugarReading: String) {
    this.bloodSugarReading = setTextAndCursor(bloodSugarReading, bloodSugarTextChanges)
  }

  override fun dismiss() {
    router.pop()
  }

  override fun showConfirmRemoveBloodSugarDialog(bloodSugarMeasurementUuid: UUID) {
    router.pushExpectingResult(RemoveBloodSugar, ConfirmRemoveBloodSugarDialog.Key(bloodSugarMeasurementUuid))
  }

  private fun onBloodSugarRemoved() {
    router.pop()
  }

  private fun showBloodSugarErrorMessage(message: String) {
    bloodSugarError = message
  }

  private fun showDateErrorMessage(message: String) {
    dateError = message
  }

  @Parcelize
  data class Key(
      val openAs: OpenAs,
      override val analyticsName: String = "Blood Sugar Entry Sheet",
      override val type: ScreenType = ScreenType.Modal
  ) : ScreenKey() {

    companion object {

      fun forNewBloodSugar(
          patientUuid: UUID,
          measurementType: BloodSugarMeasurementType
      ) = Key(openAs = New(patientUuid, measurementType))

      fun forUpdateBloodSugar(
          bloodSugarMeasurementUuid: UUID,
          measurementType: BloodSugarMeasurementType
      ) = Key(Update(bloodSugarMeasurementUuid, measurementType))
    }

    override fun instantiateFragment(): Fragment {
      return BloodSugarEntrySheet()
    }
  }

  interface Injector {
    fun inject(target: BloodSugarEntrySheet)
  }

  @Parcelize
  object RemoveBloodSugar : Parcelable
}
