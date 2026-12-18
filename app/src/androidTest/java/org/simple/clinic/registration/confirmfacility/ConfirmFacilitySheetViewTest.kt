package org.simple.clinic.registration.confirmfacility

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.confirmfacility.compose.CONFIRM_FACILITY_CANCEL_TEST_TAG
import org.simple.clinic.registration.confirmfacility.compose.CONFIRM_FACILITY_NAME_TEST_TAG
import org.simple.clinic.registration.confirmfacility.compose.CONFIRM_FACILITY_YES_TEST_TAG
import org.simple.clinic.registration.confirmfacility.compose.ConfirmFacilitySheetView

class ConfirmFacilitySheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theTitleAndTheFacilityNameShouldBeShown() {
    val title = composeRule.activity.getString(R.string.registrationconfirmfacility_title)

    setContent(facilityName = "PHC Obvious")

    composeRule.onNodeWithText(title).assertIsDisplayed()
    composeRule.onNodeWithTag(CONFIRM_FACILITY_NAME_TEST_TAG).assertTextEquals("PHC Obvious")
  }

  @Test
  fun clickingOnYesShouldConfirmTheFacility() {
    var yesClicks = 0
    setContent(onYesClick = { yesClicks++ })

    composeRule.onNodeWithTag(CONFIRM_FACILITY_YES_TEST_TAG).performClick()

    assertThat(yesClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnCancelShouldDismissTheSheet() {
    var cancelClicks = 0
    setContent(onCancelClick = { cancelClicks++ })

    composeRule.onNodeWithTag(CONFIRM_FACILITY_CANCEL_TEST_TAG).performClick()

    assertThat(cancelClicks).isEqualTo(1)
  }

  private fun setContent(
      facilityName: String = "PHC Obvious",
      onYesClick: () -> Unit = {},
      onCancelClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        ConfirmFacilitySheetView(
            facilityName = facilityName,
            onYesClick = onYesClick,
            onCancelClick = onCancelClick
        )
      }
    }
  }
}
