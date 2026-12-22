package org.simple.clinic.patientattribute.entry

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patientattribute.entry.compose.BMIEntryField
import org.simple.clinic.patientattribute.entry.compose.BMIEntrySheetView
import org.simple.clinic.patientattribute.entry.compose.BMI_ENTRY_BACK_TEST_TAG
import org.simple.clinic.patientattribute.entry.compose.BMI_ENTRY_BMI_TEST_TAG
import org.simple.clinic.patientattribute.entry.compose.BMI_ENTRY_HEIGHT_TEST_TAG
import org.simple.clinic.patientattribute.entry.compose.BMI_ENTRY_WEIGHT_TEST_TAG

class BMIEntrySheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingAHeightShouldUpdateTheHeight() {
    var height by mutableStateOf(TextFieldValue(""))
    setContent(height = { height }, onHeightChange = { height = it })

    composeRule.onNodeWithTag(BMI_ENTRY_HEIGHT_TEST_TAG).performTextInput("17a0")

    assertThat(height.text).isEqualTo("170")
  }

  @Test
  fun typingAWeightShouldUpdateTheWeight() {
    var weight by mutableStateOf(TextFieldValue(""))
    setContent(weight = { weight }, onWeightChange = { weight = it })

    composeRule.onNodeWithTag(BMI_ENTRY_WEIGHT_TEST_TAG).performTextInput("70")

    assertThat(weight.text).isEqualTo("70")
  }

  @Test
  fun deletingTheLastCharacterOfTheWeightShouldReportABackspace() {
    var weight by mutableStateOf(TextFieldValue("70"))
    var backspaces = 0
    setContent(
        weight = { weight },
        onWeightChange = { weight = it },
        onWeightBackspace = { backspaces++ }
    )

    composeRule.onNodeWithTag(BMI_ENTRY_WEIGHT_TEST_TAG).performTextReplacement("7")

    assertThat(backspaces).isEqualTo(1)
    assertThat(weight.text).isEqualTo("7")
  }

  @Test
  fun pressingDoneOnTheKeyboardShouldSave() {
    var saveClicks = 0
    setContent(onSaveClick = { saveClicks++ })

    composeRule.onNodeWithTag(BMI_ENTRY_WEIGHT_TEST_TAG).performImeAction()

    assertThat(saveClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnBackShouldNotifyTheSheet() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(BMI_ENTRY_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun theBmiShouldBeShownWhenItIsAvailable() {
    setContent(bmi = "24.2")

    composeRule.onNodeWithTag(BMI_ENTRY_BMI_TEST_TAG).assertTextEquals("BMI: 24.2")
  }

  @Test
  fun theBmiShouldNotBeShownWhenItIsNotAvailable() {
    setContent(bmi = null)

    composeRule.onNodeWithTag(BMI_ENTRY_BMI_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun requestingFocusOnTheWeightShouldFocusTheWeightField() {
    var focusRequest by mutableStateOf<BMIEntryField?>(null)
    setContent(focusRequest = { focusRequest }, onFocusRequestHandled = { focusRequest = null })

    focusRequest = BMIEntryField.WEIGHT

    composeRule.onNodeWithTag(BMI_ENTRY_WEIGHT_TEST_TAG).assertIsFocused()
  }

  @Test
  fun theHeightFieldShouldBeFocusedWhenTheSheetOpens() {
    setContent()

    composeRule.onNodeWithTag(BMI_ENTRY_HEIGHT_TEST_TAG).assertIsFocused()
  }

  @Test
  fun theFocusedWeightFieldShouldStayFocusedAfterRecreation() {
    val restorationTester = StateRestorationTester(composeRule)
    restorationTester.setContent {
      SimpleTheme {
        BMIEntrySheetView(
            height = TextFieldValue(""),
            weight = TextFieldValue(""),
            bmi = null,
            focusRequest = null,
            onFocusRequestHandled = {},
            onHeightChange = {},
            onWeightChange = {},
            onWeightBackspace = {},
            onSaveClick = {},
            onBackClick = {},
            onHardwareBackPress = {}
        )
      }
    }
    composeRule.onNodeWithTag(BMI_ENTRY_WEIGHT_TEST_TAG).performClick()

    restorationTester.emulateSavedInstanceStateRestore()

    composeRule.onNodeWithTag(BMI_ENTRY_WEIGHT_TEST_TAG).assertIsFocused()
    composeRule.onNodeWithTag(BMI_ENTRY_HEIGHT_TEST_TAG).assertIsNotFocused()
  }

  private fun setContent(
      height: () -> TextFieldValue = { TextFieldValue("") },
      weight: () -> TextFieldValue = { TextFieldValue("") },
      bmi: String? = null,
      focusRequest: () -> BMIEntryField? = { null },
      onFocusRequestHandled: () -> Unit = {},
      onHeightChange: (TextFieldValue) -> Unit = {},
      onWeightChange: (TextFieldValue) -> Unit = {},
      onWeightBackspace: () -> Unit = {},
      onSaveClick: () -> Unit = {},
      onBackClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        BMIEntrySheetView(
            height = height(),
            weight = weight(),
            bmi = bmi,
            focusRequest = focusRequest(),
            onFocusRequestHandled = onFocusRequestHandled,
            onHeightChange = onHeightChange,
            onWeightChange = onWeightChange,
            onWeightBackspace = onWeightBackspace,
            onSaveClick = onSaveClick,
            onBackClick = onBackClick,
            onHardwareBackPress = {}
        )
      }
    }
  }
}
