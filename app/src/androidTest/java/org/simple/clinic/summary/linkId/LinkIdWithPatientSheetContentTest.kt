package org.simple.clinic.summary.linkId

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.linkId.compose.LINK_ID_ADD_PROGRESS_TEST_TAG
import org.simple.clinic.summary.linkId.compose.LINK_ID_ADD_TEST_TAG
import org.simple.clinic.summary.linkId.compose.LINK_ID_CANCEL_TEST_TAG
import org.simple.clinic.summary.linkId.compose.LINK_ID_PATIENT_NAME_TEST_TAG
import org.simple.clinic.summary.linkId.compose.LinkIdWithPatientSheetContent

class LinkIdWithPatientSheetContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun thePatientNameShouldBeShown() {
    setContent(patientName = "Anish Acharya")

    composeRule.onNodeWithTag(LINK_ID_PATIENT_NAME_TEST_TAG).assertTextEquals("Anish Acharya?")
  }

  @Test
  fun clickingOnAddShouldNotifyTheSheet() {
    var addClicks = 0
    setContent(onAddClick = { addClicks++ })

    composeRule.onNodeWithTag(LINK_ID_ADD_TEST_TAG).performClick()

    assertThat(addClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnCancelShouldNotifyTheSheet() {
    var cancelClicks = 0
    setContent(onCancelClick = { cancelClicks++ })

    composeRule.onNodeWithTag(LINK_ID_CANCEL_TEST_TAG).performClick()

    assertThat(cancelClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnAddWhileAddingShouldDoNothing() {
    var addClicks = 0
    setContent(isAddInProgress = true, onAddClick = { addClicks++ })

    composeRule.onNodeWithTag(LINK_ID_ADD_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(LINK_ID_ADD_TEST_TAG).performClick()

    assertThat(addClicks).isEqualTo(0)
  }

  private fun setContent(
      patientName: String? = "Anish Acharya",
      isAddInProgress: Boolean = false,
      onCancelClick: () -> Unit = {},
      onAddClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        LinkIdWithPatientSheetContent(
            patientName = patientName,
            isAddInProgress = isAddInProgress,
            onCancelClick = onCancelClick,
            onAddClick = onAddClick
        )
      }
    }
  }
}
