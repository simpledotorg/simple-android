package org.simple.clinic.bp.entry

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.bp.entry.BloodPressureEntrySheet.ScreenType
import org.simple.clinic.bp.entry.BloodPressureEntrySheet.ScreenType.BP_ENTRY
import org.simple.clinic.bp.entry.BloodPressureEntrySheet.ScreenType.DATE_ENTRY
import org.simple.clinic.bp.entry.compose.BP_ENTRY_BACK_TEST_TAG
import org.simple.clinic.bp.entry.compose.BP_ENTRY_BP_ERROR_TEST_TAG
import org.simple.clinic.bp.entry.compose.BP_ENTRY_CHANGE_DATE_TEST_TAG
import org.simple.clinic.bp.entry.compose.BP_ENTRY_DATE_ERROR_TEST_TAG
import org.simple.clinic.bp.entry.compose.BP_ENTRY_DIASTOLIC_TEST_TAG
import org.simple.clinic.bp.entry.compose.BP_ENTRY_PROGRESS_TEST_TAG
import org.simple.clinic.bp.entry.compose.BP_ENTRY_REMOVE_TEST_TAG
import org.simple.clinic.bp.entry.compose.BP_ENTRY_SYSTOLIC_TEST_TAG
import org.simple.clinic.bp.entry.compose.BP_ENTRY_YEAR_TEST_TAG
import org.simple.clinic.bp.entry.compose.BloodPressureEntryField
import org.simple.clinic.bp.entry.compose.BloodPressureEntryFocusRequest
import org.simple.clinic.bp.entry.compose.BloodPressureEntrySheetView
import org.simple.clinic.common.ui.theme.SimpleTheme

class BloodPressureEntrySheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingTheSystolicShouldUpdateTheSystolicValue() {
    var systolic by mutableStateOf(TextFieldValue(""))
    setContent(
        systolic = { systolic },
        onSystolicChange = { systolic = it }
    )

    composeRule.onNodeWithTag(BP_ENTRY_SYSTOLIC_TEST_TAG).performTextInput("120")

    assertThat(systolic.text).isEqualTo("120")
  }

  @Test
  fun nonDigitCharactersShouldBeDroppedFromTheReadings() {
    var diastolic by mutableStateOf(TextFieldValue(""))
    setContent(
        diastolic = { diastolic },
        onDiastolicChange = { diastolic = it }
    )

    composeRule.onNodeWithTag(BP_ENTRY_DIASTOLIC_TEST_TAG).performTextInput("8a0")

    assertThat(diastolic.text).isEqualTo("80")
  }

  @Test
  fun nonAsciiDigitsShouldBeDroppedFromTheReadings() {
    var systolic by mutableStateOf(TextFieldValue(""))
    setContent(
        systolic = { systolic },
        onSystolicChange = { systolic = it }
    )

    composeRule.onNodeWithTag(BP_ENTRY_SYSTOLIC_TEST_TAG).performTextInput("1\u09e82\u09e60")

    assertThat(systolic.text).isEqualTo("120")
  }

  @Test
  fun deletingTheLastDiastolicDigitShouldReportABackspace() {
    var diastolic by mutableStateOf(TextFieldValue("8", selection = TextRange(1)))
    var backspaces = 0
    setContent(
        diastolic = { diastolic },
        onDiastolicChange = { diastolic = it },
        onDiastolicBackspace = { backspaces++ }
    )

    composeRule.onNodeWithTag(BP_ENTRY_DIASTOLIC_TEST_TAG).performTextClearance()

    assertThat(diastolic.text).isEmpty()
    assertThat(backspaces).isEqualTo(1)
  }

  @OptIn(ExperimentalTestApi::class)
  @Test
  fun pressingBackspaceOnAnEmptyDiastolicFieldShouldReportABackspace() {
    var diastolic by mutableStateOf(TextFieldValue())
    var backspaces = 0
    setContent(
        diastolic = { diastolic },
        onDiastolicChange = { diastolic = it },
        onDiastolicBackspace = { backspaces++ }
    )

    composeRule.onNodeWithTag(BP_ENTRY_DIASTOLIC_TEST_TAG).requestFocus()
    composeRule.onNodeWithTag(BP_ENTRY_DIASTOLIC_TEST_TAG).performKeyInput { pressKey(Key.Backspace) }

    assertThat(diastolic.text).isEmpty()
    assertThat(backspaces).isEqualTo(1)
  }

  @OptIn(ExperimentalTestApi::class)
  @Test
  fun pressingBackspaceOnANonEmptyDiastolicFieldShouldReportOneBackspace() {
    var diastolic by mutableStateOf(TextFieldValue("80", selection = TextRange(2)))
    var backspaces = 0
    setContent(
        diastolic = { diastolic },
        onDiastolicChange = { diastolic = it },
        onDiastolicBackspace = { backspaces++ }
    )

    composeRule.onNodeWithTag(BP_ENTRY_DIASTOLIC_TEST_TAG).requestFocus()
    composeRule.onNodeWithTag(BP_ENTRY_DIASTOLIC_TEST_TAG).performKeyInput { pressKey(Key.Backspace) }

    assertThat(diastolic.text).isEqualTo("8")
    assertThat(backspaces).isEqualTo(1)
  }

  @Test
  fun imeDoneOnTheReadingsShouldSave() {
    var doneClicks = 0
    setContent(onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(BP_ENTRY_SYSTOLIC_TEST_TAG).performImeAction()
    composeRule.onNodeWithTag(BP_ENTRY_DIASTOLIC_TEST_TAG).performImeAction()

    assertThat(doneClicks).isEqualTo(2)
  }

  @Test
  fun focusShouldMoveToTheRequestedField() {
    var focusRequest by mutableStateOf<BloodPressureEntryFocusRequest?>(
        BloodPressureEntryFocusRequest(BloodPressureEntryField.SYSTOLIC, 0)
    )
    setContent(
        focusRequest = { focusRequest },
        onFocusRequestHandled = { focusRequest = null }
    )

    composeRule.onNodeWithTag(BP_ENTRY_SYSTOLIC_TEST_TAG).assertIsFocused()

    focusRequest = BloodPressureEntryFocusRequest(BloodPressureEntryField.DIASTOLIC, 1)
    composeRule.waitForIdle()

    composeRule.onNodeWithTag(BP_ENTRY_DIASTOLIC_TEST_TAG).assertIsFocused()
    assertThat(focusRequest).isNull()
  }

  @Test
  fun theEditTitleAndRemoveButtonShouldBeShownWhenEditingABloodPressure() {
    var removeClicks = 0
    setContent(
        showEnterBloodPressureTitle = false,
        showEditBloodPressureTitle = true,
        showRemoveButton = true,
        onRemoveClick = { removeClicks++ }
    )

    composeRule
        .onNodeWithText(composeRule.activity.getString(R.string.bloodpressureentry_sheet_title_edit_blood_pressure))
        .assertIsDisplayed()

    composeRule.onNodeWithTag(BP_ENTRY_REMOVE_TEST_TAG).performClick()

    assertThat(removeClicks).isEqualTo(1)
  }

  @Test
  fun theReadingsAndChangeDateButtonShouldBeHiddenWhileSaving() {
    setContent(showProgress = true)

    composeRule.onNodeWithTag(BP_ENTRY_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(BP_ENTRY_SYSTOLIC_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(BP_ENTRY_CHANGE_DATE_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theBpErrorShouldBeShown() {
    setContent(bpError = "Systolic cannot be less than 70")

    composeRule.onNodeWithTag(BP_ENTRY_BP_ERROR_TEST_TAG).assertTextEquals("Systolic cannot be less than 70")
  }

  @Test
  fun clickingOnChangeDateShouldReportTheClick() {
    var changeDateClicks = 0
    setContent(onChangeDateClick = { changeDateClicks++ })

    composeRule.onNodeWithTag(BP_ENTRY_CHANGE_DATE_TEST_TAG).performClick()

    assertThat(changeDateClicks).isEqualTo(1)
  }

  @Test
  fun theDateEntryShouldShowTheDateFieldsAndError() {
    var backClicks = 0
    var doneClicks = 0
    var year by mutableStateOf(TextFieldValue(""))
    setContent(
        screenType = DATE_ENTRY,
        year = { year },
        dateError = "Date cannot be in the future",
        onYearChange = { year = it },
        onBackClick = { backClicks++ },
        onDoneClick = { doneClicks++ }
    )

    composeRule.onNodeWithTag(BP_ENTRY_YEAR_TEST_TAG).performTextInput("2026")
    composeRule.onNodeWithTag(BP_ENTRY_YEAR_TEST_TAG).performImeAction()
    composeRule.onNodeWithTag(BP_ENTRY_BACK_TEST_TAG).performClick()

    assertThat(year.text).isEqualTo("2026")
    assertThat(doneClicks).isEqualTo(1)
    assertThat(backClicks).isEqualTo(1)
    composeRule.onNodeWithTag(BP_ENTRY_DATE_ERROR_TEST_TAG).assertTextEquals("Date cannot be in the future")
  }

  private fun setContent(
      screenType: ScreenType = BP_ENTRY,
      systolic: () -> TextFieldValue = { TextFieldValue("") },
      diastolic: () -> TextFieldValue = { TextFieldValue("") },
      year: () -> TextFieldValue = { TextFieldValue("") },
      showEnterBloodPressureTitle: Boolean = true,
      showEditBloodPressureTitle: Boolean = false,
      showRemoveButton: Boolean = false,
      showProgress: Boolean = false,
      bpError: String? = null,
      dateError: String? = null,
      focusRequest: () -> BloodPressureEntryFocusRequest? = { null },
      onFocusRequestHandled: () -> Unit = {},
      onSystolicChange: (TextFieldValue) -> Unit = {},
      onDiastolicChange: (TextFieldValue) -> Unit = {},
      onDiastolicBackspace: () -> Unit = {},
      onYearChange: (TextFieldValue) -> Unit = {},
      onDoneClick: () -> Unit = {},
      onRemoveClick: () -> Unit = {},
      onChangeDateClick: () -> Unit = {},
      onBackClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        BloodPressureEntrySheetView(
            screenType = screenType,
            systolic = systolic(),
            diastolic = diastolic(),
            day = TextFieldValue("14"),
            month = TextFieldValue("12"),
            year = year(),
            showEnterBloodPressureTitle = showEnterBloodPressureTitle,
            showEditBloodPressureTitle = showEditBloodPressureTitle,
            showRemoveButton = showRemoveButton,
            isRemoveButtonEnabled = showRemoveButton,
            showProgress = showProgress,
            bpError = bpError,
            bpDate = "14-Dec-2026",
            dateError = dateError,
            focusRequest = focusRequest(),
            onFocusRequestHandled = onFocusRequestHandled,
            onSystolicChange = onSystolicChange,
            onDiastolicChange = onDiastolicChange,
            onDiastolicBackspace = onDiastolicBackspace,
            onDayChange = {},
            onMonthChange = {},
            onYearChange = onYearChange,
            onDoneClick = onDoneClick,
            onRemoveClick = onRemoveClick,
            onChangeDateClick = onChangeDateClick,
            onBackClick = onBackClick,
            onHardwareBackPress = {}
        )
      }
    }
  }
}
