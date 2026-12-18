package org.simple.clinic.summary.medicalhistory

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.medicalhistory.Answer
import org.simple.clinic.summary.medicalhistory.ui.MedicalHistorySummary

class MedicalHistorySummaryTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theDiagnosisAndHistoryShouldBeShown() {
    setContent(diabetesManagementEnabled = true, showSmokerQuestion = false)

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.medicalhistorysummaryview_hypertension_diagnosis), substring = true).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.medicalhistorysummaryview_diabetes_diagnosis), substring = true).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.medicalhistorysummaryview_history)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.medicalhistorysummaryview_tobacco_use)).assertDoesNotExist()
  }

  @Test
  fun theDiabetesDiagnosisShouldNotBeShownWhenDiabetesManagementIsDisabled() {
    setContent(diabetesManagementEnabled = false, showSmokerQuestion = true)

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.medicalhistorysummaryview_diabetes_diagnosis), substring = true).assertDoesNotExist()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.medicalhistorysummaryview_tobacco_use)).assertIsDisplayed()
  }

  private fun setContent(
      diabetesManagementEnabled: Boolean,
      showSmokerQuestion: Boolean
  ) {
    composeRule.setContent {
      SimpleTheme {
        MedicalHistorySummary(
            hypertensionAnswer = Answer.Yes,
            diabetesAnswer = Answer.No,
            heartAttackAnswer = Answer.No,
            strokeAnswer = Answer.No,
            kidneyAnswer = Answer.No,
            isSmokingAnswer = Answer.No,
            isUsingSmokelessTobaccoAnswer = Answer.No,
            diabetesManagementEnabled = diabetesManagementEnabled,
            showSmokerQuestion = showSmokerQuestion,
            showSmokelessTobaccoQuestion = true,
            showHypertensionSuspectedOption = false,
            showDiabetesSuspectedOption = false
        ) { _, _ -> }
      }
    }
  }
}
