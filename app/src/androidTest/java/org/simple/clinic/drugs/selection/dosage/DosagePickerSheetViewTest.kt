package org.simple.clinic.drugs.selection.dosage

import androidx.activity.ComponentActivity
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
import org.simple.clinic.drugs.selection.dosage.compose.DOSAGE_PICKER_NONE_TEST_TAG
import org.simple.clinic.drugs.selection.dosage.compose.DOSAGE_PICKER_TITLE_TEST_TAG
import org.simple.clinic.drugs.selection.dosage.compose.DosagePickerSheetView
import org.simple.clinic.drugs.selection.dosage.compose.dosageItemTestTag
import org.simple.clinic.protocol.ProtocolDrug
import java.util.UUID

class DosagePickerSheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val amlodipine5 = TestData.protocolDrug(
      uuid = UUID.fromString("22751f47-4a4a-4459-bb2b-e137ec47757e"),
      name = "Amlodipine",
      dosage = "5 mg"
  )
  private val amlodipine10 = TestData.protocolDrug(
      uuid = UUID.fromString("29cf2315-d2b5-4a7f-b19a-34f998b82513"),
      name = "Amlodipine",
      dosage = "10 mg"
  )

  @Test
  fun theDrugNameAndTheDosagesShouldBeShown() {
    setContent(hasExistingPrescription = false)

    composeRule.onNodeWithTag(DOSAGE_PICKER_TITLE_TEST_TAG).assertTextEquals(composeRule.activity.getString(R.string.prescribed_drug_with_dosages_sheet_drug_name, "Amlodipine"))
    composeRule.onNodeWithTag(dosageItemTestTag(amlodipine5.uuid)).assertTextEquals("5 mg")
    composeRule.onNodeWithTag(dosageItemTestTag(amlodipine10.uuid)).assertTextEquals("10 mg")
    composeRule.onNodeWithTag(DOSAGE_PICKER_NONE_TEST_TAG)
        .assertIsDisplayed()
        .assertTextEquals(composeRule.activity.getString(R.string.prescribed_drugs_dosage_none))
  }

  @Test
  fun theRemoveOptionShouldBeShownWhenThereIsAnExistingPrescription() {
    setContent(hasExistingPrescription = true)

    composeRule.onNodeWithTag(DOSAGE_PICKER_NONE_TEST_TAG)
        .assertTextEquals(composeRule.activity.getString(R.string.prescribed_drugs_dosage_remove))
  }

  @Test
  fun clickingOnADosageShouldSelectIt() {
    var selectedDosage: ProtocolDrug? = null
    setContent(hasExistingPrescription = false, onDosageClick = { selectedDosage = it })

    composeRule.onNodeWithTag(dosageItemTestTag(amlodipine10.uuid)).performClick()

    assertThat(selectedDosage).isEqualTo(amlodipine10)
  }

  @Test
  fun clickingOnNoneShouldSelectNone() {
    var noneClicks = 0
    setContent(hasExistingPrescription = false, onNoneClick = { noneClicks++ })

    composeRule.onNodeWithTag(DOSAGE_PICKER_NONE_TEST_TAG).performClick()

    assertThat(noneClicks).isEqualTo(1)
  }

  private fun setContent(
      hasExistingPrescription: Boolean,
      onDosageClick: (ProtocolDrug) -> Unit = {},
      onNoneClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        DosagePickerSheetView(
            drugName = "Amlodipine",
            dosages = DosageListItem.from(listOf(amlodipine5, amlodipine10), hasExistingPrescription),
            onDosageClick = onDosageClick,
            onNoneClick = onNoneClick
        )
      }
    }
  }
}
