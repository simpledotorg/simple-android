package org.simple.clinic.monthlyreports.form

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.monthlyreports.form.compose.QUESTIONNAIRE_ENTRY_SUBMITTED_BANNER_TEST_TAG
import org.simple.clinic.monthlyreports.form.compose.QUESTIONNAIRE_ENTRY_SUBMIT_BUTTON_TEST_TAG
import org.simple.clinic.monthlyreports.form.compose.QuestionnaireEntryScreenView
import org.simple.clinic.questionnaire.component.HeaderComponentData
import org.simple.clinic.questionnaire.component.InputFieldComponentData
import org.simple.clinic.questionnaire.component.InputViewGroupComponentData
import org.simple.clinic.questionnaire.component.RadioButtonComponentData
import org.simple.clinic.questionnaire.component.RadioViewGroupComponentData
import org.simple.clinic.questionnaire.component.ViewGroupComponentData
import org.simple.clinic.questionnaire.component.properties.InputFieldValidations
import org.simple.clinic.questionnaire.component.properties.IntegerType
import org.simple.clinic.questionnaire.component.properties.StringType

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

  private val inputFormLayout = ViewGroupComponentData(
      id = "monthly_screening_reports",
      type = "group",
      children = listOf(
          InputViewGroupComponentData(
              id = "blood_pressure_checks",
              type = "display",
              children = listOf(
                  InputFieldComponentData(
                      id = "blood_pressure_checks_male",
                      linkId = "monthly_screening_reports.blood_pressure_checks_male",
                      text = "Male",
                      type = IntegerType,
                      viewType = null,
                      viewFormat = null,
                      validations = InputFieldValidations(min = 0, max = 1000000)
                  ),
                  InputFieldComponentData(
                      id = "blood_pressure_checks_female",
                      linkId = "monthly_screening_reports.blood_pressure_checks_female",
                      text = "Female",
                      type = IntegerType,
                      viewType = null,
                      viewFormat = null,
                      validations = InputFieldValidations(min = 0, max = 1000000)
                  )
              )
          ),
          InputViewGroupComponentData(
              id = "comments_group",
              type = "display",
              children = listOf(
                  InputFieldComponentData(
                      id = "comments",
                      linkId = "monthly_screening_reports.comments",
                      text = "Comments",
                      type = StringType,
                      viewType = null,
                      viewFormat = null,
                      validations = InputFieldValidations(min = 0, max = 1000)
                  )
              )
          ),
          RadioViewGroupComponentData(
              id = "camp_held",
              type = "radio",
              linkId = "monthly_screening_reports.camp_held",
              children = listOf(
                  RadioButtonComponentData(id = "camp_held_yes", type = "radio_button", text = "Yes"),
                  RadioButtonComponentData(id = "camp_held_no", type = "radio_button", text = "No")
              )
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

  @Test
  fun theAnswersEnteredInTheFormShouldBeInTheContentSentOnSubmit() {
    val content = mutableMapOf<String, Any?>(
        "monthly_screening_reports.comments" to "Camp held"
    )
    var submittedContent: Map<String, Any?>? = null
    setContent(
        formLayout = inputFormLayout,
        content = content,
        onSubmitClick = { submittedContent = content.toMap() }
    )

    composeRule.onNode(hasSetTextAction() and hasText("Male")).performTextInput("12")
    composeRule.onNode(hasSetTextAction() and hasText("Female")).performTextInput("1a")
    composeRule.onNode(hasSetTextAction() and hasText("Comments")).assertTextContains("Camp held").performTextInput(" on Sunday")
    composeRule.onNode(hasText("Yes") and isSelectable()).performClick().assertIsSelected()
    composeRule.onNodeWithTag(QUESTIONNAIRE_ENTRY_SUBMIT_BUTTON_TEST_TAG).performClick()

    assertThat(submittedContent).isEqualTo(
        mapOf(
            "monthly_screening_reports.blood_pressure_checks_male" to 12,
            "monthly_screening_reports.comments" to "Camp held on Sunday",
            "monthly_screening_reports.camp_held" to "Yes"
        )
    )
  }

  @Test
  fun clearingANumberShouldRemoveItsValueFromTheContent() {
    val content = mutableMapOf<String, Any?>(
        "monthly_screening_reports.blood_pressure_checks_male" to 12
    )
    setContent(formLayout = inputFormLayout, content = content)

    composeRule.onNode(hasSetTextAction() and hasText("Male")).assertTextContains("12").performTextClearance()

    assertThat(content).containsEntry("monthly_screening_reports.blood_pressure_checks_male", null)
  }

  private fun setContent(
      submittedDateAndTime: String? = null,
      formLayout: ViewGroupComponentData? = this.formLayout,
      content: MutableMap<String, Any?> = mutableMapOf(),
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
            content = content,
            onBackClick = onBackClick,
            onSubmitClick = onSubmitClick
        )
      }
    }
  }
}
