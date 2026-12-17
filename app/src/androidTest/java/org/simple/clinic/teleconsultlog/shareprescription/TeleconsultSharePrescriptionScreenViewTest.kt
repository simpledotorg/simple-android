package org.simple.clinic.teleconsultlog.shareprescription

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.TestData
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency
import org.simple.clinic.teleconsultlog.shareprescription.compose.TELECONSULT_SHARE_PRESCRIPTION_BACK_TEST_TAG
import org.simple.clinic.teleconsultlog.shareprescription.compose.TELECONSULT_SHARE_PRESCRIPTION_DATE_TEST_TAG
import org.simple.clinic.teleconsultlog.shareprescription.compose.TELECONSULT_SHARE_PRESCRIPTION_DONE_TEST_TAG
import org.simple.clinic.teleconsultlog.shareprescription.compose.TELECONSULT_SHARE_PRESCRIPTION_DOWNLOAD_TEST_TAG
import org.simple.clinic.teleconsultlog.shareprescription.compose.TELECONSULT_SHARE_PRESCRIPTION_INSTRUCTIONS_TEST_TAG
import org.simple.clinic.teleconsultlog.shareprescription.compose.TELECONSULT_SHARE_PRESCRIPTION_PATIENT_TEST_TAG
import org.simple.clinic.teleconsultlog.shareprescription.compose.TELECONSULT_SHARE_PRESCRIPTION_REGISTRATION_ID_TEST_TAG
import org.simple.clinic.teleconsultlog.shareprescription.compose.TELECONSULT_SHARE_PRESCRIPTION_SHARE_TEST_TAG
import org.simple.clinic.teleconsultlog.shareprescription.compose.TELECONSULT_SHARE_PRESCRIPTION_SIGNATURE_TEST_TAG
import org.simple.clinic.teleconsultlog.shareprescription.compose.TeleconsultSharePrescriptionScreenView
import org.simple.clinic.teleconsultlog.shareprescription.compose.teleconsultSharePrescriptionMedicineTestTag
import java.time.Duration
import java.util.UUID

class TeleconsultSharePrescriptionScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val amlodipine = TestData.prescription(
      uuid = UUID.fromString("2c8f1e7a-9b3d-4a6e-8f1c-5d7b9e2a4c61"),
      name = "Amlodipine",
      dosage = "10 mg",
      frequency = MedicineFrequency.OD,
      durationInDays = null
  )

  @Test
  fun thePrescriptionShouldBeShown() {
    setContent()

    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_PATIENT_TEST_TAG).assertTextEquals("Anish Acharya, M, 56")
    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_DATE_TEST_TAG).assertTextEquals("15-Sep-2020")
    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_INSTRUCTIONS_TEST_TAG).assertTextEquals("Remind to come back in 30 days")
    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_REGISTRATION_ID_TEST_TAG)
        .assertTextEquals(composeRule.activity.getString(R.string.screen_teleconsult_share_prescription_medical_registration_id, "637835171"))
    composeRule.onNodeWithTag(teleconsultSharePrescriptionMedicineTestTag(0), useUnmergedTree = true)
        .assertExists()
  }

  @Test
  fun theSignatureShouldBeShownWhenItIsLoaded() {
    val signature = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888).asImageBitmap()
    setContent(signature = signature)

    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_SIGNATURE_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun theSignatureShouldNotBeShownWhenItIsNotLoaded() {
    setContent(signature = null)

    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_SIGNATURE_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun clickingOnDownloadShouldCreateAnImageOfThePrescription() {
    val bitmaps = mutableListOf<Bitmap>()
    setContent(onDownloadClick = { bitmaps.add(it) })

    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_DOWNLOAD_TEST_TAG).performClick()
    composeRule.waitUntil(timeoutMillis = 5000) { bitmaps.isNotEmpty() }

    assertThat(bitmaps.single().width).isEqualTo(1500)
    assertThat(bitmaps.single().height).isGreaterThan(0)
  }

  @Test
  fun clickingOnShareShouldCreateAnImageOfThePrescription() {
    val bitmaps = mutableListOf<Bitmap>()
    setContent(onShareClick = { bitmaps.add(it) })

    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_SHARE_TEST_TAG).performClick()
    composeRule.waitUntil(timeoutMillis = 5000) { bitmaps.isNotEmpty() }

    assertThat(bitmaps.single().width).isEqualTo(1500)
  }

  @Test
  fun clickingOnDownloadWhileInProgressShouldDoNothing() {
    val bitmaps = mutableListOf<Bitmap>()
    setContent(isDownloadInProgress = true, onDownloadClick = { bitmaps.add(it) })

    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_DOWNLOAD_TEST_TAG).performClick()
    composeRule.waitForIdle()

    assertThat(bitmaps).isEmpty()
  }

  @Test
  fun clickingOnDoneAndBackShouldNotify() {
    val clicks = mutableListOf<String>()
    setContent(onBackClick = { clicks.add("back") }, onDoneClick = { clicks.add("done") })

    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_DONE_TEST_TAG).performClick()
    composeRule.onNodeWithTag(TELECONSULT_SHARE_PRESCRIPTION_BACK_TEST_TAG).performClick()

    assertThat(clicks).containsExactly("done", "back").inOrder()
  }

  private fun setContent(
      signature: ImageBitmap? = null,
      isDownloadInProgress: Boolean = false,
      onBackClick: () -> Unit = {},
      onDownloadClick: (Bitmap) -> Unit = {},
      onShareClick: (Bitmap) -> Unit = {},
      onDoneClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        TeleconsultSharePrescriptionScreenView(
            patientNameGenderAge = "Anish Acharya, M, 56",
            patientAddress = "House No. 14, Guru Gobind Singh Nagar",
            prescriptionDate = "15-Sep-2020",
            medicines = TeleconsultSharePrescriptionItem.from(
                medicines = listOf(amlodipine),
                defaultDuration = Duration.ofDays(30),
                defaultFrequency = MedicineFrequency.OD
            ),
            instructions = "Remind to come back in 30 days",
            signature = signature,
            medicalRegistrationId = "637835171",
            isDownloadInProgress = isDownloadInProgress,
            isShareInProgress = false,
            onBackClick = onBackClick,
            onDownloadClick = onDownloadClick,
            onShareClick = onShareClick,
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
