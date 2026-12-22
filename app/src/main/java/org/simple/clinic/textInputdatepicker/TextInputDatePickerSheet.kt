package org.simple.clinic.textInputdatepicker

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.SheetTextInputDatePickerBinding
import org.simple.clinic.datepicker.SelectedDate
import org.simple.clinic.di.DateFormatter
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseBottomSheet
import org.simple.clinic.textInputdatepicker.compose.TextInputDatePickerSheetView
import org.simple.clinic.util.UserInputDatePaddingCharacter
import org.simple.clinic.widgets.UiEvent
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class TextInputDatePickerSheet : BaseBottomSheet<
    TextInputDatePickerSheet.Key,
    SheetTextInputDatePickerBinding,
    TextInputDatePickerModel,
    TextInputDatePickerEvent,
    TextInputDatePickerEffect,
    TextInputDatePickerViewEffect>(),
    TextInputDatePickerUiActions {

  companion object {
    private const val KEY_DAY = "org.simple.clinic.textInputdatepicker.TextInputDatePickerSheet.KEY_DAY"
    private const val KEY_MONTH = "org.simple.clinic.textInputdatepicker.TextInputDatePickerSheet.KEY_MONTH"
    private const val KEY_YEAR = "org.simple.clinic.textInputdatepicker.TextInputDatePickerSheet.KEY_YEAR"
  }

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: TextInputDatePickerEffectHandler.Factory

  @Inject
  lateinit var dateValidator: TextInputDatePickerValidator

  @Inject
  lateinit var userInputDatePaddingCharacter: UserInputDatePaddingCharacter

  @Inject
  @DateFormatter(DateFormatter.Type.Day)
  lateinit var dayDateFormatter: DateTimeFormatter

  @Inject
  @DateFormatter(DateFormatter.Type.Month)
  lateinit var monthDateFormatter: DateTimeFormatter

  @Inject
  @DateFormatter(DateFormatter.Type.FullYear)
  lateinit var yearDateFormatter: DateTimeFormatter

  private val composeUiEvents = PublishSubject.create<UiEvent>()
  private val dayTextChanges = PublishSubject.create<String>()
  private val monthTextChanges = PublishSubject.create<String>()
  private val yearTextChanges = PublishSubject.create<String>()

  private var day by mutableStateOf(TextFieldValue(""))
  private var month by mutableStateOf(TextFieldValue(""))
  private var year by mutableStateOf(TextFieldValue(""))
  private var dateError by mutableStateOf<String?>(null)

  override fun defaultModel() = TextInputDatePickerModel.create(screenKey.minDate, screenKey.maxDate, screenKey.prefilledDate)

  override fun bindView(
      inflater: LayoutInflater,
      container: ViewGroup?
  ) = SheetTextInputDatePickerBinding.inflate(inflater, container, false)

  override fun events() = Observable
      .mergeArray(
          composeUiEvents,
          dayTextChanges(),
          monthTextChanges(),
          yearTextChanges()
      )
      .compose(ReportAnalyticsEvents())
      .cast<TextInputDatePickerEvent>()

  override fun createUpdate() = TextInputDatePickerUpdate(
      dateValidator = dateValidator,
      inputDatePaddingCharacter = userInputDatePaddingCharacter
  )

  override fun createInit() = TextInputDatePickerInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<TextInputDatePickerViewEffect>) = effectHandlerFactory.create(viewEffectsConsumer).build()

  override fun viewEffectsHandler() = TextInputDatePickerViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    savedInstanceState?.let(::restoreTextFields)
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_DAY, day.text)
    outState.putString(KEY_MONTH, month.text)
    outState.putString(KEY_YEAR, year.text)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          TextInputDatePickerSheetView(
              day = day,
              month = month,
              year = year,
              dateError = dateError,
              onDayChange = { newDay -> day = onTextChanged(day, newDay, dayTextChanges) },
              onMonthChange = { newMonth -> month = onTextChanged(month, newMonth, monthTextChanges) },
              onYearChange = { newYear -> year = onTextChanged(year, newYear, yearTextChanges) },
              onDoneClick = { composeUiEvents.onNext(DoneClicked) },
              onCloseClick = { composeUiEvents.onNext(DismissSheetClicked) }
          )
        }
      }
    }
  }

  private fun restoreTextFields(savedInstanceState: Bundle) {
    day = textFieldValueWithCursorAtEnd(savedInstanceState.getString(KEY_DAY).orEmpty())
    month = textFieldValueWithCursorAtEnd(savedInstanceState.getString(KEY_MONTH).orEmpty())
    year = textFieldValueWithCursorAtEnd(savedInstanceState.getString(KEY_YEAR).orEmpty())
  }

  private fun onTextChanged(
      current: TextFieldValue,
      new: TextFieldValue,
      textChanges: PublishSubject<String>
  ): TextFieldValue {
    if (new.text != current.text) {
      textChanges.onNext(new.text)
    }
    return new
  }

  private fun textFieldValueWithCursorAtEnd(text: String) = TextFieldValue(text = text, selection = TextRange(text.length))

  private fun dayTextChanges(): Observable<UiEvent> = Observable
      .defer { dayTextChanges.startWith(day.text) }
      .map(::DayChanged)

  private fun monthTextChanges(): Observable<UiEvent> = Observable
      .defer { monthTextChanges.startWith(month.text) }
      .map(::MonthChanged)

  private fun yearTextChanges(): Observable<UiEvent> = Observable
      .defer { yearTextChanges.startWith(year.text) }
      .map(::YearChanged)

  override fun dismissSheet() {
    router.pop()
  }

  override fun hideErrorMessage() {
    dateError = null
  }

  override fun showInvalidDateError() {
    dateError = getString(R.string.sheet_text_input_date_picker_enter_valid_date)
  }

  override fun showDateIsInPastError() {
    dateError = getString(R.string.sheet_text_input_date_picker_date_cannot_be_in_past)
  }

  override fun showMaximumDateRangeError() {
    dateError = getString(R.string.sheet_text_input_date_picker_date_cannot_be_after_one_year)
  }

  override fun userEnteredDateSelected(userEnteredDate: LocalDate) {
    router.popWithResult(Succeeded(SelectedDate(userEnteredDate)))
  }

  override fun setDateOnInputFields(date: LocalDate) {
    setText(dayDateFormatter.format(date), dayTextChanges) { day = it }
    setText(monthDateFormatter.format(date), monthTextChanges) { month = it }
    setText(yearDateFormatter.format(date), yearTextChanges) { year = it }
  }

  private fun setText(
      text: String,
      textChanges: PublishSubject<String>,
      update: (TextFieldValue) -> Unit
  ) {
    update(textFieldValueWithCursorAtEnd(text))
    textChanges.onNext(text)
  }

  @Parcelize
  data class Key(
      val minDate: LocalDate,
      val maxDate: LocalDate,
      val prefilledDate: LocalDate?
  ) : ScreenKey() {

    override val analyticsName = "Text Input Date Picker"

    override fun instantiateFragment() = TextInputDatePickerSheet()

    override val type = ScreenType.Modal
  }

  interface Injector {
    fun inject(target: TextInputDatePickerSheet)
  }
}
