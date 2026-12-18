package org.simple.clinic.summary.bloodpressures

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.bloodpressures.compose.BloodPressureSummaryCardContent
import org.simple.clinic.summary.bloodpressures.ui.BloodPressureSummaryItem
import java.util.UUID

class BloodPressureSummaryCardContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theNoBloodPressuresTextShouldBeShownWhenThereAreNoBloodPressures() {
    setContent(summaryItems = emptyList(), canShowSeeAllButton = false)

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_bp_none_added)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodpressuresummaryview_see_all_button).uppercase()).assertDoesNotExist()
  }

  @Test
  fun clickingOnTheButtonsShouldNotify() {
    var addClicks = 0
    var seeAllClicks = 0
    val item = BloodPressureSummaryItem(
        id = UUID.fromString("a3b1f9a8-3b3f-4c38-9b5e-61c1e6ad2e51"),
        systolic = 120,
        diastolic = 80,
        date = "12-Jun-2026",
        time = null,
        isHigh = false,
        canEdit = false
    )
    setContent(
        summaryItems = listOf(item),
        canShowSeeAllButton = true,
        onAddBPClick = { addClicks++ },
        onSeeAllClick = { seeAllClicks++ }
    )

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_bp_add_new).uppercase()).performClick()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodpressuresummaryview_see_all_button).uppercase()).performClick()

    assertThat(addClicks).isEqualTo(1)
    assertThat(seeAllClicks).isEqualTo(1)
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_bp_none_added)).assertDoesNotExist()
  }

  private fun setContent(
      summaryItems: List<BloodPressureSummaryItem>,
      canShowSeeAllButton: Boolean,
      onAddBPClick: () -> Unit = {},
      onSeeAllClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        BloodPressureSummaryCardContent(
            summaryItems = summaryItems,
            canShowSeeAllButton = canShowSeeAllButton,
            onSeeAllClick = onSeeAllClick,
            onAddBPClick = onAddBPClick,
            onEditBPClick = {}
        )
      }
    }
  }
}
