package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.material.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class CardOverToolbarBandTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun the_card_content_should_be_shown() {
    composeRule.setContent {
      SimpleTheme {
        CardOverToolbarBand {
          Text(text = "Enter PIN")
        }
      }
    }

    composeRule.onNodeWithText("Enter PIN").assertIsDisplayed()
  }

  @Test
  fun the_facility_name_should_be_shown() {
    composeRule.setContent {
      SimpleTheme {
        FacilityNameLabel(
            facilityName = "CHC Bucho",
            textTestTag = "FACILITY_NAME"
        )
      }
    }

    composeRule.onNodeWithTag("FACILITY_NAME").assertIsDisplayed().assertTextEquals("CHC Bucho")
  }
}
