package org.simple.clinic.widgets.compose

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class SelectableListCardTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val testTags = SelectableListCardTestTags(
      title = "TITLE",
      list = "LIST",
      progress = "PROGRESS",
      error = "ERROR",
      retry = "RETRY"
  )

  @Test
  fun the_progress_should_be_shown_while_loading() {
    setContent(isLoading = true, errorMessage = null, items = emptyList())

    composeRule.onNodeWithTag("PROGRESS").assertIsDisplayed()
    composeRule.onNodeWithTag("LIST").assertDoesNotExist()
  }

  @Test
  fun the_error_should_be_shown_and_retry_should_be_reported() {
    var retryClicked = false
    setContent(isLoading = false, errorMessage = "Something went wrong", items = emptyList(), onRetryClick = { retryClicked = true })

    composeRule.onNodeWithText("Something went wrong").assertIsDisplayed()
    composeRule.onNodeWithTag("RETRY").performClick()

    assertThat(retryClicked).isTrue()
  }

  @Test
  fun the_items_should_be_shown_and_clicks_reported() {
    var clickedItem: String? = null
    setContent(isLoading = false, errorMessage = null, items = listOf("India", "Bangladesh"), selected = "India", onItemClick = { clickedItem = it })

    composeRule.onNodeWithTag("TITLE").assertIsDisplayed()
    composeRule.onNodeWithText("India").assertIsSelected()
    composeRule.onNodeWithText("Bangladesh").performClick()

    assertThat(clickedItem).isEqualTo("Bangladesh")
  }

  @Test
  fun items_with_the_same_key_should_not_crash_the_list() {
    setContent(isLoading = false, errorMessage = null, items = listOf("Punjab", "Punjab"))

    composeRule.onNodeWithTag("LIST").assertIsDisplayed()
  }

  private fun setContent(
      isLoading: Boolean,
      errorMessage: String?,
      items: List<String>,
      selected: String? = null,
      onRetryClick: () -> Unit = {},
      onItemClick: (String) -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        SelectableListCard(
            title = "Select",
            isLoading = isLoading,
            errorMessage = errorMessage,
            onRetryClick = onRetryClick,
            testTags = testTags
        ) {
          selectableListItems(items = items, itemKey = { it }) { item ->
            SelectableListItem(
                text = item,
                selected = item == selected,
                showDivider = true,
                onClick = { onItemClick(item) }
            )
          }
        }
      }
    }
  }
}
