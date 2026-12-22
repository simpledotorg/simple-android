package org.simple.clinic.removeoverdueappointment

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.contactpatient.RemoveAppointmentReason
import org.simple.clinic.removeoverdueappointment.RemoveAppointmentReasonItem
import org.simple.clinic.removeoverdueappointment.compose.REMOVE_OVERDUE_APPOINTMENT_BACK_TEST_TAG
import org.simple.clinic.removeoverdueappointment.compose.REMOVE_OVERDUE_APPOINTMENT_DONE_TEST_TAG
import org.simple.clinic.removeoverdueappointment.compose.RemoveOverdueAppointmentScreenView
import org.simple.clinic.removeoverdueappointment.compose.removeAppointmentReasonTestTag

class RemoveOverdueAppointmentScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theToolbarTitleAndReasonsShouldBeShown() {
    setContent()

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.contactpatient_select_a_reason)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.contactpatient_patient_already_visited)).assertIsDisplayed()
  }

  @Test
  fun theSelectedReasonShouldBeMarkedAsSelected() {
    setContent(selectedReason = RemoveAppointmentReason.NotResponding)

    composeRule.onNodeWithTag(removeAppointmentReasonTestTag(RemoveAppointmentReason.NotResponding)).assertIsSelected()
    composeRule.onNodeWithTag(removeAppointmentReasonTestTag(RemoveAppointmentReason.AlreadyVisited)).assertIsNotSelected()
  }

  @Test
  fun clickingOnAReasonShouldNotifyTheClickedReason() {
    val clickedReasons = mutableListOf<RemoveAppointmentReason>()
    setContent(onReasonClick = { clickedReasons.add(it) })

    composeRule.onNodeWithTag(removeAppointmentReasonTestTag(RemoveAppointmentReason.PhoneNumberNotWorking)).performClick()

    assertThat(clickedReasons).containsExactly(RemoveAppointmentReason.PhoneNumberNotWorking)
  }

  @Test
  fun theDoneButtonShouldBeDisabledWhenNoReasonIsSelected() {
    setContent(isDoneButtonEnabled = false)

    composeRule.onNodeWithTag(REMOVE_OVERDUE_APPOINTMENT_DONE_TEST_TAG).assertIsNotEnabled()
  }

  @Test
  fun clickingOnDoneShouldNotifyTheClick() {
    var doneClicks = 0
    setContent(
        selectedReason = RemoveAppointmentReason.Died,
        isDoneButtonEnabled = true,
        onDoneClick = { doneClicks++ }
    )

    composeRule.onNodeWithTag(REMOVE_OVERDUE_APPOINTMENT_DONE_TEST_TAG)
        .assertIsEnabled()
        .performClick()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnCloseShouldNotifyTheBackClick() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(REMOVE_OVERDUE_APPOINTMENT_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun setContent(
      selectedReason: RemoveAppointmentReason? = null,
      isDoneButtonEnabled: Boolean = false,
      onBackClick: () -> Unit = {},
      onReasonClick: (RemoveAppointmentReason) -> Unit = {},
      onDoneClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        RemoveOverdueAppointmentScreenView(
            reasons = RemoveAppointmentReasonItem.from(RemoveAppointmentReason.entries, selectedReason),
            isDoneButtonEnabled = isDoneButtonEnabled,
            onBackClick = onBackClick,
            onReasonClick = onReasonClick,
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
