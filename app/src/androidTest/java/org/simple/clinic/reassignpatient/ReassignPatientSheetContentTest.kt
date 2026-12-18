package org.simple.clinic.reassignpatient

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.reassignpatient.compose.REASSIGN_PATIENT_CHANGE_TEST_TAG
import org.simple.clinic.reassignpatient.compose.REASSIGN_PATIENT_FACILITY_NAME_TEST_TAG
import org.simple.clinic.reassignpatient.compose.REASSIGN_PATIENT_NOT_NOW_TEST_TAG
import org.simple.clinic.reassignpatient.compose.ReassignPatientSheetContent

class ReassignPatientSheetContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theAssignedFacilityNameShouldBeShown() {
    setContent(assignedFacilityName = "UHC Bandaragama")

    composeRule.onNodeWithTag(REASSIGN_PATIENT_FACILITY_NAME_TEST_TAG).assertTextEquals("UHC Bandaragama")
  }

  @Test
  fun clickingOnNotNowShouldNotifyTheSheet() {
    var notNowClicks = 0
    setContent(onNotNowClick = { notNowClicks++ })

    composeRule.onNodeWithTag(REASSIGN_PATIENT_NOT_NOW_TEST_TAG).performClick()

    assertThat(notNowClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnChangeShouldNotifyTheSheet() {
    var changeClicks = 0
    setContent(onChangeClick = { changeClicks++ })

    composeRule.onNodeWithTag(REASSIGN_PATIENT_CHANGE_TEST_TAG).performClick()

    assertThat(changeClicks).isEqualTo(1)
  }

  private fun setContent(
      assignedFacilityName: String = "UHC Bandaragama",
      onNotNowClick: () -> Unit = {},
      onChangeClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        ReassignPatientSheetContent(
            assignedFacilityName = assignedFacilityName,
            onNotNowClick = onNotNowClick,
            onChangeClick = onChangeClick
        )
      }
    }
  }
}
