package org.simple.clinic.textInputdatepicker

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.textInputdatepicker.compose.TEXT_INPUT_DATE_PICKER_CLOSE_TEST_TAG
import org.simple.clinic.textInputdatepicker.compose.TEXT_INPUT_DATE_PICKER_DAY_TEST_TAG
import org.simple.clinic.textInputdatepicker.compose.TEXT_INPUT_DATE_PICKER_ERROR_TEST_TAG
import org.simple.clinic.textInputdatepicker.compose.TEXT_INPUT_DATE_PICKER_MONTH_TEST_TAG
import org.simple.clinic.textInputdatepicker.compose.TEXT_INPUT_DATE_PICKER_YEAR_TEST_TAG
import org.simple.clinic.textInputdatepicker.compose.TextInputDatePickerSheetView

class TextInputDatePickerSheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingADateShouldUpdateTheDateFields() {
    var day by mutableStateOf(TextFieldValue(""))
    var month by mutableStateOf(TextFieldValue(""))
    var year by mutableStateOf(TextFieldValue(""))
    setContent(
        day = { day },
        month = { month },
        year = { year },
        onDayChange = { day = it },
        onMonthChange = { month = it },
        onYearChange = { year = it }
    )

    composeRule.onNodeWithTag(TEXT_INPUT_DATE_PICKER_DAY_TEST_TAG).performTextInput("1-4")
    composeRule.onNodeWithTag(TEXT_INPUT_DATE_PICKER_MONTH_TEST_TAG).performTextInput("12")
    composeRule.onNodeWithTag(TEXT_INPUT_DATE_PICKER_YEAR_TEST_TAG).performTextInput("2026")

    assertThat(day.text).isEqualTo("14")
    assertThat(month.text).isEqualTo("12")
    assertThat(year.text).isEqualTo("2026")
  }

  @Test
  fun pressingDoneOnAnyDateFieldShouldNotifyTheSheet() {
    var doneClicks = 0
    setContent(onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(TEXT_INPUT_DATE_PICKER_DAY_TEST_TAG).performImeAction()
    composeRule.onNodeWithTag(TEXT_INPUT_DATE_PICKER_MONTH_TEST_TAG).performImeAction()
    composeRule.onNodeWithTag(TEXT_INPUT_DATE_PICKER_YEAR_TEST_TAG).performImeAction()

    assertThat(doneClicks).isEqualTo(3)
  }

  @Test
  fun clickingOnCloseShouldNotifyTheSheet() {
    var closeClicks = 0
    setContent(onCloseClick = { closeClicks++ })

    composeRule.onNodeWithTag(TEXT_INPUT_DATE_PICKER_CLOSE_TEST_TAG).performClick()

    assertThat(closeClicks).isEqualTo(1)
  }

  @Test
  fun theDateErrorShouldBeShownWhenThereIsOne() {
    setContent(dateError = "Enter a valid date")

    composeRule.onNodeWithTag(TEXT_INPUT_DATE_PICKER_ERROR_TEST_TAG).assertTextEquals("Enter a valid date")
  }

  @Test
  fun theDateErrorShouldNotBeShownWhenThereIsNone() {
    setContent(dateError = null)

    composeRule.onNodeWithTag(TEXT_INPUT_DATE_PICKER_ERROR_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      day: () -> TextFieldValue = { TextFieldValue("") },
      month: () -> TextFieldValue = { TextFieldValue("") },
      year: () -> TextFieldValue = { TextFieldValue("") },
      dateError: String? = null,
      onDayChange: (TextFieldValue) -> Unit = {},
      onMonthChange: (TextFieldValue) -> Unit = {},
      onYearChange: (TextFieldValue) -> Unit = {},
      onDoneClick: () -> Unit = {},
      onCloseClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        TextInputDatePickerSheetView(
            day = day(),
            month = month(),
            year = year(),
            dateError = dateError,
            onDayChange = onDayChange,
            onMonthChange = onMonthChange,
            onYearChange = onYearChange,
            onDoneClick = onDoneClick,
            onCloseClick = onCloseClick
        )
      }
    }
  }
}
