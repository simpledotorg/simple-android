package org.simple.clinic.widgets.compose

import androidx.activity.ComponentActivity
import androidx.compose.material.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class SearchTopAppBarTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun clicking_back_should_report_the_click() {
    var backClicked = false
    setContent(showProgress = false, onBackClick = { backClicked = true })

    composeRule.onNodeWithTag(BACK_TAG).performClick()

    assertThat(backClicked).isTrue()
  }

  @Test
  fun the_field_and_actions_should_be_shown() {
    setContent(showProgress = false)

    composeRule.onNodeWithText("Field").assertIsDisplayed()
    composeRule.onNodeWithText("Action").assertIsDisplayed()
  }

  @Test
  fun the_progress_should_be_shown_only_when_in_progress() {
    setContent(showProgress = true)

    composeRule.onNodeWithTag(PROGRESS_TAG).assertIsDisplayed()
  }

  @Test
  fun the_progress_should_be_hidden_when_not_in_progress() {
    setContent(showProgress = false)

    composeRule.onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
  }

  private fun setContent(showProgress: Boolean, onBackClick: () -> Unit = {}) {
    composeRule.setContent {
      SimpleTheme {
        SearchTopAppBar(
            onBackClick = onBackClick,
            showProgress = showProgress,
            backButtonTestTag = BACK_TAG,
            progressTestTag = PROGRESS_TAG,
            actions = { Text(text = "Action") }
        ) {
          Text(text = "Field")
        }
      }
    }
  }

  private companion object {
    const val BACK_TAG = "BACK"
    const val PROGRESS_TAG = "PROGRESS"
  }
}
