package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class DateStepperRowTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun the_labels_should_be_shown_and_clicks_reported() {
    var incrementClicked = false
    setContent(decrementEnabled = true, onIncrementClick = { incrementClicked = true })

    composeRule.onNodeWithText("Tomorrow").assertIsDisplayed()
    composeRule.onNodeWithText("11-Nov-2026").assertIsDisplayed()
    composeRule.onNodeWithTag("INCREMENT").performClick()

    assertThat(incrementClicked).isTrue()
  }

  @Test
  fun the_decrement_button_should_be_disabled_when_not_enabled() {
    setContent(decrementEnabled = false)

    composeRule.onNodeWithTag("DECREMENT").assertIsNotEnabled()
  }

  private fun setContent(decrementEnabled: Boolean, onIncrementClick: () -> Unit = {}) {
    composeRule.setContent {
      SimpleTheme {
        DateStepperRow(
            label = "Tomorrow",
            subLabel = "11-Nov-2026",
            decrementPainter = rememberVectorPainter(Icons.Outlined.RemoveCircleOutline),
            incrementPainter = rememberVectorPainter(Icons.Outlined.AddCircleOutline),
            decrementEnabled = decrementEnabled,
            incrementEnabled = true,
            onDecrementClick = {},
            onIncrementClick = onIncrementClick,
            decrementTestTag = "DECREMENT",
            incrementTestTag = "INCREMENT"
        )
      }
    }
  }
}
