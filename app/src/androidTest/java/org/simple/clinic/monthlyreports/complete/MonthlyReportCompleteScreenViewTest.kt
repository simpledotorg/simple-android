package org.simple.clinic.monthlyreports.complete

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.monthlyreports.complete.compose.MONTHLY_REPORT_COMPLETE_DONE_BUTTON_TEST_TAG
import org.simple.clinic.monthlyreports.complete.compose.MONTHLY_REPORT_COMPLETE_SUBMITTED_TEXT_TEST_TAG
import org.simple.clinic.monthlyreports.complete.compose.MonthlyReportCompleteScreenView

class MonthlyReportCompleteScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theCompleteMessageAndSubmittedMonthShouldBeShown() {
    setContent(submittedMonth = "October 2022")

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.reports_complete)).assertIsDisplayed()
    composeRule
        .onNodeWithTag(MONTHLY_REPORT_COMPLETE_SUBMITTED_TEXT_TEST_TAG)
        .assertTextEquals(composeRule.activity.getString(R.string.reports_submitted_with_date, "October 2022"))
  }

  @Test
  fun theSubmittedMonthShouldBeEmptyUntilTheReportIsLoaded() {
    setContent(submittedMonth = null)

    composeRule
        .onNodeWithTag(MONTHLY_REPORT_COMPLETE_SUBMITTED_TEXT_TEST_TAG)
        .assertTextEquals("")
  }

  @Test
  fun clickingOnDoneShouldNotifyTheDoneClick() {
    var doneClicks = 0
    setContent(submittedMonth = "October 2022", onDoneClick = { doneClicks++ })

    composeRule
        .onNodeWithTag(MONTHLY_REPORT_COMPLETE_DONE_BUTTON_TEST_TAG)
        .assertTextEquals(composeRule.activity.getString(R.string.reports_done).uppercase())
        .performClick()

    assertThat(doneClicks).isEqualTo(1)
  }

  private fun setContent(
      submittedMonth: String?,
      onDoneClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        MonthlyReportCompleteScreenView(
            submittedMonth = submittedMonth,
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
