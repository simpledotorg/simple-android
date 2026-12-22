package org.simple.clinic.summary.addcholesterol

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.addcholesterol.compose.CHOLESTEROL_ENTRY_ERROR_TEST_TAG
import org.simple.clinic.summary.addcholesterol.compose.CHOLESTEROL_ENTRY_FIELD_TEST_TAG
import org.simple.clinic.summary.addcholesterol.compose.CHOLESTEROL_ENTRY_PROGRESS_TEST_TAG
import org.simple.clinic.summary.addcholesterol.compose.CholesterolEntrySheetView

class CholesterolEntrySheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingACholesterolValueShouldUpdateTheValue() {
    var cholesterol by mutableStateOf(TextFieldValue(""))
    setContent(cholesterol = { cholesterol }, onCholesterolChange = { cholesterol = it })

    composeRule.onNodeWithTag(CHOLESTEROL_ENTRY_FIELD_TEST_TAG).performTextInput("1a8.0")

    assertThat(cholesterol.text).isEqualTo("180")
  }

  @Test
  fun pressingDoneOnTheKeyboardShouldSave() {
    var saveClicks = 0
    setContent(onSaveClick = { saveClicks++ })

    composeRule.onNodeWithTag(CHOLESTEROL_ENTRY_FIELD_TEST_TAG).performImeAction()

    assertThat(saveClicks).isEqualTo(1)
  }

  @Test
  fun theProgressShouldBeShownInsteadOfTheField() {
    setContent(showProgress = true)

    composeRule.onNodeWithTag(CHOLESTEROL_ENTRY_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(CHOLESTEROL_ENTRY_FIELD_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theErrorShouldBeShownWhenThereIsOne() {
    setContent(errorMessage = "Cholesterol cannot be less than 25")

    composeRule.onNodeWithTag(CHOLESTEROL_ENTRY_ERROR_TEST_TAG).assertTextEquals("Cholesterol cannot be less than 25")
  }

  @Test
  fun theErrorShouldNotBeShownWhenThereIsNone() {
    setContent(errorMessage = null)

    composeRule.onNodeWithTag(CHOLESTEROL_ENTRY_ERROR_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      cholesterol: () -> TextFieldValue = { TextFieldValue("") },
      showProgress: Boolean = false,
      errorMessage: String? = null,
      onCholesterolChange: (TextFieldValue) -> Unit = {},
      onSaveClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        CholesterolEntrySheetView(
            cholesterol = cholesterol(),
            showProgress = showProgress,
            errorMessage = errorMessage,
            onCholesterolChange = onCholesterolChange,
            onSaveClick = onSaveClick,
            onHardwareBackPress = {}
        )
      }
    }
  }
}
