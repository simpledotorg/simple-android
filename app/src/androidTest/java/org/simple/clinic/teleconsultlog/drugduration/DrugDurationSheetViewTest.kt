package org.simple.clinic.teleconsultlog.drugduration

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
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
import org.simple.clinic.teleconsultlog.drugduration.compose.DRUG_DURATION_ERROR_TEST_TAG
import org.simple.clinic.teleconsultlog.drugduration.compose.DRUG_DURATION_FIELD_TEST_TAG
import org.simple.clinic.teleconsultlog.drugduration.compose.DRUG_DURATION_TITLE_TEST_TAG
import org.simple.clinic.teleconsultlog.drugduration.compose.DrugDurationSheetView

class DrugDurationSheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theTitleAndDurationShouldBeShownAndTheFieldFocused() {
    setContent(initialDuration = "30")

    composeRule.onNodeWithTag(DRUG_DURATION_TITLE_TEST_TAG).assertTextEquals("Amlodipine 10 mg")
    composeRule.onNodeWithTag(DRUG_DURATION_FIELD_TEST_TAG)
        .assertTextEquals("30")
        .assertIsFocused()
    composeRule.onNodeWithTag(DRUG_DURATION_ERROR_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun typingShouldOnlyAcceptDigits() {
    val changes = mutableListOf<String>()
    setContent(initialDuration = "", onDurationChange = { changes.add(it) })

    composeRule.onNodeWithTag(DRUG_DURATION_FIELD_TEST_TAG).performTextInput("1a5")

    composeRule.onNodeWithTag(DRUG_DURATION_FIELD_TEST_TAG).assertTextEquals("15")
    assertThat(changes.last()).isEqualTo("15")
  }

  @Test
  fun theErrorShouldBeShown() {
    setContent(initialDuration = "", error = "Enter a duration")

    composeRule.onNodeWithTag(DRUG_DURATION_ERROR_TEST_TAG)
        .assertIsDisplayed()
        .assertTextEquals("Enter a duration")
  }

  @Test
  fun pressingDoneOnTheKeyboardShouldSave() {
    var doneClicks = 0
    setContent(initialDuration = "30", onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(DRUG_DURATION_FIELD_TEST_TAG).performImeAction()

    assertThat(doneClicks).isEqualTo(1)
  }

  private fun setContent(
      initialDuration: String,
      error: String? = null,
      onDurationChange: (String) -> Unit = {},
      onDoneClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      var duration by remember { mutableStateOf(TextFieldValue(initialDuration)) }

      SimpleTheme {
        DrugDurationSheetView(
            title = "Amlodipine 10 mg",
            duration = duration,
            error = error,
            onDurationChange = {
              duration = it
              onDurationChange(it.text)
            },
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
