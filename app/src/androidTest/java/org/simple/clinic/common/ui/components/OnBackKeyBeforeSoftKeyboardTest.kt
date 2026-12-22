package org.simple.clinic.common.ui.components

import android.view.KeyEvent
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class OnBackKeyBeforeSoftKeyboardTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val fieldTag = "FIELD"

  private var backPressCount = 0

  @Test
  fun pressing_back_on_a_focused_field_should_call_the_callback_once() {
    setContent()

    composeRule.onNodeWithTag(fieldTag).requestFocus()
    dispatchKeyEventPreIme(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)
    dispatchKeyEventPreIme(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK)

    composeRule.runOnIdle {
      assertThat(backPressCount).isEqualTo(1)
    }
  }

  @Test
  fun the_callback_should_be_called_when_the_back_key_is_released() {
    setContent()

    composeRule.onNodeWithTag(fieldTag).requestFocus()
    dispatchKeyEventPreIme(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)
    composeRule.runOnIdle {
      assertThat(backPressCount).isEqualTo(0)
    }

    dispatchKeyEventPreIme(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK)
    composeRule.runOnIdle {
      assertThat(backPressCount).isEqualTo(1)
    }
  }

  @Test
  fun pressing_other_keys_should_not_call_the_callback() {
    setContent()

    composeRule.onNodeWithTag(fieldTag).requestFocus()
    listOf(KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_DEL, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_ESCAPE).forEach { keyCode ->
      dispatchKeyEventPreIme(KeyEvent.ACTION_DOWN, keyCode)
      dispatchKeyEventPreIme(KeyEvent.ACTION_UP, keyCode)
    }

    composeRule.runOnIdle {
      assertThat(backPressCount).isEqualTo(0)
    }
  }

  private fun dispatchKeyEventPreIme(action: Int, keyCode: Int) {
    composeRule.runOnUiThread {
      val content = composeRule.activity.findViewById<ViewGroup>(android.R.id.content)
      content.dispatchKeyEventPreIme(KeyEvent(action, keyCode))
    }
    composeRule.waitForIdle()
  }

  private fun setContent() {
    composeRule.setContent {
      SimpleTheme {
        Column(modifier = Modifier.onBackKeyBeforeSoftKeyboard(onBackPress = { backPressCount++ })) {
          BasicTextField(
              value = "120",
              onValueChange = {},
              modifier = Modifier.testTag(fieldTag)
          )
        }
      }
    }

    composeRule.onNodeWithTag(fieldTag).requestFocus()
    composeRule.onNodeWithTag(fieldTag).assertIsFocused()
  }
}
