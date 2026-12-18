package org.simple.clinic.bp.history

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.TestData
import org.simple.clinic.bp.BloodPressureMeasurement
import org.simple.clinic.bp.history.adapter.BloodPressureHistoryListItem
import org.simple.clinic.bp.history.adapter.BloodPressureHistoryListItem.BloodPressureHistoryItem
import org.simple.clinic.bp.history.adapter.BloodPressureHistoryListItem.NewBpButton
import org.simple.clinic.bp.history.compose.BP_HISTORY_BACK_TEST_TAG
import org.simple.clinic.bp.history.compose.BP_HISTORY_NEW_BP_TEST_TAG
import org.simple.clinic.bp.history.compose.BloodPressureHistoryScreenView
import org.simple.clinic.bp.history.compose.bpHistoryItemTestTag
import org.simple.clinic.common.ui.theme.SimpleTheme
import java.util.UUID

class BloodPressureHistoryScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val editableMeasurement = TestData.bloodPressureMeasurement(
      uuid = UUID.fromString("2d1f6c1a-1b8f-4e4e-9d0e-2e7b8a4c6f10"),
      systolic = 160,
      diastolic = 100
  )

  private val nonEditableMeasurement = TestData.bloodPressureMeasurement(
      uuid = UUID.fromString("6a5b4c3d-2e1f-4a0b-9c8d-7e6f5a4b3c21"),
      systolic = 120,
      diastolic = 80
  )

  private val items = listOf(
      NewBpButton,
      BloodPressureHistoryItem(
          measurement = editableMeasurement,
          isBpEditable = true,
          isBpHigh = true,
          bpDate = "14-Dec-2026",
          bpTime = "10:00 AM"
      ),
      BloodPressureHistoryItem(
          measurement = nonEditableMeasurement,
          isBpEditable = false,
          isBpHigh = false,
          bpDate = "10-Aug-2026",
          bpTime = null
      )
  )

  @Test
  fun theTitleAndBloodPressuresShouldBeShown() {
    setContent(title = "Anish Acharya, M, 43")

    composeRule.onNodeWithText("Anish Acharya, M, 43").assertIsDisplayed()
    composeRule.onNodeWithText("160 / 100").assertIsDisplayed()
    composeRule.onNodeWithText("120 / 80").assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodpressure_level_high)).assertIsDisplayed()
    composeRule.onNodeWithText("10-Aug-2026").assertIsDisplayed()
  }

  @Test
  fun clickingAnEditableBloodPressureShouldOpenIt() {
    val clickedMeasurements = mutableListOf<BloodPressureMeasurement>()
    setContent(onBloodPressureClick = { clickedMeasurements.add(it) })

    composeRule.onNodeWithTag(bpHistoryItemTestTag(editableMeasurement.uuid)).performClick()

    assertThat(clickedMeasurements).containsExactly(editableMeasurement)
  }

  @Test
  fun aNonEditableBloodPressureShouldNotBeClickable() {
    setContent()

    composeRule.onNodeWithTag(bpHistoryItemTestTag(editableMeasurement.uuid)).assertHasClickAction()
    composeRule.onNodeWithTag(bpHistoryItemTestTag(nonEditableMeasurement.uuid)).assertHasNoClickAction()
  }

  @Test
  fun clickingTheNewBpButtonShouldReportTheClick() {
    var newBpClicks = 0
    setContent(onNewBpClick = { newBpClicks++ })

    composeRule.onNodeWithTag(BP_HISTORY_NEW_BP_TEST_TAG).performClick()

    assertThat(newBpClicks).isEqualTo(1)
  }

  @Test
  fun clickingBackShouldReportTheClick() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(BP_HISTORY_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun setContent(
      title: String = "Anish Acharya, M, 43",
      items: List<BloodPressureHistoryListItem> = this.items,
      onBackClick: () -> Unit = {},
      onNewBpClick: () -> Unit = {},
      onBloodPressureClick: (BloodPressureMeasurement) -> Unit = {},
  ) {
    val bloodPressures = flowOf(PagingData.from(items))
    composeRule.setContent {
      SimpleTheme {
        BloodPressureHistoryScreenView(
            title = title,
            bloodPressures = bloodPressures.collectAsLazyPagingItems(),
            onBackClick = onBackClick,
            onNewBpClick = onNewBpClick,
            onBloodPressureClick = onBloodPressureClick
        )
      }
    }
  }
}
