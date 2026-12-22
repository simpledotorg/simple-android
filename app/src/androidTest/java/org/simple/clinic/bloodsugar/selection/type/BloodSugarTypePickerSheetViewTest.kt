package org.simple.clinic.bloodsugar.selection.type

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.BloodSugarMeasurementType
import org.simple.clinic.bloodsugar.Fasting
import org.simple.clinic.bloodsugar.HbA1c
import org.simple.clinic.bloodsugar.selection.type.compose.BloodSugarTypePickerSheetView
import org.simple.clinic.bloodsugar.selection.type.compose.bloodSugarTypeItemTestTag
import org.simple.clinic.bloodsugar.selection.type.compose.bloodSugarTypes
import org.simple.clinic.common.ui.theme.SimpleTheme

class BloodSugarTypePickerSheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theTitleAndAllBloodSugarTypesShouldBeShown() {
    val activity = composeRule.activity

    setContent()

    composeRule.onNodeWithText(activity.getString(R.string.bloodsugartype_picker_title)).assertIsDisplayed()
    composeRule.onNodeWithText(activity.getString(R.string.bloodsugartype_rbs)).assertIsDisplayed()
    composeRule.onNodeWithText(activity.getString(R.string.bloodsugartype_fbs)).assertIsDisplayed()
    composeRule.onNodeWithText(activity.getString(R.string.bloodsugartype_ppbs)).assertIsDisplayed()
    composeRule.onNodeWithText(activity.getString(R.string.bloodsugartype_hba1c)).assertIsDisplayed()
  }

  @Test
  fun clickingOnABloodSugarTypeShouldSelectIt() {
    var selectedType: BloodSugarMeasurementType? = null
    setContent(onTypeSelected = { selectedType = it })

    composeRule.onNodeWithTag(bloodSugarTypeItemTestTag(1)).performClick()

    assertThat(selectedType).isEqualTo(Fasting)
  }

  @Test
  fun clickingOnHbA1cShouldSelectIt() {
    var selectedType: BloodSugarMeasurementType? = null
    setContent(onTypeSelected = { selectedType = it })

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodsugartype_hba1c)).performClick()

    assertThat(selectedType).isEqualTo(HbA1c)
  }

  private fun setContent(
      onTypeSelected: (BloodSugarMeasurementType) -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        BloodSugarTypePickerSheetView(
            types = bloodSugarTypes,
            onTypeSelected = onTypeSelected
        )
      }
    }
  }
}
