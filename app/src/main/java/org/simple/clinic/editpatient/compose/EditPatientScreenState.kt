package org.simple.clinic.editpatient.compose

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.simple.clinic.R

@Immutable
data class EditPatientTextFields(
    val fullName: TextFieldValue = TextFieldValue(),
    val phoneNumber: TextFieldValue = TextFieldValue(),
    val age: TextFieldValue = TextFieldValue(),
    val dateOfBirth: TextFieldValue = TextFieldValue(),
    val alternativeId: TextFieldValue = TextFieldValue(),
    val streetAddress: TextFieldValue = TextFieldValue(),
    val colonyOrVillage: TextFieldValue = TextFieldValue(),
    val zone: TextFieldValue = TextFieldValue(),
    val district: TextFieldValue = TextFieldValue(),
    val state: TextFieldValue = TextFieldValue(),
)

@Immutable
data class EditPatientFieldErrors(
    val fullName: String? = null,
    val phoneNumber: String? = null,
    val age: String? = null,
    val dateOfBirth: String? = null,
    val colonyOrVillage: String? = null,
    val district: String? = null,
    val state: String? = null,
)

@Immutable
data class EditPatientFieldVisibility(
    val fullName: Boolean = true,
    val phoneNumber: Boolean = true,
    val age: Boolean = true,
    val dateOfBirth: Boolean = true,
    val dateOfBirthAndAgeSeparator: Boolean = true,
    val gender: Boolean = true,
    val female: Boolean = true,
    val male: Boolean = true,
    val transgender: Boolean = true,
    val alternativeId: Boolean = true,
    val streetAddress: Boolean = true,
    val colonyOrVillage: Boolean = true,
    val zone: Boolean = false,
    val district: Boolean = true,
    val state: Boolean = true,
)

@Immutable
data class EditPatientFieldLabels(
    @StringRes val fullName: Int = R.string.patientedit_full_name,
    @StringRes val phoneNumber: Int = R.string.patientedit_phone_number,
    @StringRes val age: Int = R.string.patientedit_age,
    @StringRes val dateOfBirth: Int = R.string.patientedit_date_of_birth_unfocused,
    @StringRes val alternativeId: Int = R.string.patientedit_bangladesh_national_id,
    @StringRes val streetAddress: Int = R.string.patientedit_street_address,
    @StringRes val colonyOrVillage: Int = R.string.patientedit_colony_or_village,
    @StringRes val zone: Int = R.string.patientedit_zone,
    @StringRes val district: Int = R.string.patientedit_district,
    @StringRes val state: Int = R.string.patientedit_state,
)

@Immutable
data class EditPatientBpPassport(
    val identifier: String,
    val isHighlighted: Boolean,
)

@Immutable
sealed interface EditPatientShrId {

  data object Hidden : EditPatientShrId

  data object AddButton : EditPatientShrId

  data class Displayed(
      val label: String,
      val identifier: String,
      val isHighlighted: Boolean,
  ) : EditPatientShrId
}

fun TextFieldValue.withText(text: String): TextFieldValue {
  if (text == this.text) return this

  val selectionStart = selection.start
  val cursor = if (selectionStart in 1..text.length) selectionStart else text.length

  return TextFieldValue(text = text, selection = TextRange(cursor))
}

private const val DATE_OF_BIRTH_MAX_DIGITS = 8
private const val DATE_OF_BIRTH_MAX_LENGTH = 10

fun formatDateOfBirthText(text: String): String {
  return buildString {
    text
        .filter(Char::isDigit)
        .forEachIndexed { index, digit ->
          if (index == 2 || index == 4) {
            append('/')
          }

          append(digit)
        }
  }
}

fun limitLength(
    previous: TextFieldValue,
    input: TextFieldValue,
    maxLength: Int
): TextFieldValue {
  if (input.text.length <= maxLength) return input

  val previousText = previous.text
  val inputText = input.text
  val prefixLength = previousText.commonPrefixWith(inputText).length
  val suffixLength = previousText
      .substring(prefixLength)
      .commonSuffixWith(inputText.substring(prefixLength))
      .length
  val room = maxLength - (prefixLength + suffixLength)

  if (room < 0) {
    return TextFieldValue(text = inputText.take(maxLength), selection = TextRange(maxLength))
  }

  val inserted = inputText.substring(prefixLength, inputText.length - suffixLength).take(room)
  val text = inputText.take(prefixLength) + inserted + inputText.takeLast(suffixLength)

  return TextFieldValue(text = text, selection = TextRange(prefixLength + inserted.length))
}

fun formatDateOfBirthInput(
    previous: TextFieldValue,
    rawInput: TextFieldValue
): TextFieldValue {
  val input = limitLength(previous, rawInput, DATE_OF_BIRTH_MAX_LENGTH)

  val digits = input.text
      .filter(Char::isDigit)
      .take(DATE_OF_BIRTH_MAX_DIGITS)
  val formatted = formatDateOfBirthText(digits)

  if (formatted == input.text) return input

  val cursorDigitPosition = input.text
      .take(input.selection.start.coerceAtLeast(0))
      .count(Char::isDigit)
  val cursor = cursorPositionForDigitIndex(formatted, cursorDigitPosition)

  return TextFieldValue(
      text = formatted,
      selection = TextRange(cursor.coerceIn(0, formatted.length))
  )
}

private fun cursorPositionForDigitIndex(
    formatted: String,
    digitPosition: Int
): Int {
  if (digitPosition <= 0) return 0

  var digitsSeen = 0

  formatted.forEachIndexed { index, character ->
    if (character.isDigit()) {
      digitsSeen++

      if (digitsSeen == digitPosition) {
        return index + 1
      }
    }
  }

  return formatted.length
}

fun filterVillageSuggestions(
    suggestions: List<String>,
    query: String
): List<String> {
  val prefix = query.lowercase()

  return suggestions.filter { suggestion ->
    val value = suggestion.lowercase()

    value.startsWith(prefix) || value.split(" ").any { word -> word.startsWith(prefix) }
  }
}
