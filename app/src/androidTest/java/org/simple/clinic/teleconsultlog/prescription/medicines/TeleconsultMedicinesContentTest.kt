package org.simple.clinic.teleconsultlog.prescription.medicines

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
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
import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency
import org.simple.clinic.teleconsultlog.prescription.medicines.compose.TELECONSULT_MEDICINES_EDIT_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.medicines.compose.TELECONSULT_MEDICINES_EMPTY_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.medicines.compose.TELECONSULT_MEDICINES_REQUIRED_ERROR_TEST_TAG
import org.simple.clinic.teleconsultlog.prescription.medicines.compose.TeleconsultMedicinesContent
import org.simple.clinic.teleconsultlog.prescription.medicines.compose.teleconsultMedicineDurationTestTag
import org.simple.clinic.teleconsultlog.prescription.medicines.compose.teleconsultMedicineFrequencyTestTag
import org.simple.clinic.teleconsultlog.prescription.medicines.compose.teleconsultMedicineNameTestTag
import java.time.Duration
import java.util.UUID

class TeleconsultMedicinesContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val amlodipine = TestData.prescription(
      uuid = UUID.fromString("5a4b0f3e-6c1d-4f2a-9b8e-7d6c5b4a3f21"),
      name = "Amlodipine",
      dosage = "5 mg",
      frequency = MedicineFrequency.BD,
      durationInDays = 15
  )

  private val labels = mapOf<MedicineFrequency?, DrugFrequencyLabel>(
      MedicineFrequency.OD to DrugFrequencyLabel(label = "OD"),
      MedicineFrequency.BD to DrugFrequencyLabel(label = "BD"),
      MedicineFrequency.TDS to DrugFrequencyLabel(label = "TDS"),
      MedicineFrequency.QDS to DrugFrequencyLabel(label = "QDS")
  )

  @Test
  fun theMedicinesShouldBeShown() {
    setContent(medicines = listOf(amlodipine))

    composeRule.onNodeWithTag(teleconsultMedicineNameTestTag(amlodipine.uuid))
        .assertTextEquals(composeRule.activity.getString(R.string.list_item_teleconsult_medicines_name, "Amlodipine", "5 mg"))
    composeRule.onNodeWithTag(teleconsultMedicineFrequencyTestTag(amlodipine.uuid)).assertTextEquals("BD")
    composeRule.onNodeWithTag(teleconsultMedicineDurationTestTag(amlodipine.uuid))
        .assertTextEquals(composeRule.activity.resources.getQuantityString(R.plurals.list_item_teleconsult_medicine_duration, 15, "15"))
    composeRule.onNodeWithTag(TELECONSULT_MEDICINES_EDIT_TEST_TAG)
        .assertTextEquals(composeRule.activity.getString(R.string.view_teleconsult_medicines_edit).uppercase())
    composeRule.onNodeWithTag(TELECONSULT_MEDICINES_EMPTY_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theEmptyStateAndRequiredErrorShouldBeShown() {
    setContent(
        medicines = null,
        showNoMedicines = true,
        editButtonTextRes = R.string.view_teleconsult_medicines_add,
        showMedicinesRequiredError = true
    )

    composeRule.onNodeWithTag(TELECONSULT_MEDICINES_EMPTY_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(TELECONSULT_MEDICINES_REQUIRED_ERROR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(TELECONSULT_MEDICINES_EDIT_TEST_TAG)
        .assertTextEquals(composeRule.activity.getString(R.string.view_teleconsult_medicines_add).uppercase())
  }

  @Test
  fun clickingOnTheButtonsShouldNotify() {
    var editClicks = 0
    val durationClicks = mutableListOf<PrescribedDrug>()
    val frequencyClicks = mutableListOf<PrescribedDrug>()
    setContent(
        medicines = listOf(amlodipine),
        onEditClick = { editClicks++ },
        onDrugDurationClick = { durationClicks.add(it) },
        onDrugFrequencyClick = { frequencyClicks.add(it) }
    )

    composeRule.onNodeWithTag(TELECONSULT_MEDICINES_EDIT_TEST_TAG).performClick()
    composeRule.onNodeWithTag(teleconsultMedicineDurationTestTag(amlodipine.uuid)).performClick()
    composeRule.onNodeWithTag(teleconsultMedicineFrequencyTestTag(amlodipine.uuid)).performClick()

    assertThat(editClicks).isEqualTo(1)
    assertThat(durationClicks).containsExactly(amlodipine)
    assertThat(frequencyClicks).containsExactly(amlodipine)
  }

  @Test
  fun clickingOnASecondDrugShouldNotifyWithThatDrug() {
    val losartan = TestData.prescription(
        uuid = UUID.fromString("9c3e1d2a-4b5f-4e6a-8d7c-1f2e3d4c5b6a"),
        name = "Losartan",
        dosage = "50 mg",
        frequency = MedicineFrequency.OD,
        durationInDays = 30
    )
    val durationClicks = mutableListOf<PrescribedDrug>()
    val frequencyClicks = mutableListOf<PrescribedDrug>()
    setContent(
        medicines = listOf(amlodipine, losartan),
        onDrugDurationClick = { durationClicks.add(it) },
        onDrugFrequencyClick = { frequencyClicks.add(it) }
    )

    composeRule.onNodeWithTag(teleconsultMedicineDurationTestTag(losartan.uuid)).performClick()
    composeRule.onNodeWithTag(teleconsultMedicineFrequencyTestTag(losartan.uuid)).performClick()

    assertThat(durationClicks).containsExactly(losartan)
    assertThat(frequencyClicks).containsExactly(losartan)
  }

  private fun setContent(
      medicines: List<PrescribedDrug>?,
      showNoMedicines: Boolean = false,
      @StringRes editButtonTextRes: Int = R.string.view_teleconsult_medicines_edit,
      showMedicinesRequiredError: Boolean = false,
      onEditClick: () -> Unit = {},
      onDrugDurationClick: (PrescribedDrug) -> Unit = {},
      onDrugFrequencyClick: (PrescribedDrug) -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        TeleconsultMedicinesContent(
            medicines = medicines?.let {
              TeleconsultMedicineItem.from(
                  medicines = it,
                  defaultDuration = Duration.ofDays(30),
                  defaultFrequency = MedicineFrequency.OD,
                  medicineFrequencyToLabelMap = labels
              )
            },
            showNoMedicines = showNoMedicines,
            editButtonTextRes = editButtonTextRes,
            showMedicinesRequiredError = showMedicinesRequiredError,
            onEditClick = onEditClick,
            onDrugDurationClick = onDrugDurationClick,
            onDrugFrequencyClick = onDrugFrequencyClick
        )
      }
    }
  }
}
