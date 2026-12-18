package org.simple.clinic.drugs.selection

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.TestData
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.drugs.selection.compose.EDIT_MEDICINES_ADD_NEW_PRESCRIPTION_TEST_TAG
import org.simple.clinic.drugs.selection.compose.EDIT_MEDICINES_BACK_TEST_TAG
import org.simple.clinic.drugs.selection.compose.EDIT_MEDICINES_DONE_TEST_TAG
import org.simple.clinic.drugs.selection.compose.EDIT_MEDICINES_REFILL_TEST_TAG
import org.simple.clinic.drugs.selection.compose.EditMedicinesScreenView
import org.simple.clinic.drugs.selection.compose.customDrugItemTestTag
import org.simple.clinic.drugs.selection.compose.protocolDrugItemTestTag
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency
import java.util.UUID

class EditMedicinesScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val medicineFrequencyToLabelMap = mapOf<MedicineFrequency?, DrugFrequencyLabel>(
      null to DrugFrequencyLabel(label = "None"),
      MedicineFrequency.OD to DrugFrequencyLabel(label = "OD"),
      MedicineFrequency.BD to DrugFrequencyLabel(label = "BD"),
      MedicineFrequency.TDS to DrugFrequencyLabel(label = "TDS"),
      MedicineFrequency.QDS to DrugFrequencyLabel(label = "QDS")
  )

  private val prescribedAmlodipine = TestData.prescription(
      uuid = UUID.fromString("a5c3e1f0-2b4d-4c6e-8f0a-1b3c5d7e9f02"),
      name = "Amlodipine",
      dosage = "5 mg",
      isProtocolDrug = true,
      frequency = MedicineFrequency.OD
  )

  private val customAtenolol = TestData.prescription(
      uuid = UUID.fromString("b6d4f2a1-3c5e-4d7f-9a1b-2c4d6e8fa013"),
      name = "Atenolol",
      dosage = "25 mg",
      isProtocolDrug = false,
      frequency = MedicineFrequency.BD
  )

  private val drugs = listOf(
      CustomPrescribedDrugListItem(
          prescribedDrug = customAtenolol,
          hasTopCorners = true,
          medicineFrequencyToLabelMap = medicineFrequencyToLabelMap
      ),
      ProtocolDrugListItem(
          id = 0,
          drugName = "Amlodipine",
          prescribedDrug = prescribedAmlodipine,
          hasTopCorners = false,
          medicineFrequencyToLabelMap = medicineFrequencyToLabelMap
      ),
      ProtocolDrugListItem(
          id = 1,
          drugName = "Telmisartan",
          prescribedDrug = null,
          hasTopCorners = false,
          medicineFrequencyToLabelMap = medicineFrequencyToLabelMap
      ),
      AddNewPrescriptionListItem
  )

  @Test
  fun theDrugsShouldBeShownWithTheirDosageAndFrequency() {
    setContent()

    composeRule.onNodeWithTag(customDrugItemTestTag(customAtenolol.uuid)).assertIsDisplayed()
    composeRule.onNodeWithText("Atenolol").assertIsDisplayed()
    composeRule.onNodeWithText("25 mg, BD").assertIsDisplayed()
    composeRule.onNodeWithText("Amlodipine").assertIsDisplayed()
    composeRule.onNodeWithText("5 mg, OD").assertIsDisplayed()
    composeRule.onNodeWithText("Telmisartan").assertIsDisplayed()
  }

  @Test
  fun clickingOnAProtocolDrugShouldOpenTheDosagePicker() {
    var clickedDrug: Pair<String, PrescribedDrug?>? = null
    setContent(onProtocolDrugClick = { drugName, prescribedDrug -> clickedDrug = drugName to prescribedDrug })

    composeRule.onNodeWithTag(protocolDrugItemTestTag("Telmisartan")).performClick()

    assertThat(clickedDrug).isEqualTo("Telmisartan" to null)
  }

  @Test
  fun clickingOnAPrescribedProtocolDrugShouldOpenTheDosagePickerWithThePrescription() {
    var clickedDrug: Pair<String, PrescribedDrug?>? = null
    setContent(onProtocolDrugClick = { drugName, prescribedDrug -> clickedDrug = drugName to prescribedDrug })

    composeRule.onNodeWithTag(protocolDrugItemTestTag("Amlodipine")).performClick()

    assertThat(clickedDrug).isEqualTo("Amlodipine" to prescribedAmlodipine)
  }

  @Test
  fun clickingOnACustomDrugShouldOpenTheCustomDrugEntrySheet() {
    var clickedDrug: PrescribedDrug? = null
    setContent(onCustomDrugClick = { clickedDrug = it })

    composeRule.onNodeWithTag(customDrugItemTestTag(customAtenolol.uuid)).performClick()

    assertThat(clickedDrug).isEqualTo(customAtenolol)
  }

  @Test
  fun clickingOnAddNewPrescriptionShouldOpenTheDrugSearch() {
    var addNewPrescriptionClicks = 0
    setContent(onAddNewPrescriptionClick = { addNewPrescriptionClicks++ })

    composeRule.onNodeWithTag(EDIT_MEDICINES_ADD_NEW_PRESCRIPTION_TEST_TAG).performClick()

    assertThat(addNewPrescriptionClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnDoneShouldSaveThePrescriptions() {
    var doneClicks = 0
    setContent(showDoneButton = true, showRefillMedicineButton = false, onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(EDIT_MEDICINES_REFILL_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(EDIT_MEDICINES_DONE_TEST_TAG).performClick()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnRefillMedicineShouldRefillThePrescriptions() {
    var refillClicks = 0
    setContent(showDoneButton = false, showRefillMedicineButton = true, onRefillMedicineClick = { refillClicks++ })

    composeRule.onNodeWithTag(EDIT_MEDICINES_DONE_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(EDIT_MEDICINES_REFILL_TEST_TAG).performClick()

    assertThat(refillClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnBackShouldGoBack() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(EDIT_MEDICINES_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun setContent(
      showDoneButton: Boolean = true,
      showRefillMedicineButton: Boolean = false,
      onBackClick: () -> Unit = {},
      onProtocolDrugClick: (String, PrescribedDrug?) -> Unit = { _, _ -> },
      onCustomDrugClick: (PrescribedDrug) -> Unit = {},
      onAddNewPrescriptionClick: () -> Unit = {},
      onDoneClick: () -> Unit = {},
      onRefillMedicineClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        EditMedicinesScreenView(
            drugs = drugs,
            showDoneButton = showDoneButton,
            showRefillMedicineButton = showRefillMedicineButton,
            onBackClick = onBackClick,
            onProtocolDrugClick = onProtocolDrugClick,
            onCustomDrugClick = onCustomDrugClick,
            onAddNewPrescriptionClick = onAddNewPrescriptionClick,
            onDoneClick = onDoneClick,
            onRefillMedicineClick = onRefillMedicineClick
        )
      }
    }
  }
}
