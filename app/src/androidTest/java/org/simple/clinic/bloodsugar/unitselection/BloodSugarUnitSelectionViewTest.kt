package org.simple.clinic.bloodsugar.unitselection

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.unitselection.compose.BLOOD_SUGAR_UNIT_MG_TEST_TAG
import org.simple.clinic.bloodsugar.unitselection.compose.BLOOD_SUGAR_UNIT_MMOL_TEST_TAG
import org.simple.clinic.bloodsugar.unitselection.compose.BloodSugarUnitSelectionView
import org.simple.clinic.common.ui.theme.SimpleTheme

class BloodSugarUnitSelectionViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun bothUnitsShouldBeShown() {
    val mgText = composeRule.activity.getString(R.string.bloodsugarentry_mg_dl)
    val mmolText = composeRule.activity.getString(R.string.bloodsugarentry_mmol_l)

    setContent(initialUnit = null)

    composeRule.onNodeWithText(mgText).assertIsDisplayed()
    composeRule.onNodeWithText(mmolText).assertIsDisplayed()
  }

  @Test
  fun thePrefilledUnitShouldBeSelected() {
    setContent(initialUnit = BloodSugarUnitPreference.Mmol)

    composeRule.onNodeWithTag(BLOOD_SUGAR_UNIT_MMOL_TEST_TAG).assertIsSelected()
    composeRule.onNodeWithTag(BLOOD_SUGAR_UNIT_MG_TEST_TAG).assertIsNotSelected()
  }

  @Test
  fun clickingOnAUnitShouldSelectIt() {
    var selectedUnit: BloodSugarUnitPreference? = null
    setContent(
        initialUnit = BloodSugarUnitPreference.Mg,
        onUnitSelected = { selectedUnit = it }
    )

    composeRule.onNodeWithTag(BLOOD_SUGAR_UNIT_MMOL_TEST_TAG).performClick()

    assertThat(selectedUnit).isEqualTo(BloodSugarUnitPreference.Mmol)
    composeRule.onNodeWithTag(BLOOD_SUGAR_UNIT_MMOL_TEST_TAG).assertIsSelected()
    composeRule.onNodeWithTag(BLOOD_SUGAR_UNIT_MG_TEST_TAG).assertIsNotSelected()
  }

  private fun setContent(
      initialUnit: BloodSugarUnitPreference?,
      onUnitSelected: (BloodSugarUnitPreference) -> Unit = {},
  ) {
    composeRule.setContent {
      var selectedUnit by remember { mutableStateOf(initialUnit) }

      SimpleTheme {
        BloodSugarUnitSelectionView(
            selectedUnit = selectedUnit,
            onUnitSelected = {
              selectedUnit = it
              onUnitSelected(it)
            }
        )
      }
    }
  }
}
