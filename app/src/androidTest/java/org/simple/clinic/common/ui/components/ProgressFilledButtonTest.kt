package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class ProgressFilledButtonTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun clicking_the_button_should_call_on_click_when_it_is_not_in_progress() {
    var clicks = 0
    setContent(isInProgress = false, onClick = { clicks++ })

    composeRule.onNodeWithTag(BUTTON_TAG).performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun clicking_the_button_should_do_nothing_while_it_is_in_progress() {
    var clicks = 0
    setContent(isInProgress = true, onClick = { clicks++ })

    composeRule.onNodeWithTag(BUTTON_TAG).performClick()

    assertThat(clicks).isEqualTo(0)
  }

  @Test
  fun the_button_should_report_indeterminate_progress_while_it_is_in_progress() {
    setContent(isInProgress = true, onClick = {})

    composeRule
        .onNodeWithTag(BUTTON_TAG)
        .assert(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
  }

  @Test
  fun the_button_should_not_report_progress_when_it_is_not_in_progress() {
    setContent(isInProgress = false, onClick = {})

    composeRule
        .onNodeWithTag(BUTTON_TAG)
        .assert(!SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
  }

  private fun setContent(isInProgress: Boolean, onClick: () -> Unit) {
    composeRule.setContent {
      SimpleTheme {
        ProgressFilledButton(
            modifier = Modifier.testTag(BUTTON_TAG),
            isInProgress = isInProgress,
            onClick = onClick
        ) {
          Text(text = "Save")
        }
      }
    }
  }

  private companion object {
    const val BUTTON_TAG = "PROGRESS_FILLED_BUTTON"
  }
}
