package org.simple.clinic.teleconsultlog.medicinefrequency

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.medicinefrequency.compose.MEDICINE_FREQUENCY_SAVE_TEST_TAG
import org.simple.clinic.teleconsultlog.medicinefrequency.compose.MEDICINE_FREQUENCY_TITLE_TEST_TAG
import org.simple.clinic.teleconsultlog.medicinefrequency.compose.MedicineFrequencyOption
import org.simple.clinic.teleconsultlog.medicinefrequency.compose.MedicineFrequencySheetView
import org.simple.clinic.teleconsultlog.medicinefrequency.compose.medicineFrequencyTestTag

class MedicineFrequencySheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val options = listOf(
      MedicineFrequencyOption(MedicineFrequency.OD, "OD"),
      MedicineFrequencyOption(MedicineFrequency.BD, "BD"),
      MedicineFrequencyOption(MedicineFrequency.TDS, "TDS"),
      MedicineFrequencyOption(MedicineFrequency.QDS, "QDS")
  )

  @Test
  fun theTitleAndFrequenciesShouldBeShown() {
    setContent(selectedFrequency = MedicineFrequency.TDS)

    composeRule.onNodeWithTag(MEDICINE_FREQUENCY_TITLE_TEST_TAG).assertTextEquals("Amlodipine 10 mg")
    composeRule.onNodeWithText("OD").assertIsDisplayed()
    composeRule.onNodeWithText("QDS").assertIsDisplayed()
    composeRule.onNodeWithTag(medicineFrequencyTestTag(MedicineFrequency.TDS)).assertIsSelected()
    composeRule.onNodeWithTag(medicineFrequencyTestTag(MedicineFrequency.OD)).assertIsNotSelected()
  }

  @Test
  fun clickingOnAFrequencyShouldSelectIt() {
    val selectedFrequencies = mutableListOf<MedicineFrequency>()
    setContent(selectedFrequency = null, onFrequencySelected = { selectedFrequencies.add(it) })

    composeRule.onNodeWithTag(medicineFrequencyTestTag(MedicineFrequency.BD)).performClick()

    assertThat(selectedFrequencies).containsExactly(MedicineFrequency.BD)
  }

  @Test
  fun clickingOnSaveShouldNotify() {
    var saveClicks = 0
    setContent(selectedFrequency = MedicineFrequency.OD, onSaveClick = { saveClicks++ })

    composeRule.onNodeWithTag(MEDICINE_FREQUENCY_SAVE_TEST_TAG).performClick()

    assertThat(saveClicks).isEqualTo(1)
  }

  private fun setContent(
      selectedFrequency: MedicineFrequency?,
      onFrequencySelected: (MedicineFrequency) -> Unit = {},
      onSaveClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        MedicineFrequencySheetView(
            title = "Amlodipine 10 mg",
            options = options,
            selectedFrequency = selectedFrequency,
            onFrequencySelected = onFrequencySelected,
            onSaveClick = onSaveClick
        )
      }
    }
  }
}
