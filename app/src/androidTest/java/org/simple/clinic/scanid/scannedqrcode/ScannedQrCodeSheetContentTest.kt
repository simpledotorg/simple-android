package org.simple.clinic.scanid.scannedqrcode

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.scanid.scannedqrcode.compose.SCANNED_QR_CODE_ADD_TO_EXISTING_PATIENT_TEST_TAG
import org.simple.clinic.scanid.scannedqrcode.compose.SCANNED_QR_CODE_IDENTIFIER_TEST_TAG
import org.simple.clinic.scanid.scannedqrcode.compose.SCANNED_QR_CODE_REGISTER_NEW_PATIENT_TEST_TAG
import org.simple.clinic.scanid.scannedqrcode.compose.ScannedQrCodeSheetContent

class ScannedQrCodeSheetContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theIdentifierShouldBeShown() {
    setContent(identifierText = "BP Passport 123 4567")

    composeRule.onNodeWithTag(SCANNED_QR_CODE_IDENTIFIER_TEST_TAG).assertTextEquals("BP Passport 123 4567")
  }

  @Test
  fun clickingOnRegisterNewPatientShouldNotifyTheSheet() {
    var registerClicks = 0
    setContent(onRegisterNewPatientClick = { registerClicks++ })

    composeRule.onNodeWithTag(SCANNED_QR_CODE_REGISTER_NEW_PATIENT_TEST_TAG).performClick()

    assertThat(registerClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnAddToExistingPatientShouldNotifyTheSheet() {
    var addToExistingClicks = 0
    setContent(onAddToExistingPatientClick = { addToExistingClicks++ })

    composeRule.onNodeWithTag(SCANNED_QR_CODE_ADD_TO_EXISTING_PATIENT_TEST_TAG).performClick()

    assertThat(addToExistingClicks).isEqualTo(1)
  }

  private fun setContent(
      identifierText: String = "BP Passport 123 4567",
      onRegisterNewPatientClick: () -> Unit = {},
      onAddToExistingPatientClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        ScannedQrCodeSheetContent(
            identifierText = identifierText,
            onRegisterNewPatientClick = onRegisterNewPatientClick,
            onAddToExistingPatientClick = onAddToExistingPatientClick
        )
      }
    }
  }
}
