package org.simple.clinic.summary.prescribeddrugs

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.TestData
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.summary.prescribeddrugs.compose.DrugSummaryCardContent
import org.simple.clinic.util.RealUserClock
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID

class DrugSummaryCardContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theNoMedicinesTextShouldBeShownWhenThereAreNoMedicines() {
    setContent(prescribedDrugs = emptyList())

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.drugsummaryview_no_medicines)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_prescriptions_add).uppercase()).assertIsDisplayed()
  }

  @Test
  fun thePrescribedDrugsShouldBeShown() {
    val amlodipine = TestData.prescription(
        uuid = UUID.fromString("e7e1c0a2-3c55-4f1c-8a8c-1c9d6c7f4b10"),
        name = "Amlodipine",
        dosage = "5 mg"
    )
    setContent(prescribedDrugs = listOf(amlodipine))

    composeRule.onNodeWithText("Amlodipine", substring = true).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_prescriptions_update).uppercase()).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.drugsummaryview_no_medicines)).assertDoesNotExist()
  }

  @Test
  fun clickingOnTheAddButtonShouldNotify() {
    var editClicks = 0
    setContent(prescribedDrugs = emptyList(), onEditMedicinesClick = { editClicks++ })

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patientsummary_prescriptions_add).uppercase()).performClick()

    assertThat(editClicks).isEqualTo(1)
  }

  private fun setContent(
      prescribedDrugs: List<PrescribedDrug>,
      onEditMedicinesClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        DrugSummaryCardContent(
            prescribedDrugs = prescribedDrugs,
            drugDateFormatter = DateTimeFormatter.ISO_DATE,
            userClock = RealUserClock(ZoneOffset.UTC),
            onEditMedicinesClick = onEditMedicinesClick
        )
      }
    }
  }
}
