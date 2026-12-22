package org.simple.clinic.recentpatient

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.Gender
import org.simple.clinic.recentpatient.compose.RECENT_PATIENTS_BACK_BUTTON_TEST_TAG
import org.simple.clinic.recentpatient.compose.RecentPatientsScreenView
import org.simple.clinic.util.TestUserClock
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID

class RecentPatientsScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun recentPatientsShouldBeShown() {
    setContent(
        recentPatients = listOf(
            recentPatientItem(UUID.fromString("1c6f7e2a-4b3d-4f8e-9a0b-2d5c7e1f3a10"), "Anish Acharya"),
            recentPatientItem(UUID.fromString("8e2d4c6a-1f3b-4a5c-9d7e-0b2a4c6e8f21"), "Ramesh Murthy")
        )
    )

    composeRule.onNodeWithText("Anish Acharya", substring = true).assertIsDisplayed()
    composeRule.onNodeWithText("Ramesh Murthy", substring = true).assertIsDisplayed()
  }

  @Test
  fun clickingOnARecentPatientShouldNotifyTheCaller() {
    val patientUuid = UUID.fromString("1c6f7e2a-4b3d-4f8e-9a0b-2d5c7e1f3a10")
    var clickedPatientUuid: UUID? = null
    setContent(
        recentPatients = listOf(recentPatientItem(patientUuid, "Anish Acharya")),
        onRecentPatientClick = { clickedPatientUuid = it }
    )

    composeRule.onNodeWithText("Anish Acharya", substring = true).performClick()

    assertThat(clickedPatientUuid).isEqualTo(patientUuid)
  }

  @Test
  fun clickingOnBackShouldNotifyTheCaller() {
    var backClicks = 0
    setContent(recentPatients = emptyList(), onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(RECENT_PATIENTS_BACK_BUTTON_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun recentPatientItem(uuid: UUID, name: String): RecentPatientItem {
    return RecentPatientItem(
        RecentPatientUiModel(
            uuid = uuid,
            name = name,
            age = 43,
            gender = Gender.Female,
            updatedAt = Instant.parse("2026-12-01T10:00:00Z"),
            dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE,
            clock = TestUserClock(Instant.parse("2026-12-01T10:00:00Z")),
            isNewRegistration = false
        )
    )
  }

  private fun setContent(
      recentPatients: List<RecentPatientItem>,
      onBackClick: () -> Unit = {},
      onRecentPatientClick: (UUID) -> Unit = {},
  ) {
    val loadedStates = LoadStates(
        refresh = LoadState.NotLoading(endOfPaginationReached = true),
        prepend = LoadState.NotLoading(endOfPaginationReached = true),
        append = LoadState.NotLoading(endOfPaginationReached = true)
    )
    val pagingData = flowOf(PagingData.from(recentPatients, sourceLoadStates = loadedStates))
    composeRule.setContent {
      SimpleTheme {
        RecentPatientsScreenView(
            recentPatients = pagingData.collectAsLazyPagingItems(),
            onBackClick = onBackClick,
            onRecentPatientClick = onRecentPatientClick
        )
      }
    }
  }
}
