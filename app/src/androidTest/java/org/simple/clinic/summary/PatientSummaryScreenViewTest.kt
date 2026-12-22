package org.simple.clinic.summary

import androidx.activity.ComponentActivity
import androidx.compose.material.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.compose.PATIENT_SUMMARY_DONE_BUTTON_TEST_TAG
import org.simple.clinic.summary.compose.PATIENT_SUMMARY_LOG_TELECONSULT_BUTTON_TEST_TAG
import org.simple.clinic.summary.compose.PATIENT_SUMMARY_PROGRESS_TEST_TAG
import org.simple.clinic.summary.compose.PATIENT_SUMMARY_REGISTERED_FACILITY_TEST_TAG
import org.simple.clinic.summary.compose.PATIENT_SUMMARY_TELECONSULT_BUTTON_TEST_TAG
import org.simple.clinic.summary.compose.PatientSummaryScreenView

class PatientSummaryScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theProgressShouldBeShownAndTheContentHiddenWhileLoading() {
    setContent(isLoading = true)

    composeRule.onNodeWithTag(PATIENT_SUMMARY_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText("Card content").assertIsNotDisplayed()
  }

  @Test
  fun theContentAndRegisteredFacilityShouldBeShownWhenLoaded() {
    setContent(isLoading = false, registeredFacilityNameAndDate = "20-Sep-2019 at DH Bhatinda")

    composeRule.onNodeWithTag(PATIENT_SUMMARY_PROGRESS_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithText("Card content").assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_registered_faciliy_title)).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_SUMMARY_REGISTERED_FACILITY_TEST_TAG).assertTextEquals("20-Sep-2019 at DH Bhatinda")
  }

  @Test
  fun theRegisteredFacilityShouldNotBeShownWhenThereIsNone() {
    setContent(isLoading = false, registeredFacilityNameAndDate = null)

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_registered_faciliy_title)).assertDoesNotExist()
  }

  @Test
  fun clickingOnTheDoneAndTeleconsultButtonsShouldNotify() {
    var doneClicks = 0
    var teleconsultClicks = 0
    setContent(
        isLoading = false,
        showTeleconsultButton = true,
        onDoneClick = { doneClicks++ },
        onTeleconsultClick = { teleconsultClicks++ }
    )

    composeRule.onNodeWithTag(PATIENT_SUMMARY_DONE_BUTTON_TEST_TAG).performClick()
    composeRule.onNodeWithTag(PATIENT_SUMMARY_TELECONSULT_BUTTON_TEST_TAG).performClick()

    assertThat(doneClicks).isEqualTo(1)
    assertThat(teleconsultClicks).isEqualTo(1)
    composeRule.onNodeWithTag(PATIENT_SUMMARY_LOG_TELECONSULT_BUTTON_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun clickingOnLogTeleconsultShouldNotify() {
    var logTeleconsultClicks = 0
    setContent(
        isLoading = false,
        showDoneButtonFrame = false,
        showLogTeleconsultButtonFrame = true,
        onLogTeleconsultClick = { logTeleconsultClicks++ }
    )

    composeRule.onNodeWithTag(PATIENT_SUMMARY_DONE_BUTTON_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_SUMMARY_LOG_TELECONSULT_BUTTON_TEST_TAG).performClick()

    assertThat(logTeleconsultClicks).isEqualTo(1)
  }

  @Test
  fun theTeleconsultButtonShouldNotBeShownWhenItIsDisabled() {
    setContent(isLoading = false, showTeleconsultButton = false)

    composeRule.onNodeWithTag(PATIENT_SUMMARY_TELECONSULT_BUTTON_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_SUMMARY_DONE_BUTTON_TEST_TAG).assertIsDisplayed()
  }

  private fun setContent(
      isLoading: Boolean,
      registeredFacilityNameAndDate: String? = null,
      showDoneButtonFrame: Boolean = true,
      showTeleconsultButton: Boolean = false,
      showLogTeleconsultButtonFrame: Boolean = false,
      onDoneClick: () -> Unit = {},
      onTeleconsultClick: () -> Unit = {},
      onLogTeleconsultClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        PatientSummaryScreenView(
            isLoading = isLoading,
            registeredFacilityNameAndDate = registeredFacilityNameAndDate,
            showDoneButtonFrame = showDoneButtonFrame,
            showTeleconsultButton = showTeleconsultButton,
            showLogTeleconsultButtonFrame = showLogTeleconsultButtonFrame,
            onDoneClick = onDoneClick,
            onTeleconsultClick = onTeleconsultClick,
            onLogTeleconsultClick = onLogTeleconsultClick
        ) {
          Text(text = "Card content")
        }
      }
    }
  }
}
