package org.simple.clinic.home.patients.links

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.home.patients.links.compose.DOWNLOAD_PATIENT_LINE_LIST_LINK_TEST_TAG
import org.simple.clinic.home.patients.links.compose.MONTHLY_DRUG_STOCK_REPORTS_LINK_TEST_TAG
import org.simple.clinic.home.patients.links.compose.MONTHLY_SCREENING_REPORTS_LINK_TEST_TAG
import org.simple.clinic.home.patients.links.compose.MONTHLY_SUPPLIES_REPORTS_LINK_TEST_TAG
import org.simple.clinic.home.patients.links.compose.PATIENTS_TAB_LINKS_TEST_TAG
import org.simple.clinic.home.patients.links.compose.PatientsTabLinksContent

class PatientsTabLinksContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun whenLinksAreHiddenThenNothingShouldBeShown() {
    setContent(showLinks = false)

    composeRule.onNodeWithTag(PATIENTS_TAB_LINKS_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun onlyTheEnabledLinksShouldBeShown() {
    setContent(
        showMonthlyScreeningReports = true,
        showPatientLineListDownload = true
    )

    composeRule.onNodeWithTag(MONTHLY_SCREENING_REPORTS_LINK_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(DOWNLOAD_PATIENT_LINE_LIST_LINK_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(MONTHLY_SUPPLIES_REPORTS_LINK_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(MONTHLY_DRUG_STOCK_REPORTS_LINK_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun clickingOnTheLinksShouldNotifyTheCaller() {
    val clickedLinks = mutableListOf<String>()
    setContent(
        showMonthlyScreeningReports = true,
        showMonthlySuppliesReports = true,
        showPatientLineListDownload = true,
        showDrugStockReports = true,
        onMonthlyScreeningReportsClick = { clickedLinks.add("screening") },
        onMonthlySuppliesReportsClick = { clickedLinks.add("supplies") },
        onDownloadPatientLineListClick = { clickedLinks.add("line list") },
        onDrugStockReportsClick = { clickedLinks.add("drug stock") }
    )

    composeRule.onNodeWithTag(MONTHLY_DRUG_STOCK_REPORTS_LINK_TEST_TAG).performClick()
    composeRule.onNodeWithTag(MONTHLY_SCREENING_REPORTS_LINK_TEST_TAG).performClick()
    composeRule.onNodeWithTag(MONTHLY_SUPPLIES_REPORTS_LINK_TEST_TAG).performClick()
    composeRule.onNodeWithTag(DOWNLOAD_PATIENT_LINE_LIST_LINK_TEST_TAG).performClick()

    assertThat(clickedLinks).containsExactly("drug stock", "screening", "supplies", "line list").inOrder()
  }

  private fun setContent(
      showLinks: Boolean = true,
      showMonthlyScreeningReports: Boolean = false,
      showMonthlySuppliesReports: Boolean = false,
      showPatientLineListDownload: Boolean = false,
      showDrugStockReports: Boolean = false,
      onMonthlyScreeningReportsClick: () -> Unit = {},
      onMonthlySuppliesReportsClick: () -> Unit = {},
      onDownloadPatientLineListClick: () -> Unit = {},
      onDrugStockReportsClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        PatientsTabLinksContent(
            showLinks = showLinks,
            showMonthlyScreeningReports = showMonthlyScreeningReports,
            showMonthlySuppliesReports = showMonthlySuppliesReports,
            showPatientLineListDownload = showPatientLineListDownload,
            showDrugStockReports = showDrugStockReports,
            onMonthlyScreeningReportsClick = onMonthlyScreeningReportsClick,
            onMonthlySuppliesReportsClick = onMonthlySuppliesReportsClick,
            onDownloadPatientLineListClick = onDownloadPatientLineListClick,
            onDrugStockReportsClick = onDrugStockReportsClick
        )
      }
    }
  }
}
