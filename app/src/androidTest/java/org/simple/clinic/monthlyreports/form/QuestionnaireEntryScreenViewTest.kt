package org.simple.clinic.monthlyreports.form

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.monthlyreports.form.compose.QUESTIONNAIRE_ENTRY_SUBMITTED_BANNER_TEST_TAG
import org.simple.clinic.monthlyreports.form.compose.QUESTIONNAIRE_ENTRY_SUBMIT_BUTTON_TEST_TAG
import org.simple.clinic.monthlyreports.form.compose.QuestionnaireEntryScreenView
import org.simple.clinic.questionnaire.component.HeaderComponentData
import org.simple.clinic.questionnaire.component.ViewGroupComponentData

class QuestionnaireEntryScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val formLayout = ViewGroupComponentData(
      id = "monthly_screening_reports",
      type = "group",
      children = listOf(
          HeaderComponentData(
              id = "header",
              type = "header",
              text = "Patients screened"
          )
      )
  )

  @Test
  fun theTitleFacilityAndFormShouldBeShown() {
    setContent(formLayout = formLayout)

    composeRule.onNodeWithText("Oct 2022 screening report").assertIsDisplayed()
    composeRule.onNodeWithText("DH Arigar Anna").assertIsDisplayed()
    composeRule.onNodeWithText("PATIENTS SCREENED").assertIsDisplayed()
  }

  @Test
  fun theFormShouldNotBeShownUntilTheLayoutIsLoaded() {
    setContent(formLayout = null)

    composeRule.onNodeWithText("PATIENTS SCREENED").assertDoesNotExist()
  }

  @Test
  fun theSubmittedBannerShouldBeShownWhenTheReportIsSubmitted() {
    setContent(submittedDateAndTime = "Nov 27, 06:24pm")

    composeRule
        .onNodeWithText(composeRule.activity.getString(R.string.reports_submitted_with_date_and_time, "Nov 27, 06:24pm"))
        .assertIsDisplayed()
  }

  @Test
  fun theSubmittedBannerShouldNotBeShownWhenTheReportIsNotSubmitted() {
    setContent(submittedDateAndTime = null)

    composeRule.onNodeWithTag(QUESTIONNAIRE_ENTRY_SUBMITTED_BANNER_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun clickingOnSubmitShouldNotifyTheSubmitClick() {
    var submitClicks = 0
    setContent(onSubmitClick = { submitClicks++ })

    composeRule
        .onNodeWithTag(QUESTIONNAIRE_ENTRY_SUBMIT_BUTTON_TEST_TAG)
        .assertTextEquals(composeRule.activity.getString(R.string.reports_submit_btn_text).uppercase())
        .performClick()

    assertThat(submitClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnBackShouldNotifyTheBackClick() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule
        .onNodeWithContentDescription(composeRule.activity.getString(R.string.patientsummary_contentdescription_up_button))
        .performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun setContent(
      submittedDateAndTime: String? = null,
      formLayout: ViewGroupComponentData? = this.formLayout,
      onBackClick: () -> Unit = {},
      onSubmitClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        QuestionnaireEntryScreenView(
            title = "Oct 2022 screening report",
            facilityName = "DH Arigar Anna",
            submittedDateAndTime = submittedDateAndTime,
            formLayout = formLayout,
            content = mutableMapOf(),
            onBackClick = onBackClick,
            onSubmitClick = onSubmitClick
        )
      }
    }
  }
}
