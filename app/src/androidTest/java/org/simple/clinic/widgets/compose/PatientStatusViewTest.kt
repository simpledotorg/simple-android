package org.simple.clinic.widgets.compose

import androidx.activity.ComponentActivity
import androidx.compose.material.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

class PatientStatusViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val statusTag = "PATIENT_STATUS"

  @Test
  fun theStatusTextShouldBeShown() {
    composeRule.setContent {
      SimpleTheme {
        PatientStatusView(
            text = "Died",
            icon = painterResource(R.drawable.ic_patient_dead_24dp),
            textStyle = SimpleTheme.typography.body0Medium
        )
      }
    }

    composeRule.onNodeWithText("Died").assertIsDisplayed()
  }

  @Test
  fun theDefaultColoursShouldBeTheErrorColours() {
    var errorColor = Color.Unspecified
    var onErrorColor = Color.Unspecified
    var expectedTextStyle = TextStyle.Default
    composeRule.setContent {
      SimpleTheme {
        errorColor = MaterialTheme.colors.error
        onErrorColor = MaterialTheme.colors.onError
        expectedTextStyle = MaterialTheme.typography.h6

        PatientStatusView(
            modifier = Modifier.testTag(statusTag),
            text = "Died",
            icon = painterResource(R.drawable.ic_patient_dead_24dp)
        )
      }
    }

    val textStyle = textStyleOf("Died")
    assertThat(textStyle.color).isEqualTo(onErrorColor)
    assertThat(textStyle.fontSize).isEqualTo(expectedTextStyle.fontSize)
    assertThat(statusPixels()).contains(errorColor)
  }

  @Test
  fun theGivenColoursAndTextStyleShouldBeUsed() {
    var expectedTextStyle = TextStyle.Default
    composeRule.setContent {
      SimpleTheme {
        expectedTextStyle = SimpleTheme.typography.body0Medium

        PatientStatusView(
            modifier = Modifier.testTag(statusTag),
            text = "Died",
            icon = painterResource(R.drawable.ic_patient_dead_24dp),
            iconTint = Color.Green,
            textColor = Color.Blue,
            textStyle = expectedTextStyle
        )
      }
    }

    val textStyle = textStyleOf("Died")
    assertThat(textStyle.color).isEqualTo(Color.Blue)
    assertThat(textStyle.fontSize).isEqualTo(expectedTextStyle.fontSize)
    assertThat(textStyle.fontWeight).isEqualTo(expectedTextStyle.fontWeight)
    assertThat(statusPixels()).contains(Color.Green)
  }

  private fun textStyleOf(text: String): TextStyle {
    val textLayoutResults = mutableListOf<TextLayoutResult>()
    composeRule
        .onNodeWithText(text)
        .fetchSemanticsNode()
        .config[SemanticsActions.GetTextLayoutResult]
        .action
        ?.invoke(textLayoutResults)

    return textLayoutResults.single().layoutInput.style
  }

  private fun statusPixels(): Set<Color> {
    val pixelMap = composeRule.onNodeWithTag(statusTag).captureToImage().toPixelMap()

    return buildSet {
      for (x in 0 until pixelMap.width) {
        for (y in 0 until pixelMap.height) {
          add(pixelMap[x, y])
        }
      }
    }
  }
}
