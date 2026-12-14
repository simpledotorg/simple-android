package org.simple.clinic.facility.alertchange

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.facility.alertchange.compose.ALERT_FACILITY_CHANGE_CHANGE_TEST_TAG
import org.simple.clinic.facility.alertchange.compose.ALERT_FACILITY_CHANGE_YES_TEST_TAG
import org.simple.clinic.facility.alertchange.compose.AlertFacilityChangeSheetContent

class AlertFacilityChangeSheetContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theCurrentFacilityNameShouldBeShown() {
    setContent(facilityName = "PHC Obvious")

    val expectedText = composeRule.activity.getString(R.string.alertfacilitychange_facility_name, "PHC Obvious")
    composeRule.onNodeWithText(expectedText).assertIsDisplayed()
  }

  @Test
  fun clickingOnYesShouldContinueWithTheCurrentFacility() {
    var yesClicks = 0
    setContent(onYesClick = { yesClicks++ })

    composeRule.onNodeWithTag(ALERT_FACILITY_CHANGE_YES_TEST_TAG).performClick()

    assertThat(yesClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnChangeShouldOpenTheFacilityChangeScreen() {
    var changeClicks = 0
    setContent(onChangeClick = { changeClicks++ })

    composeRule.onNodeWithTag(ALERT_FACILITY_CHANGE_CHANGE_TEST_TAG).performClick()

    assertThat(changeClicks).isEqualTo(1)
  }

  private fun setContent(
      facilityName: String = "PHC Obvious",
      onChangeClick: () -> Unit = {},
      onYesClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        AlertFacilityChangeSheetContent(
            facilityName = facilityName,
            onChangeClick = onChangeClick,
            onYesClick = onYesClick
        )
      }
    }
  }
}
