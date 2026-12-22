package org.simple.clinic.home.overdue.search

import android.view.KeyEvent.ACTION_DOWN
import android.view.KeyEvent.KEYCODE_DEL
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.home.overdue.search.compose.CHIP_INPUT_CHIP_REMOVE_TEST_TAG
import org.simple.clinic.home.overdue.search.compose.CHIP_INPUT_CHIP_TEST_TAG
import org.simple.clinic.home.overdue.search.compose.CHIP_INPUT_TEXT_FIELD_TEST_TAG
import org.simple.clinic.home.overdue.search.compose.ChipInputAutoCompleteTextField

class ChipInputAutoCompleteTextFieldTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val allowedCharacters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ 0123456789"

  private var inputs by mutableStateOf(emptyList<String>())
  private var query by mutableStateOf(TextFieldValue(""))

  @Test
  fun searchingForTheTypedTextShouldAddItAsAChip() {
    setContent()

    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).performTextInput("Babri")
    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).performImeAction()

    assertThat(inputs).containsExactly("Babri")
    assertThat(query.text).isEmpty()
    composeRule.onAllNodesWithTag(CHIP_INPUT_CHIP_TEST_TAG).assertCountEquals(1)
  }

  @Test
  fun searchingForBlankTextShouldNotAddAChip() {
    setContent()

    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).performTextInput("  ")
    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).performImeAction()

    assertThat(inputs).isEmpty()
  }

  @Test
  fun charactersThatAreNotAllowedShouldBeDropped() {
    setContent()

    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).performTextInput("Bab-ri!")

    assertThat(query.text).isEqualTo("Babri")
  }

  @Test
  fun clickingOnTheRemoveIconOfAChipShouldRemoveIt() {
    inputs = listOf("Babri", "Ramesh")
    setContent()

    composeRule.onAllNodesWithTag(CHIP_INPUT_CHIP_REMOVE_TEST_TAG)[0].performClick()

    assertThat(inputs).containsExactly("Ramesh")
  }

  @Test
  fun theRemoveIconOfAChipShouldBeLabelledAndHaveAMinimumTouchTarget() {
    inputs = listOf("Babri")
    setContent()

    val removeIcon = composeRule
        .onNodeWithContentDescription(composeRule.activity.getString(R.string.overdue_search_remove_chip_content_description, "Babri"))
    val touchBounds = removeIcon.fetchSemanticsNode().touchBoundsInRoot
    val minimumTouchTargetSize = with(composeRule.density) { 48.dp.toPx() }

    assertThat(touchBounds.width).isAtLeast(minimumTouchTargetSize)
    assertThat(touchBounds.height).isAtLeast(minimumTouchTargetSize)

    removeIcon.performClick()

    assertThat(inputs).isEmpty()
  }

  @Test
  fun pressingDeleteOnAnEmptyFieldShouldRemoveTheLastChip() {
    inputs = listOf("Babri", "Ramesh")
    setContent()

    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).performClick()
    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG)
        .performKeyPress(KeyEvent(android.view.KeyEvent(ACTION_DOWN, KEYCODE_DEL)))

    assertThat(inputs).containsExactly("Babri")
  }

  @Test
  fun theTextFieldShouldKeepItsMinimumWidthNextToWideChips() {
    val name = "Ramesh Kumar Singh Chauhan Prasad"
    val minimumFieldWidth = with(composeRule.density) { (128.dp - 8.dp).toPx() }
    setContent()

    (4..name.length).forEach { length ->
      inputs = listOf(name.take(length), name.take(length))
      composeRule.waitForIdle()

      val fieldWidth = composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).fetchSemanticsNode().boundsInRoot.width

      assertWithMessage("text field width with two chips of $length characters")
          .that(fieldWidth)
          .isAtLeast(minimumFieldWidth)
    }
  }

  @Test
  fun theTextFieldShouldBeLabelledWithTheHint() {
    setContent()

    composeRule
        .onNodeWithContentDescription(composeRule.activity.getString(R.string.overdue_search_hint))
        .assertExists()
  }

  private fun setContent() {
    val hint = composeRule.activity.getString(R.string.overdue_search_hint)

    composeRule.setContent {
      SimpleTheme {
        ChipInputAutoCompleteTextField(
            inputs = inputs,
            query = query,
            hint = hint,
            allowedCharacters = allowedCharacters,
            onQueryChange = { query = it },
            onInputsChange = { inputs = it }
        )
      }
    }
  }
}
