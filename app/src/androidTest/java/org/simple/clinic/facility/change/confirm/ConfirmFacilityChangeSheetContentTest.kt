package org.simple.clinic.facility.change.confirm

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
import org.simple.clinic.facility.change.confirm.compose.CONFIRM_FACILITY_CHANGE_CANCEL_TEST_TAG
import org.simple.clinic.facility.change.confirm.compose.CONFIRM_FACILITY_CHANGE_YES_TEST_TAG
import org.simple.clinic.facility.change.confirm.compose.ConfirmFacilityChangeSheetContent

class ConfirmFacilityChangeSheetContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theSelectedFacilityNameShouldBeShown() {
    setContent(facilityName = "PHC Obvious")

    val expectedText = composeRule.activity.getString(R.string.confirmfacilitychange_facility_name, "PHC Obvious")
    composeRule.onNodeWithText(expectedText).assertIsDisplayed()
  }

  @Test
  fun clickingOnYesShouldConfirmTheFacilityChange() {
    var yesClicks = 0
    setContent(onYesClick = { yesClicks++ })

    composeRule.onNodeWithTag(CONFIRM_FACILITY_CHANGE_YES_TEST_TAG).performClick()

    assertThat(yesClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnCancelShouldCloseTheSheet() {
    var cancelClicks = 0
    setContent(onCancelClick = { cancelClicks++ })

    composeRule.onNodeWithTag(CONFIRM_FACILITY_CHANGE_CANCEL_TEST_TAG).performClick()

    assertThat(cancelClicks).isEqualTo(1)
  }

  private fun setContent(
      facilityName: String = "PHC Obvious",
      onCancelClick: () -> Unit = {},
      onYesClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        ConfirmFacilityChangeSheetContent(
            facilityName = facilityName,
            onCancelClick = onCancelClick,
            onYesClick = onYesClick
        )
      }
    }
  }
}
