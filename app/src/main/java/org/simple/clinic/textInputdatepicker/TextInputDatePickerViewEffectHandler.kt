package org.simple.clinic.textInputdatepicker

import org.simple.clinic.mobius.ViewEffectsHandler
import org.simple.clinic.textInputdatepicker.TextInputDatePickerEffect.DismissSheet
import org.simple.clinic.textInputdatepicker.TextInputDatePickerEffect.HideDateErrorMessage
import org.simple.clinic.textInputdatepicker.TextInputDatePickerEffect.SetDateOnInputFields
import org.simple.clinic.textInputdatepicker.TextInputDatePickerEffect.ShowDateValidationError
import org.simple.clinic.textInputdatepicker.TextInputDatePickerEffect.UserEnteredDateSelected
import org.simple.clinic.textInputdatepicker.TextInputDatePickerValidator.Result.NotValid.DateIsInPast
import org.simple.clinic.textInputdatepicker.TextInputDatePickerValidator.Result.NotValid.InvalidPattern
import org.simple.clinic.textInputdatepicker.TextInputDatePickerValidator.Result.NotValid.MaximumAllowedDateRange
import org.simple.clinic.textInputdatepicker.TextInputDatePickerValidator.Result.Valid
import org.simple.clinic.util.exhaustive

class TextInputDatePickerViewEffectHandler(
    private val uiActions: TextInputDatePickerUiActions
) : ViewEffectsHandler<TextInputDatePickerViewEffect> {

  override fun handle(viewEffect: TextInputDatePickerViewEffect) {
    when (viewEffect) {
      DismissSheet -> uiActions.dismissSheet()
      HideDateErrorMessage -> uiActions.hideErrorMessage()
      is ShowDateValidationError -> showDateValidationErrors(viewEffect)
      is UserEnteredDateSelected -> uiActions.userEnteredDateSelected(viewEffect.userEnteredDate)
      is SetDateOnInputFields -> uiActions.setDateOnInputFields(viewEffect.date)
    }.exhaustive()
  }

  private fun showDateValidationErrors(effect: ShowDateValidationError) {
    when (val dateValidation = effect.dateValidation) {
      is InvalidPattern -> uiActions.showInvalidDateError()
      is DateIsInPast -> uiActions.showDateIsInPastError()
      is MaximumAllowedDateRange -> uiActions.showMaximumDateRangeError()
      is Valid -> throw IllegalStateException("Date validation error cannot be $dateValidation")
    }.exhaustive()
  }
}
