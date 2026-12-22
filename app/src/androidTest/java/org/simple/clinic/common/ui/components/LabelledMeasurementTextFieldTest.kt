package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class LabelledMeasurementTextFieldTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun the_label_should_be_shown_and_only_ascii_digits_accepted() {
    var reading = ""
    composeRule.setContent {
      var value by remember { mutableStateOf(TextFieldValue("")) }
      SimpleTheme {
        LabelledMeasurementTextField(
            fieldModifier = Modifier.testTag("FIELD"),
            value = value,
            onValueChange = {
              value = it
              reading = it.text
            },
            label = "Systolic"
        )
      }
    }

    composeRule.onNodeWithText("Systolic").assertIsDisplayed()
    composeRule.onNodeWithTag("FIELD").performTextInput("1২2a0")

    assertThat(reading).isEqualTo("120")
  }

  @Test
  fun the_date_row_should_report_changes_and_done() {
    var day = ""
    var month = ""
    var year = ""
    var doneClicked = false
    composeRule.setContent {
      var dayValue by remember { mutableStateOf(TextFieldValue("")) }
      var monthValue by remember { mutableStateOf(TextFieldValue("")) }
      var yearValue by remember { mutableStateOf(TextFieldValue("")) }
      SimpleTheme {
        DateInputRow(
            dayFieldModifier = Modifier.testTag("DAY"),
            monthFieldModifier = Modifier.testTag("MONTH"),
            yearFieldModifier = Modifier.testTag("YEAR"),
            day = dayValue,
            month = monthValue,
            year = yearValue,
            dayLabel = "Day",
            monthLabel = "Month",
            yearLabel = "Year",
            onDayChange = {
              dayValue = it
              day = it.text
            },
            onMonthChange = {
              monthValue = it
              month = it.text
            },
            onYearChange = {
              yearValue = it
              year = it.text
            },
            onDone = { doneClicked = true }
        )
      }
    }

    composeRule.onNodeWithTag("DAY").performTextInput("14")
    composeRule.onNodeWithTag("MONTH").performTextInput("12")
    composeRule.onNodeWithTag("YEAR").performTextInput("2026")
    composeRule.onNodeWithTag("YEAR").performImeAction()

    assertThat(day).isEqualTo("14")
    assertThat(month).isEqualTo("12")
    assertThat(year).isEqualTo("2026")
    assertThat(doneClicked).isTrue()
  }
}
