package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class RadioButtonRowTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun the_row_should_reflect_the_selected_state() {
    composeRule.setContent {
      SimpleTheme {
        RadioButtonRow(text = "Yes", selected = true, onClick = {})
      }
    }

    composeRule.onNodeWithText("Yes").assertIsSelected()
  }

  @Test
  fun the_row_should_reflect_the_unselected_state() {
    composeRule.setContent {
      SimpleTheme {
        RadioButtonRow(text = "No", selected = false, onClick = {})
      }
    }

    composeRule.onNodeWithText("No").assertIsNotSelected()
  }

  @Test
  fun clicking_the_row_should_report_the_click() {
    var clicked = false
    composeRule.setContent {
      SimpleTheme {
        RadioButtonRow(text = "Waiting", selected = false, onClick = { clicked = true })
      }
    }

    composeRule.onNodeWithText("Waiting").performClick()

    assertThat(clicked).isTrue()
  }
}
