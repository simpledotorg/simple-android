package org.simple.clinic.monthlyreports.list

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.TestData
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.monthlyreports.list.compose.MonthlyReportsScreenView
import org.simple.clinic.monthlyreports.list.compose.monthlyReportItemTestTag
import org.simple.clinic.questionnaireresponse.QuestionnaireResponse
import java.time.format.DateTimeFormatter
import java.util.UUID

class MonthlyReportsScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val dateTimeFormatter = DateTimeFormatter.ofPattern("MMM yyyy")

  private val submittedReport = TestData.questionnaireResponse(
      uuid = UUID.fromString("2f4b7a1e-2c1f-4a59-8a9e-5a0a6d0c1b11"),
      content = mapOf("month_date" to "2022-09-01", "submitted" to true)
  )

  private val pendingReport = TestData.questionnaireResponse(
      uuid = UUID.fromString("6c7e2b3f-4d5a-4e8b-9f0c-1a2b3c4d5e66"),
      content = mapOf("month_date" to "2022-10-01", "submitted" to false)
  )

  @Test
  fun theTitleAndFacilityShouldBeShown() {
    setContent()

    composeRule.onNodeWithText("Monthly screening reports").assertIsDisplayed()
    composeRule.onNodeWithText("DH Arigar Anna").assertIsDisplayed()
  }

  @Test
  fun reportsShouldShowTheirMonthAndSubmitStatus() {
    setContent()

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.reports_report, "Oct 2022")).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.reports_report, "Sep 2022")).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.reports_submit_report)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.reports_submitted)).assertIsDisplayed()
  }

  @Test
  fun clickingOnAReportShouldNotifyTheClickedReport() {
    val clickedReports = mutableListOf<QuestionnaireResponse>()
    setContent(onReportClick = { clickedReports.add(it) })

    composeRule.onNodeWithTag(monthlyReportItemTestTag(pendingReport.uuid)).performClick()

    assertThat(clickedReports).containsExactly(pendingReport)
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
      onBackClick: () -> Unit = {},
      onReportClick: (QuestionnaireResponse) -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        MonthlyReportsScreenView(
            title = "Monthly screening reports",
            facilityName = "DH Arigar Anna",
            reports = MonthlyReportItem.from(listOf(submittedReport, pendingReport), dateTimeFormatter),
            onBackClick = onBackClick,
            onReportClick = onReportClick
        )
      }
    }
  }
}
