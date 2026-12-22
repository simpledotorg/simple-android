package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class ConfirmationSheetContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun the_title_message_and_button_clicks_should_work() {
    var negativeClicked = false
    var positiveClicked = false
    composeRule.setContent {
      SimpleTheme {
        ConfirmationSheetContent(
            title = "Change facility?",
            message = "PHC Obvious",
            negativeButtonText = "Cancel",
            positiveButtonText = "Yes",
            onNegativeClick = { negativeClicked = true },
            onPositiveClick = { positiveClicked = true },
            negativeButtonTestTag = "NEGATIVE",
            positiveButtonTestTag = "POSITIVE"
        )
      }
    }

    composeRule.onNodeWithText("Change facility?").assertIsDisplayed()
    composeRule.onNodeWithText("PHC Obvious").assertIsDisplayed()
    composeRule.onNodeWithText("CANCEL").assertIsDisplayed()

    composeRule.onNodeWithTag("NEGATIVE").performClick()
    assertThat(negativeClicked).isTrue()

    composeRule.onNodeWithTag("POSITIVE").performClick()
    assertThat(positiveClicked).isTrue()
  }
}
