package org.simple.clinic.textInputdatepicker

import org.simple.clinic.textInputdatepicker.TextInputDatePickerValidator.Result
import java.time.LocalDate

sealed class TextInputDatePickerEffect {

  data object DismissSheet : TextInputDatePickerViewEffect()

  data object HideDateErrorMessage : TextInputDatePickerViewEffect()

  data class ShowDateValidationError(val dateValidation: Result) : TextInputDatePickerViewEffect()

  data class UserEnteredDateSelected(val userEnteredDate: LocalDate) : TextInputDatePickerViewEffect()

  data class SetDateOnInputFields(val date: LocalDate) : TextInputDatePickerViewEffect()

  data class PrefilledDate(val date: LocalDate?) : TextInputDatePickerEffect()
}

sealed class TextInputDatePickerViewEffect : TextInputDatePickerEffect()
