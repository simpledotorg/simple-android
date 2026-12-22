package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class KeyboardRequestEffectTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val fieldTag = "FIELD"

  private var keyboardRequestedCount = 0

  private var requestKeyboard by mutableStateOf(false)

  @Test
  fun requesting_the_keyboard_should_focus_the_field_and_report_the_request_once() {
    requestKeyboard = true
    setContent()

    composeRule.onNodeWithTag(fieldTag).assertIsFocused()
    composeRule.runOnIdle {
      assertThat(keyboardRequestedCount).isEqualTo(1)
    }
  }

  @Test
  fun not_requesting_the_keyboard_should_neither_focus_the_field_nor_report_a_request() {
    requestKeyboard = false
    setContent()

    composeRule.onNodeWithTag(fieldTag).assertIsNotFocused()
    composeRule.runOnIdle {
      assertThat(keyboardRequestedCount).isEqualTo(0)
    }
  }

  @Test
  fun requesting_the_keyboard_later_should_focus_the_field_and_report_the_request_once() {
    requestKeyboard = false
    setContent()

    composeRule.runOnIdle { requestKeyboard = true }

    composeRule.onNodeWithTag(fieldTag).assertIsFocused()
    composeRule.runOnIdle {
      assertThat(keyboardRequestedCount).isEqualTo(1)
    }
  }

  private fun setContent() {
    composeRule.setContent {
      SimpleTheme {
        val focusRequester = remember { FocusRequester() }

        BasicTextField(
            value = "",
            onValueChange = {},
            modifier = Modifier
                .focusRequester(focusRequester)
                .testTag(fieldTag)
        )

        KeyboardRequestEffect(
            requestKeyboard = requestKeyboard,
            focusRequester = focusRequester,
            onKeyboardRequested = { keyboardRequestedCount++ }
        )
      }
    }
  }
}
