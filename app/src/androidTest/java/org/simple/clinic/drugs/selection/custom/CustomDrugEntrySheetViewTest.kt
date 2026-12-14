package org.simple.clinic.drugs.selection.custom

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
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
import org.simple.clinic.drugs.selection.custom.compose.CUSTOM_DRUG_ENTRY_DOSAGE_TEST_TAG
import org.simple.clinic.drugs.selection.custom.compose.CUSTOM_DRUG_ENTRY_FREQUENCY_TEST_TAG
import org.simple.clinic.drugs.selection.custom.compose.CUSTOM_DRUG_ENTRY_PROGRESS_TEST_TAG
import org.simple.clinic.drugs.selection.custom.compose.CUSTOM_DRUG_ENTRY_REMOVE_TEST_TAG
import org.simple.clinic.drugs.selection.custom.compose.CUSTOM_DRUG_ENTRY_SAVE_PROGRESS_TEST_TAG
import org.simple.clinic.drugs.selection.custom.compose.CUSTOM_DRUG_ENTRY_SAVE_TEST_TAG
import org.simple.clinic.drugs.selection.custom.compose.CUSTOM_DRUG_ENTRY_TITLE_TEST_TAG
import org.simple.clinic.drugs.selection.custom.compose.CustomDrugEntrySheetView

class CustomDrugEntrySheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theProgressShouldBeShownWhileTheDrugIsLoading() {
    setContent(showProgress = true, showCustomDrugEntryUi = false)

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_TITLE_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_SAVE_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theTitleShouldBeShown() {
    setContent(title = "Amlodipine, 10 mg, OD")

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_TITLE_TEST_TAG).assertTextEquals("Amlodipine, 10 mg, OD")
    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_PROGRESS_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun typingADosageShouldUpdateTheDosage() {
    var dosage by mutableStateOf(TextFieldValue(""))
    setContent(dosage = { dosage }, onDosageChange = { dosage = it })

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_DOSAGE_TEST_TAG).performTextInput("20 mg")

    assertThat(dosage.text).isEqualTo("20 mg")
  }

  @Test
  fun focusingTheDosageFieldShouldReportTheFocusChange() {
    val focusChanges = mutableListOf<Boolean>()
    setContent(onDosageFocusChange = { focusChanges.add(it) })

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_DOSAGE_TEST_TAG).performClick()

    assertThat(focusChanges.last()).isTrue()
  }

  @Test
  fun pressingDoneOnTheKeyboardShouldNotifyTheSheet() {
    var imeDoneClicks = 0
    setContent(onDosageImeDone = { imeDoneClicks++ })

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_DOSAGE_TEST_TAG).performImeAction()

    assertThat(imeDoneClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnTheFrequencyShouldOpenTheFrequencyDialog() {
    var frequencyClicks = 0
    setContent(onFrequencyClick = { frequencyClicks++ })

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_FREQUENCY_TEST_TAG).performClick()

    assertThat(frequencyClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnRemoveShouldRemoveTheDrug() {
    var removeClicks = 0
    setContent(showRemoveButton = true, onRemoveClick = { removeClicks++ })

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_REMOVE_TEST_TAG).performClick()

    assertThat(removeClicks).isEqualTo(1)
  }

  @Test
  fun theRemoveButtonShouldNotBeShownWhenAddingADrug() {
    setContent(showRemoveButton = false)

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_REMOVE_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun clickingOnSaveShouldSaveTheDrug() {
    var saveClicks = 0
    setContent(onSaveClick = { saveClicks++ })

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_SAVE_TEST_TAG).performClick()

    assertThat(saveClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnSaveWhileSavingShouldDoNothing() {
    var saveClicks = 0
    setContent(isSaveInProgress = true, onSaveClick = { saveClicks++ })

    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_SAVE_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(CUSTOM_DRUG_ENTRY_SAVE_TEST_TAG).performClick()

    assertThat(saveClicks).isEqualTo(0)
  }

  private fun setContent(
      showProgress: Boolean = false,
      showCustomDrugEntryUi: Boolean = true,
      title: String = "Amlodipine",
      showRemoveButton: Boolean = false,
      dosage: () -> TextFieldValue = { TextFieldValue("") },
      isSaveInProgress: Boolean = false,
      onDosageChange: (TextFieldValue) -> Unit = {},
      onDosageFocusChange: (Boolean) -> Unit = {},
      onDosageImeDone: () -> Unit = {},
      onFrequencyClick: () -> Unit = {},
      onRemoveClick: () -> Unit = {},
      onSaveClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        CustomDrugEntrySheetView(
            showProgress = showProgress,
            showCustomDrugEntryUi = showCustomDrugEntryUi,
            title = title,
            showRemoveButton = showRemoveButton,
            dosage = dosage(),
            frequencyLabel = "OD",
            saveButtonText = "Add",
            isSaveInProgress = isSaveInProgress,
            requestDosageFocus = false,
            clearDosageFocus = false,
            onDosageFocusRequestHandled = {},
            onDosageFocusClearHandled = {},
            onDosageChange = onDosageChange,
            onDosageFocusChange = onDosageFocusChange,
            onDosageImeDone = onDosageImeDone,
            onFrequencyClick = onFrequencyClick,
            onRemoveClick = onRemoveClick,
            onSaveClick = onSaveClick
        )
      }
    }
  }
}
