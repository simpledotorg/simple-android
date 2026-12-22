package org.simple.clinic.bloodsugar.history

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
import org.simple.clinic.bloodsugar.BloodSugarMeasurement
import org.simple.clinic.bloodsugar.BloodSugarReading
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.Fasting
import org.simple.clinic.bloodsugar.Random
import org.simple.clinic.bloodsugar.history.adapter.BloodSugarHistoryListItem
import org.simple.clinic.bloodsugar.history.adapter.BloodSugarHistoryListItem.BloodSugarHistoryItem
import org.simple.clinic.bloodsugar.history.adapter.BloodSugarHistoryListItem.NewBloodSugarButton
import org.simple.clinic.bloodsugar.history.compose.BLOOD_SUGAR_HISTORY_BACK_TEST_TAG
import org.simple.clinic.bloodsugar.history.compose.NEW_BLOOD_SUGAR_BUTTON_TEST_TAG
import org.simple.clinic.bloodsugar.history.compose.BloodSugarHistoryScreenView
import org.simple.clinic.bloodsugar.history.compose.bloodSugarHistoryItemTestTag
import org.simple.clinic.common.ui.theme.SimpleTheme
import java.util.UUID

class BloodSugarHistoryScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theTitleAndTheBloodSugarsShouldBeShown() {
    setContent(
        title = "Anish Acharya, M, 43",
        items = listOf(
            NewBloodSugarButton,
            historyItem(reading = BloodSugarReading(value = "150", type = Random), isEditable = false)
        )
    )

    composeRule.onNodeWithText("Anish Acharya, M, 43").assertIsDisplayed()
    composeRule.onNodeWithText("150", substring = true).assertIsDisplayed()
    composeRule.onNodeWithText("10-Aug-2019").assertIsDisplayed()
  }

  @Test
  fun aHighReadingShouldShowTheHighLevel() {
    val highText = composeRule.activity.getString(R.string.bloodsugar_level_high)
    setContent(
        items = listOf(historyItem(reading = BloodSugarReading(value = "350", type = Fasting), isEditable = false))
    )

    composeRule.onNodeWithText(highText).assertIsDisplayed()
  }

  @Test
  fun clickingOnAddNewBloodSugarShouldNotifyTheScreen() {
    var newBloodSugarClicks = 0
    setContent(
        items = listOf(NewBloodSugarButton),
        onNewBloodSugarClick = { newBloodSugarClicks++ }
    )

    composeRule.onNodeWithTag(NEW_BLOOD_SUGAR_BUTTON_TEST_TAG).performClick()

    assertThat(newBloodSugarClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnAnEditableBloodSugarShouldOpenIt() {
    val editText = composeRule.activity.getString(R.string.patientsummary_edit).uppercase()
    val item = historyItem(reading = BloodSugarReading(value = "150", type = Random), isEditable = true)
    var clickedMeasurement: BloodSugarMeasurement? = null
    setContent(
        items = listOf(item),
        onBloodSugarClick = { clickedMeasurement = it }
    )

    composeRule.onNodeWithText(editText).assertIsDisplayed()
    composeRule.onNodeWithText("150", substring = true).performClick()

    assertThat(clickedMeasurement).isEqualTo(item.measurement)
  }

  @Test
  fun clickingOnABloodSugarThatCannotBeEditedShouldDoNothing() {
    val editText = composeRule.activity.getString(R.string.patientsummary_edit).uppercase()
    var clickedMeasurement: BloodSugarMeasurement? = null
    setContent(
        items = listOf(historyItem(reading = BloodSugarReading(value = "150", type = Random), isEditable = false)),
        onBloodSugarClick = { clickedMeasurement = it }
    )

    composeRule.onNodeWithText(editText).assertDoesNotExist()
    composeRule.onNodeWithText("150", substring = true).performClick()

    assertThat(clickedMeasurement).isNull()
  }

  @Test
  fun onlyEditableBloodSugarsShouldBeClickable() {
    val editableUuid = UUID.fromString("b4e2d3f5-6c7a-4b81-9ca2-c3d4e5f6a702")
    val nonEditableUuid = UUID.fromString("c5f3e4a6-7d8b-4c92-8db3-d4e5f6a7b803")
    val clickedMeasurements = mutableListOf<BloodSugarMeasurement>()
    val editableItem = historyItem(
        uuid = editableUuid,
        reading = BloodSugarReading(value = "150", type = Random),
        isEditable = true
    )
    setContent(
        items = listOf(
            editableItem,
            historyItem(uuid = nonEditableUuid, reading = BloodSugarReading(value = "130", type = Random), isEditable = false)
        ),
        onBloodSugarClick = { clickedMeasurements.add(it) }
    )

    composeRule.onNodeWithTag(bloodSugarHistoryItemTestTag(editableUuid)).assertHasClickAction()
    composeRule.onNodeWithTag(bloodSugarHistoryItemTestTag(nonEditableUuid)).assertHasNoClickAction()
    composeRule.onNodeWithTag(bloodSugarHistoryItemTestTag(editableUuid)).performClick()

    assertThat(clickedMeasurements).containsExactly(editableItem.measurement)
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(BLOOD_SUGAR_HISTORY_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun historyItem(
      reading: BloodSugarReading,
      isEditable: Boolean,
      uuid: UUID = UUID.fromString("a3f1c2d4-5b6e-4f70-8a91-b2c3d4e5f601"),
  ): BloodSugarHistoryItem {
    return BloodSugarHistoryItem(
        measurement = TestData.bloodSugarMeasurement(
            uuid = uuid,
            reading = reading
        ),
        bloodSugarDate = "10-Aug-2019",
        bloodSugarTime = null,
        isBloodSugarEditable = isEditable,
        bloodSugarUnitPreference = BloodSugarUnitPreference.Mg
    )
  }

  private fun setContent(
      title: String = "Anish Acharya, M, 43",
      items: List<BloodSugarHistoryListItem> = emptyList(),
      onBackClick: () -> Unit = {},
      onNewBloodSugarClick: () -> Unit = {},
      onBloodSugarClick: (BloodSugarMeasurement) -> Unit = {},
  ) {
    val bloodSugars = flowOf(PagingData.from(items))
    composeRule.setContent {
      SimpleTheme {
        BloodSugarHistoryScreenView(
            title = title,
            bloodSugars = bloodSugars.collectAsLazyPagingItems(),
            onBackClick = onBackClick,
            onNewBloodSugarClick = onNewBloodSugarClick,
            onBloodSugarClick = onBloodSugarClick
        )
      }
    }
  }
}
