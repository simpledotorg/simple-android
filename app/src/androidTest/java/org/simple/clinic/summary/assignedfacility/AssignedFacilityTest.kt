package org.simple.clinic.summary.assignedfacility

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.assignedfacility.ui.AssignedFacility

class AssignedFacilityTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theAssignedFacilityNameShouldBeShown() {
    composeRule.setContent {
      SimpleTheme {
        AssignedFacility(facilityName = "UHC Khardi") {}
      }
    }

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.assigned_facility_view_title)).assertIsDisplayed()
    composeRule.onNodeWithText("UHC Khardi").assertIsDisplayed()
  }

  @Test
  fun clickingOnChangeShouldNotify() {
    var changeClicks = 0
    composeRule.setContent {
      SimpleTheme {
        AssignedFacility(facilityName = "UHC Khardi") { changeClicks++ }
      }
    }

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.assigned_facility_view_change).uppercase()).performClick()

    assertThat(changeClicks).isEqualTo(1)
  }
}
