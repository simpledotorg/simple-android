package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class PinEntryFieldTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val fieldTag = "PIN_FIELD"

  @Test
  fun one_slot_should_be_shown_for_each_digit_of_the_length() {
    setContent(length = 6)

    composeRule.onAllNodesWithTag(PIN_ENTRY_FIELD_SLOT_TEST_TAG, useUnmergedTree = true).assertCountEquals(6)
  }

  @Test
  fun only_ascii_digits_should_be_accepted_up_to_the_length() {
    var value = ""
    setContent(length = 4, onValueChange = { value = it })

    composeRule.onNodeWithTag(fieldTag).performTextInput("1a২3456")

    assertThat(value).isEqualTo("1345")
  }

  @Test
  fun typed_digits_should_be_masked_when_masked() {
    setContent(length = 4, masked = true)

    composeRule.onNodeWithTag(fieldTag).performTextInput("12")

    composeRule.onAllNodesWithText(PIN_ENTRY_FIELD_MASK, useUnmergedTree = true).assertCountEquals(2)
  }

  @Test
  fun typed_digits_should_be_shown_when_not_masked() {
    setContent(length = 6, masked = false)

    composeRule.onNodeWithTag(fieldTag).performTextInput("123")

    composeRule.onAllNodesWithText(PIN_ENTRY_FIELD_MASK, useUnmergedTree = true).assertCountEquals(0)
    composeRule.onAllNodesWithText("2", useUnmergedTree = true).assertCountEquals(1)
  }

  @Test
  fun a_masked_field_should_be_a_password_that_does_not_expose_the_digits() {
    setContent(length = 4, masked = true)

    composeRule.onNodeWithTag(fieldTag).performTextInput("1234")

    composeRule.onNodeWithTag(fieldTag)
        .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
        .assert(
            SemanticsMatcher("EditableText has no digits") { node ->
              node.config.getOrNull(SemanticsProperties.EditableText)?.text?.none(Char::isDigit) == true
            }
        )
  }

  @Test
  fun an_unmasked_field_should_not_be_a_password() {
    setContent(length = 6, masked = false)

    composeRule.onNodeWithTag(fieldTag).performTextInput("123")

    composeRule.onNodeWithTag(fieldTag)
        .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Password))
        .assert(hasText("123", substring = true))
  }

  @Test
  fun the_done_action_should_be_reported() {
    var doneClicked = false
    setContent(length = 4, onDone = { doneClicked = true })

    composeRule.onNodeWithTag(fieldTag).performImeAction()

    assertThat(doneClicked).isTrue()
  }

  private fun setContent(
      length: Int,
      masked: Boolean = true,
      onValueChange: (String) -> Unit = {},
      onDone: () -> Unit = {}
  ) {
    composeRule.setContent {
      var value by remember { mutableStateOf("") }
      SimpleTheme {
        PinEntryField(
            modifier = Modifier.testTag(fieldTag),
            value = value,
            onValueChange = {
              value = it
              onValueChange(it)
            },
            length = length,
            masked = masked,
            keyboardActions = KeyboardActions(onDone = { onDone() })
        )
      }
    }
  }
}
