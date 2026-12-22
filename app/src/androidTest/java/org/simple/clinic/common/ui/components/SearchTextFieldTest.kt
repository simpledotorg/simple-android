package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import com.google.android.material.R as MaterialR

class SearchTextFieldTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val fieldTag = "SEARCH_FIELD"

  @Test
  fun the_hint_should_be_shown_when_the_query_is_empty() {
    setContent()

    composeRule.onNodeWithText("Search", useUnmergedTree = true).assertIsDisplayed()
  }

  @Test
  fun typing_should_report_the_query() {
    var query = ""
    setContent(onValueChange = { query = it })

    composeRule.onNodeWithTag(fieldTag).performTextInput("Anish")

    assertThat(query).isEqualTo("Anish")
  }

  @Test
  fun clicking_the_clear_button_should_clear_the_query() {
    var query = ""
    setContent(onValueChange = { query = it })
    val clearText = InstrumentationRegistry.getInstrumentation().targetContext.getString(MaterialR.string.clear_text_end_icon_content_description)

    composeRule.onNodeWithTag(fieldTag).performTextInput("Anish")
    composeRule.onNodeWithContentDescription(clearText, useUnmergedTree = true).performClick()

    assertThat(query).isEmpty()
  }

  private fun setContent(onValueChange: (String) -> Unit = {}) {
    composeRule.setContent {
      var value by remember { mutableStateOf("") }
      SimpleTheme {
        SearchTextField(
            modifier = Modifier.testTag(fieldTag),
            value = value,
            onValueChange = {
              value = it
              onValueChange(it)
            },
            hint = "Search"
        )
      }
    }
  }
}
