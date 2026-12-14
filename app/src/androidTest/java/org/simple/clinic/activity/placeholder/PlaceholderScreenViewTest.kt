package org.simple.clinic.activity.placeholder

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.activity.placeholder.compose.PLACEHOLDER_LOADING_TEST_TAG
import org.simple.clinic.activity.placeholder.compose.PlaceholderScreenView
import org.simple.clinic.common.ui.theme.SimpleTheme

class PlaceholderScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun loadingMessageShouldNotBeShownBeforeTheDelay() {
    composeRule.setContent {
      SimpleTheme {
        PlaceholderScreenView(showLoading = false)
      }
    }

    composeRule.onNodeWithTag(PLACEHOLDER_LOADING_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun loadingMessageShouldBeShownAfterTheDelay() {
    val title = composeRule.activity.getString(R.string.placeholder_loading_title)
    val message = composeRule.activity.getString(R.string.placeholder_loading_message)

    composeRule.setContent {
      SimpleTheme {
        PlaceholderScreenView(showLoading = true)
      }
    }

    composeRule.onNodeWithTag(PLACEHOLDER_LOADING_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(title).assertIsDisplayed()
    composeRule.onNodeWithText(message).assertIsDisplayed()
  }
}
