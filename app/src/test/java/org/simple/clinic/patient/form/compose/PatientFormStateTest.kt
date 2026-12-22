package org.simple.clinic.patient.form.compose

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PatientFormStateTest {

  private val digits = "0123456789"

  private val fullDate = TextFieldValue(text = "19/11/1965", selection = TextRange(10))

  private fun type(text: String, previous: TextFieldValue = TextFieldValue()): TextFieldValue {
    return formatDateOfBirthInput(previous, TextFieldValue(text = text, selection = TextRange(text.length)))
  }

  private fun replace(
      previous: TextFieldValue,
      start: Int,
      end: Int,
      replacement: String
  ): TextFieldValue {
    val text = previous.text.replaceRange(start, end, replacement)
    val input = TextFieldValue(text = text, selection = TextRange(start + replacement.length))

    return formatDateOfBirthInput(previous, input)
  }

  @Test
  fun `typing one digit should keep one digit`() {
    assertThat(type("1").text).isEqualTo("1")
  }

  @Test
  fun `typing two digits should not add a slash until the next digit`() {
    assertThat(type("12").text).isEqualTo("12")
  }

  @Test
  fun `typing three digits should add the first slash`() {
    val result = type("123")

    assertThat(result.text).isEqualTo("12/3")
    assertThat(result.selection).isEqualTo(TextRange(4))
  }

  @Test
  fun `typing four digits should format the day and month`() {
    assertThat(type("1204").text).isEqualTo("12/04")
  }

  @Test
  fun `typing five digits should add the second slash`() {
    val result = type("12041")

    assertThat(result.text).isEqualTo("12/04/1")
    assertThat(result.selection).isEqualTo(TextRange(7))
  }

  @Test
  fun `typing eight digits should format the complete date`() {
    val result = type("12041995")

    assertThat(result.text).isEqualTo("12/04/1995")
    assertThat(result.selection).isEqualTo(TextRange(10))
  }

  @Test
  fun `typing digits one by one should format the complete date`() {
    val result = "12041995".fold(TextFieldValue()) { previous, digit ->
      type(previous.text + digit, previous)
    }

    assertThat(result.text).isEqualTo("12/04/1995")
    assertThat(result.selection).isEqualTo(TextRange(10))
  }

  @Test
  fun `more than eight digits should be ignored`() {
    assertThat(type("120419951234").text).isEqualTo("12/04/1995")
  }

  @Test
  fun `typing a digit into a complete date should be ignored`() {
    val result = type("19/11/19652", previous = fullDate)

    assertThat(result.text).isEqualTo("19/11/1965")
  }

  @Test
  fun `non numeric characters should be removed`() {
    assertThat(type("12ab04cd19").text).isEqualTo("12/04/19")
  }

  @Test
  fun `existing slashes should not be duplicated`() {
    val result = type("12/04/1995")

    assertThat(result.text).isEqualTo("12/04/1995")
    assertThat(result.selection).isEqualTo(TextRange(10))
  }

  @Test
  fun `mixed formatted and unformatted input should be normalised`() {
    assertThat(type("12/041995").text).isEqualTo("12/04/1995")
  }

  @Test
  fun `formatting an unformatted date should add the slashes`() {
    assertThat(formatDateOfBirthText("19111965")).isEqualTo("19/11/1965")
  }

  @Test
  fun `formatting a formatted date should keep the date`() {
    assertThat(formatDateOfBirthText("19/11/1965")).isEqualTo("19/11/1965")
  }

  @Test
  fun `formatting a date with non numeric characters should remove them`() {
    assertThat(formatDateOfBirthText("12ab04cd1995")).isEqualTo("12/04/1995")
  }

  @Test
  fun `formatting an empty string should return an empty string`() {
    assertThat(formatDateOfBirthText("")).isEmpty()
  }

  @Test
  fun `a new date can be entered after clearing the field`() {
    val cleared = type("", previous = fullDate)
    val result = type("10041995", previous = cleared)

    assertThat(cleared.text).isEmpty()
    assertThat(result.text).isEqualTo("10/04/1995")
  }

  @Test
  fun `the cursor can be placed at the beginning of the date`() {
    val input = fullDate.copy(selection = TextRange(0))

    val result = formatDateOfBirthInput(fullDate, input)

    assertThat(result).isEqualTo(input)
  }

  @Test
  fun `the cursor can be placed before the year`() {
    val input = fullDate.copy(selection = TextRange(6))

    val result = formatDateOfBirthInput(fullDate, input)

    assertThat(result).isEqualTo(input)
  }

  @Test
  fun `replacing the third year digit should change the year`() {
    val result = replace(fullDate, 8, 9, "7")

    assertThat(result.text).isEqualTo("19/11/1975")
    assertThat(result.selection).isEqualTo(TextRange(9))
  }

  @Test
  fun `replacing the last year digit should keep the date`() {
    assertThat(replace(fullDate, 9, 10, "7").text).isEqualTo("19/11/1967")
  }

  @Test
  fun `replacing the month should keep the date formatting`() {
    val result = replace(fullDate, 3, 5, "12")

    assertThat(result.text).isEqualTo("19/12/1965")
    assertThat(result.selection).isEqualTo(TextRange(5))
  }

  @Test
  fun `replacing the day should keep the date formatting`() {
    val result = replace(fullDate, 0, 2, "20")

    assertThat(result.text).isEqualTo("20/11/1965")
    assertThat(result.selection).isEqualTo(TextRange(2))
  }

  @Test
  fun `deleting the last digit should keep the rest of the date`() {
    val result = replace(fullDate, 9, 10, "")

    assertThat(result.text).isEqualTo("19/11/196")
    assertThat(result.selection).isEqualTo(TextRange(9))
  }

  @Test
  fun `deleting a year digit should keep the date formatting`() {
    val result = replace(fullDate, 7, 8, "")

    assertThat(result.text).isEqualTo("19/11/165")
    assertThat(result.selection).isEqualTo(TextRange(7))
  }

  @Test
  fun `deleting a slash should move the following digits forward`() {
    val result = replace(fullDate, 2, 3, "")

    assertThat(result.text).isEqualTo("19/11/1965")
    assertThat(result.selection).isEqualTo(TextRange(2))
  }

  @Test
  fun `deleting a day digit should reformat the date and keep the cursor after the previous digit`() {
    val result = replace(fullDate, 1, 2, "")

    assertThat(result.text).isEqualTo("11/11/965")
    assertThat(result.selection).isEqualTo(TextRange(1))
  }

  @Test
  fun `deleting the entire date should clear the field`() {
    val result = replace(fullDate, 0, 10, "")

    assertThat(result.text).isEmpty()
    assertThat(result.selection).isEqualTo(TextRange(0))
  }

  @Test
  fun `replacing the entire year should change the date`() {
    assertThat(replace(fullDate, 6, 10, "1975").text).isEqualTo("19/11/1975")
  }

  @Test
  fun `replacing the entire date should format the new date`() {
    val result = replace(fullDate, 0, 10, "10041995")

    assertThat(result.text).isEqualTo("10/04/1995")
    assertThat(result.selection).isEqualTo(TextRange(10))
  }

  @Test
  fun `replacing the day with more digits than it has room for should keep only the digits that fit`() {
    val result = replace(fullDate, 0, 2, "2020")

    assertThat(result.text).isEqualTo("20/11/1965")
    assertThat(result.selection).isEqualTo(TextRange(2))
  }

  @Test
  fun `replacing the first year digit should change the year`() {
    assertThat(replace(fullDate, 6, 7, "2").text).isEqualTo("19/11/2965")
  }

  @Test
  fun `replacing the second year digit should change the year`() {
    assertThat(replace(fullDate, 7, 8, "8").text).isEqualTo("19/11/1865")
  }

  @Test
  fun `replacing the fourth year digit should change the year`() {
    assertThat(replace(fullDate, 9, 10, "8").text).isEqualTo("19/11/1968")
  }

  @Test
  fun `limit length should return the input when it fits`() {
    val previous = TextFieldValue(text = "12", selection = TextRange(2))
    val input = TextFieldValue(text = "123", selection = TextRange(3))

    assertThat(limitLength(previous, input, maxLength = 3)).isEqualTo(input)
  }

  @Test
  fun `limit length should drop characters typed at the end of a full field`() {
    val previous = TextFieldValue(text = "123", selection = TextRange(3))
    val input = TextFieldValue(text = "1234", selection = TextRange(4))

    val result = limitLength(previous, input, maxLength = 3)

    assertThat(result).isEqualTo(TextFieldValue(text = "123", selection = TextRange(3)))
  }

  @Test
  fun `limit length should drop characters typed in the middle of a full field`() {
    val previous = TextFieldValue(text = "123", selection = TextRange(1))
    val input = TextFieldValue(text = "1923", selection = TextRange(2))

    val result = limitLength(previous, input, maxLength = 3)

    assertThat(result).isEqualTo(TextFieldValue(text = "123", selection = TextRange(1)))
  }

  @Test
  fun `limit length should keep the part of a paste that fits`() {
    val previous = TextFieldValue(text = "1", selection = TextRange(1))
    val input = TextFieldValue(text = "1234", selection = TextRange(4))

    val result = limitLength(previous, input, maxLength = 3)

    assertThat(result).isEqualTo(TextFieldValue(text = "123", selection = TextRange(3)))
  }

  @Test
  fun `limit length should keep the part of a paste over a selection that fits`() {
    val previous = TextFieldValue(text = "123", selection = TextRange(0, 1))
    val input = TextFieldValue(text = "9823", selection = TextRange(2))

    val result = limitLength(previous, input, maxLength = 3)

    assertThat(result).isEqualTo(TextFieldValue(text = "923", selection = TextRange(1)))
  }

  @Test
  fun `limit length should truncate the input when the previous text was already too long`() {
    val previous = TextFieldValue(text = "12345", selection = TextRange(5))
    val input = TextFieldValue(text = "123456", selection = TextRange(6))

    val result = limitLength(previous, input, maxLength = 3)

    assertThat(result).isEqualTo(TextFieldValue(text = "123", selection = TextRange(3)))
  }

  @Test
  fun `with text should return the same value when the text has not changed`() {
    val value = TextFieldValue(text = "Ramesh", selection = TextRange(2))

    assertThat(value.withText("Ramesh")).isSameInstanceAs(value)
  }

  @Test
  fun `with text should keep the cursor when it is inside the new text`() {
    val value = TextFieldValue(text = "Ramesh", selection = TextRange(3))

    val result = value.withText("Ramesh Prasad")

    assertThat(result).isEqualTo(TextFieldValue(text = "Ramesh Prasad", selection = TextRange(3)))
  }

  @Test
  fun `with text should move the cursor to the end when it is at the start`() {
    val result = TextFieldValue().withText("Ramesh")

    assertThat(result).isEqualTo(TextFieldValue(text = "Ramesh", selection = TextRange(6)))
  }

  @Test
  fun `with text should move the cursor to the end when it is past the new text`() {
    val value = TextFieldValue(text = "Ramesh Prasad", selection = TextRange(13))

    val result = value.withText("Ram")

    assertThat(result).isEqualTo(TextFieldValue(text = "Ram", selection = TextRange(3)))
  }

  @Test
  fun `village suggestions should match the start of the name ignoring case`() {
    val suggestions = listOf("Bathinda", "Amritsar", "Bhagta Bhai Ka")

    assertThat(filterVillageSuggestions(suggestions, "BA")).containsExactly("Bathinda")
  }

  @Test
  fun `village suggestions should match the start of any word`() {
    val suggestions = listOf("Ram Nagar", "Nagarkot", "Sonagiri")

    assertThat(filterVillageSuggestions(suggestions, "nag"))
        .containsExactly("Ram Nagar", "Nagarkot")
        .inOrder()
  }

  @Test
  fun `village suggestions should return nothing when no name matches`() {
    val suggestions = listOf("Ram Nagar", "Nagarkot")

    assertThat(filterVillageSuggestions(suggestions, "xyz")).isEmpty()
  }

  @Test
  fun `village suggestions should return every name for an empty query`() {
    val suggestions = listOf("Ram Nagar", "Nagarkot")

    assertThat(filterVillageSuggestions(suggestions, "")).isEqualTo(suggestions)
  }

  @Test
  fun `a value with only allowed characters should not change`() {
    val value = TextFieldValue(text = "98765", selection = TextRange(2))

    assertThat(value.keepingOnly(digits)).isSameInstanceAs(value)
  }

  @Test
  fun `pasting a phone number with other characters should keep only the digits`() {
    val value = TextFieldValue(text = "+91 98765 43210", selection = TextRange(15))

    assertThat(value.keepingOnly(digits))
        .isEqualTo(TextFieldValue(text = "919876543210", selection = TextRange(12)))
  }

  @Test
  fun `typing a disallowed character should drop it and keep the cursor in place`() {
    val value = TextFieldValue(text = "98-765", selection = TextRange(3))

    assertThat(value.keepingOnly(digits))
        .isEqualTo(TextFieldValue(text = "98765", selection = TextRange(2)))
  }

  @Test
  fun `a selection should be moved to the same characters after filtering`() {
    val value = TextFieldValue(text = "+1 234", selection = TextRange(3, 6))

    assertThat(value.keepingOnly(digits))
        .isEqualTo(TextFieldValue(text = "1234", selection = TextRange(1, 4)))
  }
}
