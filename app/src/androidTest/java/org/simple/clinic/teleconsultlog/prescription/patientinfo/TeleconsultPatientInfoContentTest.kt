package org.simple.clinic.teleconsultlog.prescription.patientinfo

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.prescription.patientinfo.compose.TELECONSULT_PATIENT_INFO_ADDRESS_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.patientinfo.compose.TELECONSULT_PATIENT_INFO_DATE_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.patientinfo.compose.TELECONSULT_PATIENT_INFO_NAME_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.patientinfo.compose.TeleconsultPatientInfoContent

class TeleconsultPatientInfoContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun thePatientInformationAndPrescriptionDateShouldBeShown() {
    composeRule.setContent {
      SimpleTheme {
        TeleconsultPatientInfoContent(
            patientNameGenderAge = "Anish Acharya, M, 56",
            patientAddress = "House No. 14, Guru Gobind Singh Nagar",
            prescriptionDate = "15-Sep-2020"
        )
      }
    }

    composeRule.onNodeWithTag(TELECONSULT_PATIENT_INFO_NAME_TEST_TAG).assertTextEquals("Anish Acharya, M, 56")
    composeRule.onNodeWithTag(TELECONSULT_PATIENT_INFO_ADDRESS_TEST_TAG).assertTextEquals("House No. 14, Guru Gobind Singh Nagar")
    composeRule.onNodeWithTag(TELECONSULT_PATIENT_INFO_DATE_TEST_TAG).assertTextEquals("15-Sep-2020")
  }
}
