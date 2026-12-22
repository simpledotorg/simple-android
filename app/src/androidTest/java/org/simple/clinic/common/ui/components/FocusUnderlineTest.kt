package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.annotation.DimenRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

class FocusUnderlineTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val boxTag = "BOX"

  private val background = Color.White

  private var isFocused by mutableStateOf(false)

  private var focusedColor = Color.Unspecified

  private var unfocusedColor = Color.Unspecified

  @Test
  fun a_focused_underline_should_be_a_2dp_primary_line_at_the_bottom() {
    isFocused = true
    setContent()

    assertUnderline(thickness = R.dimen.spacing_2, color = focusedColor)
  }

  @Test
  fun an_unfocused_underline_should_be_a_1dp_faded_line_at_the_bottom() {
    isFocused = false
    setContent()

    assertUnderline(thickness = R.dimen.spacing_1, color = unfocusedColor)
  }

  @Test
  fun the_underline_should_follow_focus_changes() {
    isFocused = false
    setContent()
    assertUnderline(thickness = R.dimen.spacing_1, color = unfocusedColor)

    composeRule.runOnIdle { isFocused = true }
    assertUnderline(thickness = R.dimen.spacing_2, color = focusedColor)

    composeRule.runOnIdle { isFocused = false }
    assertUnderline(thickness = R.dimen.spacing_1, color = unfocusedColor)
  }

  private fun setContent() {
    composeRule.setContent {
      SimpleTheme {
        focusedColor = SimpleTheme.colors.material.primary.compositeOver(background)
        unfocusedColor = SimpleTheme.colors.material.onSurface.copy(alpha = 0.42f).compositeOver(background)

        Box(
            modifier = Modifier
                .size(width = dimensionResource(R.dimen.spacing_24), height = dimensionResource(R.dimen.spacing_16))
                .background(background)
                .focusUnderline(isFocused = isFocused)
                .testTag(boxTag)
        )
      }
    }
  }

  private fun assertUnderline(@DimenRes thickness: Int, color: Color) {
    val pixels = composeRule.onNodeWithTag(boxTag).captureToImage().toPixelMap()
    val thicknessPx = composeRule.activity.resources.getDimension(thickness)
    val x = pixels.width / 2
    val lastRow = pixels.height - 1
    val fullyCoveredRows = floor(thicknessPx).toInt()
    val firstUncoveredRow = pixels.height - ceil(thicknessPx).toInt() - 1

    for (y in (pixels.height - fullyCoveredRows)..lastRow) {
      assertColor(actual = pixels[x, y], expected = color, row = y)
    }
    assertColor(actual = pixels[x, firstUncoveredRow], expected = background, row = firstUncoveredRow)
  }

  private fun assertColor(actual: Color, expected: Color, row: Int) {
    val tolerance = 3f / 255f
    val matches = abs(actual.red - expected.red) <= tolerance &&
        abs(actual.green - expected.green) <= tolerance &&
        abs(actual.blue - expected.blue) <= tolerance
    assertWithMessage("Pixel at row $row was $actual, expected $expected").that(matches).isTrue()
  }
}
