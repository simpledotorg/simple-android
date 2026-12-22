package org.simple.clinic.home.report

import androidx.activity.ComponentActivity
import androidx.compose.material.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.home.report.compose.NO_REPORT_TEST_TAG
import org.simple.clinic.home.report.compose.ReportsScreenView

class ReportsScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun whenThereAreNoReportsThenShowTheNoReportMessage() {
    setContent(showWebView = false, showNoReport = true)

    composeRule.onNodeWithTag(NO_REPORT_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.reports_come_back_later)).assertIsDisplayed()
  }

  @Test
  fun whenTheReportIsShownThenTheNoReportMessageShouldBeHidden() {
    setContent(showWebView = true, showNoReport = false)

    composeRule.onNodeWithTag(NO_REPORT_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithText("Report visible").assertIsDisplayed()
  }

  private fun setContent(
      showWebView: Boolean,
      showNoReport: Boolean,
  ) {
    composeRule.setContent {
      SimpleTheme {
        ReportsScreenView(
            showWebView = showWebView,
            showNoReport = showNoReport,
            webView = { visible ->
              if (visible) {
                Text("Report visible")
              }
            }
        )
      }
    }
  }
}
