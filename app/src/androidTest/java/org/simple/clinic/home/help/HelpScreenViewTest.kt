package org.simple.clinic.home.help

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.home.help.compose.HELP_BACK_BUTTON_TEST_TAG
import org.simple.clinic.home.help.compose.HELP_NO_CONTENT_TEST_TAG
import org.simple.clinic.home.help.compose.HELP_PROGRESS_TEST_TAG
import org.simple.clinic.home.help.compose.HELP_TRY_AGAIN_BUTTON_TEST_TAG
import org.simple.clinic.home.help.compose.HelpScreenView

class HelpScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun whenThereIsNoHelpContentThenShowTheErrorMessage() {
    setContent(showNoContent = true, errorMessage = R.string.help_something_went_wrong)

    composeRule.onNodeWithTag(HELP_NO_CONTENT_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.help_something_went_wrong)).assertIsDisplayed()
  }

  @Test
  fun clickingOnTryAgainShouldNotifyTheScreen() {
    var clicks = 0
    setContent(showNoContent = true, onTryAgainClick = { clicks++ })

    composeRule.onNodeWithTag(HELP_TRY_AGAIN_BUTTON_TEST_TAG).performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun whenLoadingThenShowTheProgressIndicator() {
    setContent(showNoContent = false, showProgress = true)

    composeRule.onNodeWithTag(HELP_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(HELP_NO_CONTENT_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    var clicks = 0
    setContent(onBackClick = { clicks++ })

    composeRule.onNodeWithTag(HELP_BACK_BUTTON_TEST_TAG).performClick()

    assertThat(clicks).isEqualTo(1)
  }

  private fun setContent(
      showNoContent: Boolean = true,
      showProgress: Boolean = false,
      errorMessage: Int = R.string.help_no_connection,
      onBackClick: () -> Unit = {},
      onTryAgainClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        HelpScreenView(
            showWebView = false,
            showNoContent = showNoContent,
            showProgress = showProgress,
            errorMessage = errorMessage,
            onBackClick = onBackClick,
            onTryAgainClick = onTryAgainClick
        )
      }
    }
  }
}
