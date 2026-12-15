package org.simple.clinic.summary.nextappointment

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
import org.simple.clinic.summary.nextappointment.ui.NextAppointment
import java.time.format.DateTimeFormatter
import java.util.Locale

class NextAppointmentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val dateTimeFormatter = DateTimeFormatter.ofPattern("d-MMM-yyyy", Locale.ENGLISH)

  @Test
  fun noAppointmentShouldBeShown() {
    composeRule.setContent {
      SimpleTheme {
        NextAppointment(
            state = NextAppointmentState.NoAppointment,
            dateTimeFormatter = dateTimeFormatter,
            actionButtonText = composeRule.activity.getString(R.string.next_appointment_view_add),
            onAction = {}
        )
      }
    }

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.next_appointment_none), substring = true).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.next_appointment_view_add).uppercase()).assertIsDisplayed()
  }

  @Test
  fun theAppointmentFacilityShouldBeShown() {
    val facilityName = composeRule.activity.getString(R.string.next_appointment_appointment_at_facility, "UHC Khardi")
    composeRule.setContent {
      SimpleTheme {
        NextAppointment(
            state = NextAppointmentState.NoAppointment,
            dateTimeFormatter = dateTimeFormatter,
            facilityName = facilityName,
            actionButtonText = composeRule.activity.getString(R.string.next_appointment_view_change),
            onAction = {}
        )
      }
    }

    composeRule.onNodeWithText(facilityName).assertIsDisplayed()
  }

  @Test
  fun clickingOnTheActionButtonShouldNotify() {
    var actionClicks = 0
    composeRule.setContent {
      SimpleTheme {
        NextAppointment(
            state = NextAppointmentState.NoAppointment,
            dateTimeFormatter = dateTimeFormatter,
            actionButtonText = composeRule.activity.getString(R.string.next_appointment_view_add),
            onAction = { actionClicks++ }
        )
      }
    }

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.next_appointment_view_add).uppercase()).performClick()

    assertThat(actionClicks).isEqualTo(1)
  }
}
