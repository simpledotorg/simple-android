package org.simple.clinic.summary.teleconsultation.status

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.teleconsultation.status.compose.TELECONSULT_STATUS_DONE_TEST_TAG
import org.simple.clinic.summary.teleconsultation.status.compose.TELECONSULT_STATUS_NO_TEST_TAG
import org.simple.clinic.summary.teleconsultation.status.compose.TELECONSULT_STATUS_TITLE_TEST_TAG
import org.simple.clinic.summary.teleconsultation.status.compose.TELECONSULT_STATUS_WAITING_TEST_TAG
import org.simple.clinic.summary.teleconsultation.status.compose.TELECONSULT_STATUS_YES_TEST_TAG
import org.simple.clinic.summary.teleconsultation.status.compose.TeleconsultStatusSheetView
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultStatus

class TeleconsultStatusSheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theDoneButtonShouldBeDisabledWhenNoStatusIsSelected() {
    setContent(selectedStatus = null, doneButtonEnabled = false)

    composeRule.onNodeWithTag(TELECONSULT_STATUS_TITLE_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(TELECONSULT_STATUS_YES_TEST_TAG).assertIsNotSelected()
    composeRule.onNodeWithTag(TELECONSULT_STATUS_NO_TEST_TAG).assertIsNotSelected()
    composeRule.onNodeWithTag(TELECONSULT_STATUS_WAITING_TEST_TAG).assertIsNotSelected()
    composeRule.onNodeWithTag(TELECONSULT_STATUS_DONE_TEST_TAG).assertIsNotEnabled()
  }

  @Test
  fun theSelectedStatusShouldBeShown() {
    setContent(selectedStatus = TeleconsultStatus.No, doneButtonEnabled = true)

    composeRule.onNodeWithTag(TELECONSULT_STATUS_NO_TEST_TAG).assertIsSelected()
    composeRule.onNodeWithTag(TELECONSULT_STATUS_YES_TEST_TAG).assertIsNotSelected()
    composeRule.onNodeWithTag(TELECONSULT_STATUS_DONE_TEST_TAG).assertIsEnabled()
  }

  @Test
  fun clickingOnAStatusShouldSelectIt() {
    val selectedStatuses = mutableListOf<TeleconsultStatus>()
    setContent(selectedStatus = null, doneButtonEnabled = false, onStatusSelected = { selectedStatuses.add(it) })

    composeRule.onNodeWithTag(TELECONSULT_STATUS_YES_TEST_TAG).performClick()
    composeRule.onNodeWithTag(TELECONSULT_STATUS_WAITING_TEST_TAG).performClick()

    assertThat(selectedStatuses).containsExactly(TeleconsultStatus.Yes, TeleconsultStatus.StillWaiting).inOrder()
  }

  @Test
  fun clickingOnDoneShouldNotify() {
    var doneClicks = 0
    setContent(selectedStatus = TeleconsultStatus.Yes, doneButtonEnabled = true, onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(TELECONSULT_STATUS_DONE_TEST_TAG).performClick()

    assertThat(doneClicks).isEqualTo(1)
  }

  private fun setContent(
      selectedStatus: TeleconsultStatus?,
      doneButtonEnabled: Boolean,
      onStatusSelected: (TeleconsultStatus) -> Unit = {},
      onDoneClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        TeleconsultStatusSheetView(
            selectedStatus = selectedStatus,
            doneButtonEnabled = doneButtonEnabled,
            onStatusSelected = onStatusSelected,
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
