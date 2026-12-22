package org.simple.clinic.summary.bloodpressures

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

  @Test
  fun clickingOnAnEditableBloodPressureShouldNotifyItsId() {
    val editedIds = mutableListOf<UUID>()
    val editableId = UUID.fromString("1f0e8a7b-5a4c-4c3d-8e2f-6b7a8c9d0e1f")
    val readOnlyId = UUID.fromString("2a1b9c8d-6e5f-4a3b-9c2d-7e8f9a0b1c2d")
    setContent(
        summaryItems = listOf(
            BloodPressureSummaryItem(
                id = editableId,
                systolic = 120,
                diastolic = 80,
                date = "12-Jun-2026",
                time = null,
                isHigh = false,
                canEdit = true
            ),
            BloodPressureSummaryItem(
                id = readOnlyId,
                systolic = 130,
                diastolic = 85,
                date = "10-Jun-2026",
                time = null,
                isHigh = false,
                canEdit = false
            )
        ),
        canShowSeeAllButton = false,
        onEditBPClick = { editedIds.add(it) }
    )

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_edit).uppercase()).performClick()
    composeRule.onNodeWithText("130 / 85").performClick()

    assertThat(editedIds).containsExactly(editableId)
  }

  @Test
  fun aBloodPressureThatCannotBeEditedShouldNotShowTheEditButton() {
    setContent(
        summaryItems = listOf(
            BloodPressureSummaryItem(
                id = UUID.fromString("3b2c0d9e-7f6a-4b5c-8d3e-8f9a0b1c2d3e"),
                systolic = 120,
                diastolic = 80,
                date = "12-Jun-2026",
                time = null,
                isHigh = false,
                canEdit = false
            )
        ),
        canShowSeeAllButton = false
    )

    composeRule.onNodeWithText("120 / 80").assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_edit).uppercase()).assertDoesNotExist()
  }

  @Test
  fun aHighBloodPressureShouldShowTheHighLabel() {
    setContent(
        summaryItems = listOf(
            BloodPressureSummaryItem(
                id = UUID.fromString("4c3d1e0f-8a7b-4c6d-9e4f-9a0b1c2d3e4f"),
                systolic = 160,
                diastolic = 100,
                date = "12-Jun-2026",
                time = null,
                isHigh = true,
                canEdit = false
            ),
            BloodPressureSummaryItem(
                id = UUID.fromString("5d4e2f1a-9b8c-4d7e-8f5a-0b1c2d3e4f5a"),
                systolic = 120,
                diastolic = 80,
                date = "10-Jun-2026",
                time = null,
                isHigh = false,
                canEdit = false
            )
        ),
        canShowSeeAllButton = false
    )

    composeRule
        .onAllNodesWithText(composeRule.activity.getString(R.string.bloodpressure_level_high))
        .assertCountEquals(1)
  }

  @Test
  fun theTimeShouldBeShownWithTheDateWhenItIsPresent() {
    setContent(
        summaryItems = listOf(
            BloodPressureSummaryItem(
                id = UUID.fromString("6e5f3a2b-0c9d-4e8f-9a6b-1c2d3e4f5a6b"),
                systolic = 120,
                diastolic = 80,
                date = "12-Jun-2026",
                time = "08:10 am",
                isHigh = false,
                canEdit = false
            ),
            BloodPressureSummaryItem(
                id = UUID.fromString("7f6a4b3c-1d0e-4f9a-8b7c-2d3e4f5a6b7c"),
                systolic = 125,
                diastolic = 82,
                date = "10-Jun-2026",
                time = null,
                isHigh = false,
                canEdit = false
            )
        ),
        canShowSeeAllButton = false
    )

    composeRule
        .onNodeWithText(composeRule.activity.getString(R.string.patientsummary_newbp_date_time, "12-Jun-2026", "08:10 am"))
        .assertIsDisplayed()
    composeRule.onNodeWithText("10-Jun-2026").assertIsDisplayed()
  }

  private fun setContent(
      summaryItems: List<BloodPressureSummaryItem>,
      canShowSeeAllButton: Boolean,
      onAddBPClick: () -> Unit = {},
      onSeeAllClick: () -> Unit = {},
      onEditBPClick: (UUID) -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        BloodPressureSummaryCardContent(
            summaryItems = summaryItems,
            canShowSeeAllButton = canShowSeeAllButton,
            onSeeAllClick = onSeeAllClick,
            onAddBPClick = onAddBPClick,
            onEditBPClick = onEditBPClick
        )
      }
    }
  }
}
