package org.simple.clinic.teleconsultlog.prescription.doctorinfo

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose.TELECONSULT_DOCTOR_INFO_ACKNOWLEDGEMENT_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose.TELECONSULT_DOCTOR_INFO_ADD_SIGNATURE_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose.TELECONSULT_DOCTOR_INFO_INSTRUCTIONS_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose.TELECONSULT_DOCTOR_INFO_REGISTRATION_ID_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose.TELECONSULT_DOCTOR_INFO_SIGNATURE_ERROR_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose.TELECONSULT_DOCTOR_INFO_SIGNATURE_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose.TeleconsultDoctorInfoContent

class TeleconsultDoctorInfoContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theAddSignatureButtonAndAcknowledgementShouldBeShownWhenThereIsNoSignature() {
    setContent(signature = null, doctorName = "Dr. Manjeet Kaur")

    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_ADD_SIGNATURE_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_SIGNATURE_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_SIGNATURE_ERROR_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_ACKNOWLEDGEMENT_TEST_TAG)
        .assertTextEquals(composeRule.activity.getString(R.string.view_teleconsult_doctor_info_acknowledgement, "Dr. Manjeet Kaur"))
  }

  @Test
  fun theSignatureShouldBeShownWhenItIsAvailable() {
    val signature = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888).asImageBitmap()
    setContent(signature = signature)

    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_SIGNATURE_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_ADD_SIGNATURE_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theSignatureErrorShouldBeShown() {
    setContent(signature = null, showSignatureError = true)

    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_SIGNATURE_ERROR_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun clickingOnAddSignatureShouldNotify() {
    var addSignatureClicks = 0
    setContent(signature = null, onAddSignatureClick = { addSignatureClicks++ })

    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_ADD_SIGNATURE_TEST_TAG).performClick()

    assertThat(addSignatureClicks).isEqualTo(1)
  }

  @Test
  fun typingInTheFieldsShouldNotifyTheChanges() {
    val instructionChanges = mutableListOf<String>()
    val registrationIdChanges = mutableListOf<String>()
    setContent(
        signature = null,
        onInstructionsChange = { instructionChanges.add(it) },
        onMedicalRegistrationIdChange = { registrationIdChanges.add(it) }
    )

    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_INSTRUCTIONS_TEST_TAG).performTextInput("After food")
    composeRule.onNodeWithTag(TELECONSULT_DOCTOR_INFO_REGISTRATION_ID_TEST_TAG).performTextInput("12345")

    assertThat(instructionChanges.last()).isEqualTo("After food")
    assertThat(registrationIdChanges.last()).isEqualTo("12345")
  }

  private fun setContent(
      signature: ImageBitmap?,
      showSignatureError: Boolean = false,
      doctorName: String? = null,
      onInstructionsChange: (String) -> Unit = {},
      onMedicalRegistrationIdChange: (String) -> Unit = {},
      onAddSignatureClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      var instructions by remember { mutableStateOf(TextFieldValue("")) }
      var registrationId by remember { mutableStateOf(TextFieldValue("")) }

      SimpleTheme {
        TeleconsultDoctorInfoContent(
            instructions = instructions,
            medicalRegistrationId = registrationId,
            signature = signature,
            showSignatureError = showSignatureError,
            doctorName = doctorName,
            onInstructionsChange = {
              instructions = it
              onInstructionsChange(it.text)
            },
            onMedicalRegistrationIdChange = {
              registrationId = it
              onMedicalRegistrationIdChange(it.text)
            },
            onAddSignatureClick = onAddSignatureClick
        )
      }
    }
  }
}
