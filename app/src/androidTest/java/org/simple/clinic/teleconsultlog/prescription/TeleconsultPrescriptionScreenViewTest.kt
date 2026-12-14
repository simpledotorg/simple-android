package org.simple.clinic.teleconsultlog.prescription

import androidx.activity.ComponentActivity
import androidx.compose.material.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.prescription.compose.TELECONSULT_PRESCRIPTION_BACK_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.compose.TELECONSULT_PRESCRIPTION_NEXT_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.compose.TELECONSULT_PRESCRIPTION_TITLE_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.compose.TeleconsultPrescriptionScreenView

class TeleconsultPrescriptionScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theTitleAndCardsShouldBeShown() {
    setContent()

    composeRule.onNodeWithTag(TELECONSULT_PRESCRIPTION_TITLE_TEST_TAG).assertTextEquals("Anish Acharya, M, 56")
    composeRule.onNodeWithText("Patient info").assertIsDisplayed()
    composeRule.onNodeWithText("Medicines").assertIsDisplayed()
    composeRule.onNodeWithText("Doctor info").assertIsDisplayed()
  }

  @Test
  fun clickingOnBackShouldNotify() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(TELECONSULT_PRESCRIPTION_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnNextShouldNotify() {
    var nextClicks = 0
    setContent(onNextClick = { nextClicks++ })

    composeRule.onNodeWithTag(TELECONSULT_PRESCRIPTION_NEXT_TEST_TAG).performClick()

    assertThat(nextClicks).isEqualTo(1)
  }

  private fun setContent(
      onBackClick: () -> Unit = {},
      onNextClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        TeleconsultPrescriptionScreenView(
            title = "Anish Acharya, M, 56",
            onBackClick = onBackClick,
            onNextClick = onNextClick,
            patientInfo = { Text(text = "Patient info") },
            medicines = { Text(text = "Medicines") },
            doctorInfo = { Text(text = "Doctor info") }
        )
      }
    }
  }
}
