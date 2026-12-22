package org.simple.clinic.recentpatient

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.Gender
import org.simple.clinic.recentpatient.compose.RecentPatientCard
import org.simple.clinic.util.TestUserClock
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID

class RecentPatientCardTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val statusTexts = listOf(
      R.string.recent_patients_itemview_suspected_for_hypertension_and_diabetes,
      R.string.recent_patients_itemview_suspected_for_hypertension,
      R.string.recent_patients_itemview_suspected_for_diabetes,
      R.string.recent_patients_itemview_new_registration
  )

  @Test
  fun aNewRegistrationShouldShowTheNewRegistrationStatus() {
    setContent(recentPatient(isNewRegistration = true))

    assertOnlyStatusShown(R.string.recent_patients_itemview_new_registration)
  }

  @Test
  fun aPatientSuspectedForHypertensionShouldShowTheHypertensionStatus() {
    setContent(recentPatient(isNewRegistration = true, isSuspectedForHypertension = true))

    assertOnlyStatusShown(R.string.recent_patients_itemview_suspected_for_hypertension)
  }

  @Test
  fun aPatientSuspectedForDiabetesShouldShowTheDiabetesStatus() {
    setContent(recentPatient(isSuspectedForDiabetes = true))

    assertOnlyStatusShown(R.string.recent_patients_itemview_suspected_for_diabetes)
  }

  @Test
  fun aPatientSuspectedForBothShouldShowTheCombinedStatus() {
    setContent(recentPatient(isSuspectedForHypertension = true, isSuspectedForDiabetes = true))

    assertOnlyStatusShown(R.string.recent_patients_itemview_suspected_for_hypertension_and_diabetes)
  }

  @Test
  fun aPatientWithoutAStatusShouldNotShowOne() {
    setContent(recentPatient())

    composeRule.onNodeWithText("Anish Acharya, 43", useUnmergedTree = true).assertIsDisplayed()
    statusTexts.forEach { status ->
      composeRule.onNodeWithText(composeRule.activity.getString(status), useUnmergedTree = true).assertDoesNotExist()
    }
  }

  @Test
  fun aPatientEligibleForReassignmentShouldShowTheReassignmentLabel() {
    setContent(recentPatient(isEligibleForReassignment = true))

    composeRule
        .onNodeWithText(composeRule.activity.getString(R.string.patient_facility_reassignment), useUnmergedTree = true)
        .assertIsDisplayed()
  }

  @Test
  fun aPatientNotEligibleForReassignmentShouldNotShowTheReassignmentLabel() {
    setContent(recentPatient(isEligibleForReassignment = false))

    composeRule
        .onNodeWithText(composeRule.activity.getString(R.string.patient_facility_reassignment), useUnmergedTree = true)
        .assertDoesNotExist()
  }

  @Test
  fun theLastSeenDateShouldBeShown() {
    setContent(recentPatient())

    composeRule
        .onNodeWithText(composeRule.activity.getString(R.string.recent_patients_itemview_last_seen).uppercase(), useUnmergedTree = true)
        .assertIsDisplayed()
    composeRule.onNodeWithText("1-Dec-2026", useUnmergedTree = true).assertIsDisplayed()
  }

  private fun assertOnlyStatusShown(@StringRes expectedStatus: Int) {
    statusTexts.forEach { status ->
      val node = composeRule.onNodeWithText(composeRule.activity.getString(status), useUnmergedTree = true)
      if (status == expectedStatus) node.assertIsDisplayed() else node.assertDoesNotExist()
    }
  }

  private fun recentPatient(
      isNewRegistration: Boolean = false,
      isEligibleForReassignment: Boolean = false,
      isSuspectedForHypertension: Boolean = false,
      isSuspectedForDiabetes: Boolean = false,
  ): RecentPatientUiModel {
    return RecentPatientUiModel(
        uuid = UUID.fromString("b2a0a0e4-3e8c-4f7e-9c79-3a1f0f6b2c11"),
        name = "Anish Acharya",
        age = 43,
        gender = Gender.Male,
        updatedAt = Instant.parse("2026-12-01T10:00:00Z"),
        dateFormatter = DateTimeFormatter.ofPattern("d-MMM-yyyy"),
        clock = TestUserClock(Instant.parse("2026-12-01T10:00:00Z")),
        isNewRegistration = isNewRegistration,
        isEligibleForReassignment = isEligibleForReassignment,
        isSuspectedForHypertension = isSuspectedForHypertension,
        isSuspectedForDiabetes = isSuspectedForDiabetes
    )
  }

  private fun setContent(model: RecentPatientUiModel) {
    composeRule.setContent {
      SimpleTheme {
        RecentPatientCard(model = model, onClick = {})
      }
    }
  }
}
