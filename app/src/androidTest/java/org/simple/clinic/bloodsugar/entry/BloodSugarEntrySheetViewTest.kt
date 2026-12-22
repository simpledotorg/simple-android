package org.simple.clinic.bloodsugar.entry

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet.ScreenType
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_CHANGE_DATE_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_DATE_BACK_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_DATE_ERROR_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_ERROR_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_PROGRESS_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_READING_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_REMOVE_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_UNIT_BUTTON_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_UNIT_LABEL_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BLOOD_SUGAR_YEAR_TEST_TAG
import org.simple.clinic.bloodsugar.entry.compose.BloodSugarEntrySheetView
import org.simple.clinic.common.ui.theme.SimpleTheme

class BloodSugarEntrySheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingAReadingShouldUpdateTheBloodSugarReading() {
    var reading = ""
    setContent(onBloodSugarReadingChange = { reading = it.text })

    composeRule.onNodeWithTag(BLOOD_SUGAR_READING_TEST_TAG).performTextInput("120")

    assertThat(reading).isEqualTo("120")
  }

  @Test
  fun charactersThatAreNotDigitsShouldBeDroppedFromANumericReading() {
    var reading = ""
    setContent(
        isDecimalInput = false,
        onBloodSugarReadingChange = { reading = it.text }
    )

    composeRule.onNodeWithTag(BLOOD_SUGAR_READING_TEST_TAG).performTextInput("12.5a")

    assertThat(reading).isEqualTo("125")
  }

  @Test
  fun onlyOneDecimalSeparatorShouldBeKeptInADecimalReading() {
    var reading = ""
    setContent(
        isDecimalInput = true,
        onBloodSugarReadingChange = { reading = it.text }
    )

    composeRule.onNodeWithTag(BLOOD_SUGAR_READING_TEST_TAG).performTextInput("7.5.1")

    assertThat(reading).isEqualTo("7.51")
  }

  @Test
  fun pressingDoneOnTheReadingShouldSave() {
    var saveClicks = 0
    setContent(onSaveClick = { saveClicks++ })

    composeRule.onNodeWithTag(BLOOD_SUGAR_READING_TEST_TAG).performImeAction()

    assertThat(saveClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnTheUnitButtonShouldOpenTheUnitSelection() {
    var unitButtonClicks = 0
    val mmolText = composeRule.activity.getString(R.string.bloodsugarentry_mmol_l)
    setContent(
        unitButtonText = R.string.bloodsugarentry_mmol_l,
        onUnitButtonClick = { unitButtonClicks++ }
    )

    composeRule.onNodeWithText(mmolText).assertIsDisplayed()
    composeRule.onNodeWithTag(BLOOD_SUGAR_UNIT_BUTTON_TEST_TAG).performClick()

    assertThat(unitButtonClicks).isEqualTo(1)
  }

  @Test
  fun theUnitButtonShouldHaveAMinimumTouchTargetHeight() {
    setContent(unitButtonText = R.string.bloodsugarentry_mg_dl)

    composeRule.onNodeWithTag(BLOOD_SUGAR_UNIT_BUTTON_TEST_TAG).assertHeightIsAtLeast(48.dp)
  }

  @Test
  fun theUnitLabelShouldBeShownForHbA1c() {
    val percentageText = composeRule.activity.getString(R.string.bloodsugarentry_percentage)
    setContent(
        unitButtonText = null,
        unitLabel = R.string.bloodsugarentry_percentage
    )

    composeRule.onNodeWithTag(BLOOD_SUGAR_UNIT_LABEL_TEST_TAG).assertTextEquals(percentageText)
    composeRule.onNodeWithTag(BLOOD_SUGAR_UNIT_BUTTON_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theBloodSugarErrorShouldBeShown() {
    val error = composeRule.activity.getString(R.string.bloodsugarentry_error_empty)
    setContent(bloodSugarError = error)

    composeRule.onNodeWithTag(BLOOD_SUGAR_ERROR_TEST_TAG).assertTextEquals(error)
  }

  @Test
  fun whenSavingThenTheProgressShouldBeShownInsteadOfTheReading() {
    setContent(showProgress = true)

    composeRule.onNodeWithTag(BLOOD_SUGAR_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(BLOOD_SUGAR_READING_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(BLOOD_SUGAR_CHANGE_DATE_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun clickingOnChangeDateShouldNotifyTheScreen() {
    var changeDateClicks = 0
    setContent(onChangeDateClick = { changeDateClicks++ })

    composeRule.onNodeWithTag(BLOOD_SUGAR_CHANGE_DATE_TEST_TAG).performClick()

    assertThat(changeDateClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnRemoveShouldNotifyTheScreen() {
    var removeClicks = 0
    setContent(
        isEditing = true,
        showRemoveButton = true,
        onRemoveClick = { removeClicks++ }
    )

    composeRule.onNodeWithTag(BLOOD_SUGAR_REMOVE_TEST_TAG).performClick()

    assertThat(removeClicks).isEqualTo(1)
  }

  @Test
  fun theRemoveButtonShouldNotBeShownForANewBloodSugar() {
    setContent(isEditing = false, showRemoveButton = false)

    composeRule.onNodeWithTag(BLOOD_SUGAR_REMOVE_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun typingInTheDateFieldsAndPressingDoneShouldSave() {
    var year = ""
    var saveClicks = 0
    setContent(
        activeScreen = ScreenType.DATE_ENTRY,
        onYearChange = { year = it.text },
        onSaveClick = { saveClicks++ }
    )

    composeRule.onNodeWithTag(BLOOD_SUGAR_YEAR_TEST_TAG).performTextInput("2021")
    composeRule.onNodeWithTag(BLOOD_SUGAR_YEAR_TEST_TAG).performImeAction()

    assertThat(year).isEqualTo("2021")
    assertThat(saveClicks).isEqualTo(1)
  }

  @Test
  fun theDateErrorShouldBeShown() {
    val error = composeRule.activity.getString(R.string.bloodsugarentry_error_date_is_in_future)
    setContent(
        activeScreen = ScreenType.DATE_ENTRY,
        dateError = error
    )

    composeRule.onNodeWithTag(BLOOD_SUGAR_DATE_ERROR_TEST_TAG).assertTextEquals(error)
  }

  @Test
  fun clickingOnBackInTheDateEntryShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(
        activeScreen = ScreenType.DATE_ENTRY,
        onDateBackClick = { backClicks++ }
    )

    composeRule.onNodeWithTag(BLOOD_SUGAR_DATE_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun setContent(
      activeScreen: ScreenType = ScreenType.BLOOD_SUGAR_ENTRY,
      isEditing: Boolean = false,
      showRemoveButton: Boolean = false,
      isDecimalInput: Boolean = false,
      unitButtonText: Int? = R.string.bloodsugarentry_mg_dl,
      unitLabel: Int? = null,
      bloodSugarError: String? = null,
      showProgress: Boolean = false,
      dateError: String? = null,
      onBloodSugarReadingChange: (TextFieldValue) -> Unit = {},
      onYearChange: (TextFieldValue) -> Unit = {},
      onSaveClick: () -> Unit = {},
      onUnitButtonClick: () -> Unit = {},
      onChangeDateClick: () -> Unit = {},
      onDateBackClick: () -> Unit = {},
      onRemoveClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      var bloodSugarReading by remember { mutableStateOf(TextFieldValue("")) }
      var year by remember { mutableStateOf(TextFieldValue("")) }

      SimpleTheme {
        BloodSugarEntrySheetView(
            activeScreen = activeScreen,
            title = "Random blood sugar",
            isEditing = isEditing,
            showRemoveButton = showRemoveButton,
            bloodSugarReading = bloodSugarReading,
            isDecimalInput = isDecimalInput,
            unitButtonText = unitButtonText,
            unitLabel = unitLabel,
            bloodSugarError = bloodSugarError,
            bloodSugarDate = "13-Jul-2021",
            showProgress = showProgress,
            day = TextFieldValue("13"),
            month = TextFieldValue("07"),
            year = year,
            dateError = dateError,
            onBloodSugarReadingChange = {
              bloodSugarReading = it
              onBloodSugarReadingChange(it)
            },
            onDayChange = {},
            onMonthChange = {},
            onYearChange = {
              year = it
              onYearChange(it)
            },
            onSaveClick = onSaveClick,
            onUnitButtonClick = onUnitButtonClick,
            onChangeDateClick = onChangeDateClick,
            onDateBackClick = onDateBackClick,
            onRemoveClick = onRemoveClick,
            onHardwareBackPress = {}
        )
      }
    }
  }
}
