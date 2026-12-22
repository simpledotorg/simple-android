package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class SharedListComponentsTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun the_empty_state_message_should_show_the_title_and_message() {
    composeRule.setContent {
      SimpleTheme {
        EmptyStateMessage(title = "No results", message = "Try another name", topPadding = 64.dp)
      }
    }

    composeRule.onNodeWithText("No results").assertIsDisplayed()
    composeRule.onNodeWithText("Try another name").assertIsDisplayed()
  }

  @Test
  fun the_section_header_should_be_uppercase() {
    composeRule.setContent {
      SimpleTheme {
        SectionHeader(text = "All facilities")
      }
    }

    composeRule.onNodeWithText("ALL FACILITIES").assertIsDisplayed()
  }

  @Test
  fun the_sheet_header_should_show_the_title_and_description() {
    composeRule.setContent {
      SimpleTheme {
        SheetHeader(title = "Select type", description = "Choose one", titleTestTag = "TITLE")
      }
    }

    composeRule.onNodeWithTag("TITLE").assertTextEquals("Select type")
    composeRule.onNodeWithText("Choose one").assertIsDisplayed()
  }

  @Test
  fun clicking_a_sheet_option_should_report_the_click() {
    var clicked = false
    composeRule.setContent {
      SimpleTheme {
        SheetOptionItem(
            modifier = Modifier.testTag("OPTION"),
            text = "Fasting",
            onClick = { clicked = true },
            showDivider = true
        )
      }
    }

    composeRule.onNodeWithTag("OPTION").assertTextEquals("Fasting").performClick()

    assertThat(clicked).isTrue()
  }

  @Test
  fun the_error_text_should_be_shown() {
    composeRule.setContent {
      SimpleTheme {
        ErrorText(modifier = Modifier.testTag("ERROR"), text = "Something went wrong")
      }
    }

    composeRule.onNodeWithTag("ERROR").assertTextEquals("Something went wrong")
  }
}
