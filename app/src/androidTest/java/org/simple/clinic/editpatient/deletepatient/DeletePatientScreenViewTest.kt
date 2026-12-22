package org.simple.clinic.editpatient.deletepatient

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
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
import org.simple.clinic.editpatient.deletepatient.compose.DELETE_PATIENT_BACK_TEST_TAG
import org.simple.clinic.editpatient.deletepatient.compose.DeletePatientScreenView
import org.simple.clinic.editpatient.deletepatient.compose.deleteReasonTestTag

class DeletePatientScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theToolbarTitleAndReasonsShouldBeShown() {
    setContent()

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.deletepatient_select_a_reason)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.deletereason_duplicate_patient)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.deletereason_accidental_registration)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.deletereason_died)).assertIsDisplayed()
  }

  @Test
  fun theSelectedReasonShouldBeMarkedAsSelected() {
    setContent(selectedReason = PatientDeleteReason.Died)

    composeRule.onNodeWithTag(deleteReasonTestTag(PatientDeleteReason.Died)).assertIsSelected()
    composeRule.onNodeWithTag(deleteReasonTestTag(PatientDeleteReason.Duplicate)).assertIsNotSelected()
  }

  @Test
  fun clickingOnAReasonShouldNotifyTheClickedReason() {
    val clickedReasons = mutableListOf<PatientDeleteReason>()
    setContent(onReasonClick = { clickedReasons.add(it) })

    composeRule.onNodeWithTag(deleteReasonTestTag(PatientDeleteReason.AccidentalRegistration)).performClick()

    assertThat(clickedReasons).containsExactly(PatientDeleteReason.AccidentalRegistration)
  }

  @Test
  fun clickingOnBackShouldNotifyTheBackClick() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(DELETE_PATIENT_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun setContent(
      selectedReason: PatientDeleteReason? = null,
      onBackClick: () -> Unit = {},
      onReasonClick: (PatientDeleteReason) -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        DeletePatientScreenView(
            reasons = DeleteReasonItem.from(PatientDeleteReason.entries, selectedReason),
            onBackClick = onBackClick,
            onReasonClick = onReasonClick
        )
      }
    }
  }
}
