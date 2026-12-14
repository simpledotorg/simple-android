package org.simple.clinic.scheduleappointment

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_CHANGE_DATE_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_CHANGE_FACILITY_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_DATE_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_DECREMENT_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_DONE_PROGRESS_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_DONE_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_FACILITY_NAME_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_INCREMENT_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_NEXT_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_NOT_NOW_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.SCHEDULE_APPOINTMENT_TIME_TO_APPOINTMENT_TEST_TAG
import org.simple.clinic.scheduleappointment.compose.ScheduleAppointmentSheetContent

class ScheduleAppointmentSheetContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theAppointmentAndFacilityShouldBeShown() {
    setContent(
        timeToAppointment = "4 weeks",
        appointmentDate = "11-Jan-2027",
        facilityName = "PHC Bhatinda"
    )

    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_TIME_TO_APPOINTMENT_TEST_TAG).assertTextEquals("4 weeks")
    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_DATE_TEST_TAG).assertTextEquals("11-Jan-2027")
    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_FACILITY_NAME_TEST_TAG).assertTextEquals("PHC Bhatinda")
  }

  @Test
  fun clickingOnTheDateSteppersShouldNotifyTheSheet() {
    var decrementClicks = 0
    var incrementClicks = 0
    setContent(
        onDecrementClick = { decrementClicks++ },
        onIncrementClick = { incrementClicks++ }
    )

    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_DECREMENT_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_INCREMENT_TEST_TAG).performClick()

    assertThat(decrementClicks).isEqualTo(1)
    assertThat(incrementClicks).isEqualTo(1)
  }

  @Test
  fun disabledDateSteppersShouldNotBeClickable() {
    var incrementClicks = 0
    setContent(isIncrementEnabled = false, isDecrementEnabled = true, onIncrementClick = { incrementClicks++ })

    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_INCREMENT_TEST_TAG).assertIsNotEnabled().performClick()
    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_DECREMENT_TEST_TAG).assertIsEnabled()

    assertThat(incrementClicks).isEqualTo(0)
  }

  @Test
  fun clickingOnTheChangeButtonsShouldNotifyTheSheet() {
    var changeDateClicks = 0
    var changeFacilityClicks = 0
    setContent(
        onChangeDateClick = { changeDateClicks++ },
        onChangeFacilityClick = { changeFacilityClicks++ }
    )

    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_CHANGE_DATE_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_CHANGE_FACILITY_TEST_TAG).performClick()

    assertThat(changeDateClicks).isEqualTo(1)
    assertThat(changeFacilityClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnNotNowAndDoneShouldNotifyTheSheet() {
    var notNowClicks = 0
    var doneClicks = 0
    setContent(
        onNotNowClick = { notNowClicks++ },
        onDoneClick = { doneClicks++ }
    )

    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_NOT_NOW_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_DONE_TEST_TAG).performClick()

    assertThat(notNowClicks).isEqualTo(1)
    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnDoneWhileSavingShouldDoNothing() {
    var doneClicks = 0
    setContent(isDoneInProgress = true, onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_DONE_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_DONE_TEST_TAG).performClick()

    assertThat(doneClicks).isEqualTo(0)
  }

  @Test
  fun theNextButtonShouldBeShownInsteadOfDoneWhenRequested() {
    var nextClicks = 0
    setContent(showDoneButton = false, showNextButton = true, onNextClick = { nextClicks++ })

    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_DONE_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(SCHEDULE_APPOINTMENT_NEXT_TEST_TAG).performClick()

    assertThat(nextClicks).isEqualTo(1)
  }

  private fun setContent(
      timeToAppointment: String = "4 weeks",
      appointmentDate: String = "11-Jan-2027",
      facilityName: String = "PHC Bhatinda",
      isIncrementEnabled: Boolean = true,
      isDecrementEnabled: Boolean = true,
      showDoneButton: Boolean = true,
      isDoneInProgress: Boolean = false,
      showNextButton: Boolean = false,
      isNextInProgress: Boolean = false,
      onDecrementClick: () -> Unit = {},
      onIncrementClick: () -> Unit = {},
      onChangeDateClick: () -> Unit = {},
      onChangeFacilityClick: () -> Unit = {},
      onNotNowClick: () -> Unit = {},
      onDoneClick: () -> Unit = {},
      onNextClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        ScheduleAppointmentSheetContent(
            timeToAppointment = timeToAppointment,
            appointmentDate = appointmentDate,
            facilityName = facilityName,
            isIncrementEnabled = isIncrementEnabled,
            isDecrementEnabled = isDecrementEnabled,
            showDoneButton = showDoneButton,
            isDoneInProgress = isDoneInProgress,
            showNextButton = showNextButton,
            isNextInProgress = isNextInProgress,
            onDecrementClick = onDecrementClick,
            onIncrementClick = onIncrementClick,
            onChangeDateClick = onChangeDateClick,
            onChangeFacilityClick = onChangeFacilityClick,
            onNotNowClick = onNotNowClick,
            onDoneClick = onDoneClick,
            onNextClick = onNextClick
        )
      }
    }
  }
}
