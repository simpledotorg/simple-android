package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class ButtonFrameTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun the_frame_content_should_be_shown_and_clickable() {
    var clicked = false
    composeRule.setContent {
      SimpleTheme {
        ButtonFrame(windowInsets = ButtonFrameDefaults.NoWindowInsets) {
          ProgressFilledButton(
              modifier = Modifier
                  .fillMaxWidth()
                  .testTag("SAVE"),
              isInProgress = false,
              onClick = { clicked = true }
          ) {
            Text(text = "Save")
          }
        }
      }
    }

    composeRule.onNodeWithTag("SAVE").performClick()

    assertThat(clicked).isTrue()
  }

  @Test
  fun clicking_the_filled_button_with_frame_should_report_the_click() {
    var clicked = false
    composeRule.setContent {
      SimpleTheme {
        FilledButtonWithFrame(
            testTag = "DONE",
            onClick = { clicked = true }
        ) {
          Text(text = "Done")
        }
      }
    }

    composeRule.onNodeWithText("Done").assertIsDisplayed()
    composeRule.onNodeWithTag("DONE").performClick()

    assertThat(clicked).isTrue()
  }

  @Test
  fun the_filled_button_with_frame_should_be_disabled_when_not_enabled() {
    composeRule.setContent {
      SimpleTheme {
        FilledButtonWithFrame(
            testTag = "DONE",
            enabled = false,
            onClick = {}
        ) {
          Text(text = "Done")
        }
      }
    }

    composeRule.onNodeWithTag("DONE").assertIsNotEnabled()
  }
}
