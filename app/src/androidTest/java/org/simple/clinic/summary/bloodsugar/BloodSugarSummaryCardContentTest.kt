package org.simple.clinic.summary.bloodsugar

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.BloodSugarMeasurementType
import org.simple.clinic.bloodsugar.BloodSugarReading
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.Fasting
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

  @Test
  fun clickingOnAnEditableBloodSugarShouldNotifyItsIdAndType() {
    val edits = mutableListOf<Pair<UUID, BloodSugarMeasurementType>>()
    val editableId = UUID.fromString("0b1c2d3e-4f5a-4b6c-8d7e-9f0a1b2c3d4e")
    setContent(
        summaryItems = listOf(
            BloodSugarSummaryItem(
                id = editableId,
                reading = BloodSugarReading(value = "110", type = Fasting),
                measurementUnit = BloodSugarUnitPreference.Mg,
                date = "12-Jun-2026",
                time = null,
                canEdit = true
            ),
            BloodSugarSummaryItem(
                id = UUID.fromString("1c2d3e4f-5a6b-4c7d-9e8f-0a1b2c3d4e5f"),
                reading = BloodSugarReading(value = "135", type = Random),
                measurementUnit = BloodSugarUnitPreference.Mg,
                date = "10-Jun-2026",
                time = null,
                canEdit = false
            )
        ),
        canShowSeeAllButton = false,
        onEditBloodSugarClick = { id, type -> edits.add(id to type) }
    )

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_edit).uppercase()).performClick()
    composeRule.onNodeWithText("135", substring = true).performClick()

    assertThat(edits).containsExactly(editableId to Fasting)
  }

  @Test
  fun highAndLowBloodSugarsShouldShowTheirLevelLabels() {
    setContent(
        summaryItems = listOf(
            BloodSugarSummaryItem(
                id = UUID.fromString("2d3e4f5a-6b7c-4d8e-8f9a-1b2c3d4e5f6a"),
                reading = BloodSugarReading(value = "250", type = Fasting),
                measurementUnit = BloodSugarUnitPreference.Mg,
                date = "12-Jun-2026",
                time = null,
                canEdit = false
            ),
            BloodSugarSummaryItem(
                id = UUID.fromString("3e4f5a6b-7c8d-4e9f-9a0b-2c3d4e5f6a7b"),
                reading = BloodSugarReading(value = "60", type = Random),
                measurementUnit = BloodSugarUnitPreference.Mg,
                date = "11-Jun-2026",
                time = null,
                canEdit = false
            ),
            BloodSugarSummaryItem(
                id = UUID.fromString("4f5a6b7c-8d9e-4f0a-8b1c-3d4e5f6a7b8c"),
                reading = BloodSugarReading(value = "100", type = Random),
                measurementUnit = BloodSugarUnitPreference.Mg,
                date = "10-Jun-2026",
                time = null,
                canEdit = false
            )
        ),
        canShowSeeAllButton = false
    )

    composeRule.onAllNodesWithText(composeRule.activity.getString(R.string.bloodsugar_level_high)).assertCountEquals(1)
    composeRule.onAllNodesWithText(composeRule.activity.getString(R.string.bloodsugar_level_low)).assertCountEquals(1)
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_edit).uppercase()).assertDoesNotExist()
  }

  @Test
  fun theTimeShouldBeShownWithTheDateWhenItIsPresent() {
    setContent(
        summaryItems = listOf(
            BloodSugarSummaryItem(
                id = UUID.fromString("5a6b7c8d-9e0f-4a1b-9c2d-4e5f6a7b8c9d"),
                reading = BloodSugarReading(value = "110", type = Random),
                measurementUnit = BloodSugarUnitPreference.Mg,
                date = "12-Jun-2026",
                time = "08:10 am",
                canEdit = false
            )
        ),
        canShowSeeAllButton = false
    )

    composeRule
        .onNodeWithText(composeRule.activity.getString(R.string.bloodpressurehistory_blood_sugar_date_time, "12-Jun-2026", "08:10 am"))
        .assertIsDisplayed()
  }

  private fun setContent(
      summaryItems: List<BloodSugarSummaryItem>,
      canShowSeeAllButton: Boolean,
      onAddBloodSugarClick: () -> Unit = {},
      onSeeAllClick: () -> Unit = {},
      onEditBloodSugarClick: (UUID, BloodSugarMeasurementType) -> Unit = { _, _ -> }
  ) {
    composeRule.setContent {
      SimpleTheme {
        BloodSugarSummaryCardContent(
            summaryItems = summaryItems,
            canShowSeeAllButton = canShowSeeAllButton,
            onSeeAllClick = onSeeAllClick,
            onAddBloodSugarClick = onAddBloodSugarClick,
            onEditBloodSugarClick = onEditBloodSugarClick
        )
      }
    }
  }
}
