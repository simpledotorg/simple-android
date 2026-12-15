package org.simple.clinic.summary.bloodsugar

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.BloodSugarReading
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.Random
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.bloodsugar.compose.BloodSugarSummaryCardContent
import org.simple.clinic.summary.bloodsugar.ui.BloodSugarSummaryItem
import java.util.UUID

class BloodSugarSummaryCardContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theNoBloodSugarsTextShouldBeShownWhenThereAreNoBloodSugars() {
    setContent(summaryItems = emptyList(), canShowSeeAllButton = false)

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodsugarsummaryview_no_blood_sugars)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodpressuresummaryview_see_all_button).uppercase()).assertDoesNotExist()
  }

  @Test
  fun clickingOnTheButtonsShouldNotify() {
    var addClicks = 0
    var seeAllClicks = 0
    val item = BloodSugarSummaryItem(
        id = UUID.fromString("c8d7e6f5-a4b3-4c2d-9e1f-0a9b8c7d6e5f"),
        reading = BloodSugarReading(value = "120", type = Random),
        measurementUnit = BloodSugarUnitPreference.Mg,
        date = "12-Jun-2026",
        time = null,
        canEdit = false
    )
    setContent(
        summaryItems = listOf(item),
        canShowSeeAllButton = true,
        onAddBloodSugarClick = { addClicks++ },
        onSeeAllClick = { seeAllClicks++ }
    )

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodsugarsummaryview_add_blood_sugar_button).uppercase()).performClick()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodpressuresummaryview_see_all_button).uppercase()).performClick()

    assertThat(addClicks).isEqualTo(1)
    assertThat(seeAllClicks).isEqualTo(1)
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodsugarsummaryview_no_blood_sugars)).assertDoesNotExist()
  }

  private fun setContent(
      summaryItems: List<BloodSugarSummaryItem>,
      canShowSeeAllButton: Boolean,
      onAddBloodSugarClick: () -> Unit = {},
      onSeeAllClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        BloodSugarSummaryCardContent(
            summaryItems = summaryItems,
            canShowSeeAllButton = canShowSeeAllButton,
            onSeeAllClick = onSeeAllClick,
            onAddBloodSugarClick = onAddBloodSugarClick,
            onEditBloodSugarClick = { _, _ -> }
        )
      }
    }
  }
}
