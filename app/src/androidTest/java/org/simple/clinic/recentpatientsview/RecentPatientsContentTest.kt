package org.simple.clinic.recentpatientsview

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.Gender
import org.simple.clinic.recentpatient.RecentPatientUiModel
import org.simple.clinic.recentpatientsview.compose.NO_RECENT_PATIENTS_TEST_TAG
import org.simple.clinic.recentpatientsview.compose.RecentPatientsContent
import org.simple.clinic.recentpatientsview.compose.SEE_ALL_RECENT_PATIENTS_TEST_TAG
import org.simple.clinic.util.TestUserClock
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID

class RecentPatientsContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val patientUuid = UUID.fromString("6d2f3b1a-5c4e-4a8b-9e1f-0a7b3c5d2e11")

  @Test
  fun clickingOnARecentPatientShouldNotifyTheCaller() {
    var clickedPatientUuid: UUID? = null
    setContent(
        recentPatients = listOf(recentPatientItem(patientUuid, "Anish Acharya")),
        onRecentPatientClick = { clickedPatientUuid = it }
    )

    composeRule.onNodeWithText("Anish Acharya", substring = true).performClick()

    assertThat(clickedPatientUuid).isEqualTo(patientUuid)
  }

  @Test
  fun clickingOnSeeAllShouldNotifyTheCaller() {
    var seeAllClicks = 0
    setContent(
        recentPatients = listOf(recentPatientItem(patientUuid, "Anish Acharya"), SeeAllItem),
        onSeeAllClick = { seeAllClicks++ }
    )

    composeRule.onNodeWithTag(SEE_ALL_RECENT_PATIENTS_TEST_TAG).performClick()

    assertThat(seeAllClicks).isEqualTo(1)
  }

  @Test
  fun whenThereAreNoRecentPatientsThenShowTheEmptyMessage() {
    setContent(recentPatients = emptyList(), showRecentPatients = false)

    composeRule.onNodeWithTag(NO_RECENT_PATIENTS_TEST_TAG).assertIsDisplayed()
  }

  private fun recentPatientItem(uuid: UUID, name: String): RecentPatientItem {
    return RecentPatientItem(
        RecentPatientUiModel(
            uuid = uuid,
            name = name,
            age = 43,
            gender = Gender.Male,
            updatedAt = Instant.parse("2026-12-01T10:00:00Z"),
            dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE,
            clock = TestUserClock(Instant.parse("2026-12-01T10:00:00Z")),
            isNewRegistration = false
        )
    )
  }

  private fun setContent(
      recentPatients: List<RecentPatientItemType>,
      showRecentPatients: Boolean = true,
      onRecentPatientClick: (UUID) -> Unit = {},
      onSeeAllClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        RecentPatientsContent(
            recentPatients = recentPatients,
            showRecentPatients = showRecentPatients,
            onRecentPatientClick = onRecentPatientClick,
            onSeeAllClick = onSeeAllClick
        )
      }
    }
  }
}
