package org.simple.clinic.teleconsultlog.teleconsultrecord.screen

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultationType
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TELECONSULT_RECORD_AUDIO_TEST_TAG
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TELECONSULT_RECORD_BACK_TEST_TAG
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TELECONSULT_RECORD_DONE_PROGRESS_TEST_TAG
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TELECONSULT_RECORD_DONE_TEST_TAG
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TELECONSULT_RECORD_MESSAGE_TEST_TAG
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TELECONSULT_RECORD_PATIENT_CONSENTED_TEST_TAG
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TELECONSULT_RECORD_PATIENT_TOOK_MEDICINES_TEST_TAG
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TELECONSULT_RECORD_TITLE_TEST_TAG
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TeleconsultRecordScreenView

class TeleconsultRecordScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theRecordDetailsShouldBeShown() {
    setContent(teleconsultationType = TeleconsultationType.Audio, patientTookMedicines = true, patientConsented = false)

    composeRule.onNodeWithTag(TELECONSULT_RECORD_TITLE_TEST_TAG).assertTextEquals("Anish Acharya, M, 47")
    composeRule.onNodeWithTag(TELECONSULT_RECORD_AUDIO_TEST_TAG).assertIsSelected()
    composeRule.onNodeWithTag(TELECONSULT_RECORD_MESSAGE_TEST_TAG).assertIsNotSelected()
    composeRule.onNodeWithTag(TELECONSULT_RECORD_PATIENT_TOOK_MEDICINES_TEST_TAG).assertIsOn()
    composeRule.onNodeWithTag(TELECONSULT_RECORD_PATIENT_CONSENTED_TEST_TAG).assertIsOff()
  }

  @Test
  fun changingTheInputsShouldNotify() {
    val selectedTypes = mutableListOf<TeleconsultationType>()
    val tookMedicinesChanges = mutableListOf<Boolean>()
    val consentedChanges = mutableListOf<Boolean>()
    setContent(
        teleconsultationType = TeleconsultationType.Audio,
        patientTookMedicines = true,
        patientConsented = true,
        onTeleconsultationTypeSelected = { selectedTypes.add(it) },
        onPatientTookMedicinesChange = { tookMedicinesChanges.add(it) },
        onPatientConsentedChange = { consentedChanges.add(it) }
    )

    composeRule.onNodeWithTag(TELECONSULT_RECORD_MESSAGE_TEST_TAG).performClick()
    composeRule.onNodeWithTag(TELECONSULT_RECORD_PATIENT_TOOK_MEDICINES_TEST_TAG).performClick()
    composeRule.onNodeWithTag(TELECONSULT_RECORD_PATIENT_CONSENTED_TEST_TAG).performClick()

    assertThat(selectedTypes).containsExactly(TeleconsultationType.Message)
    assertThat(tookMedicinesChanges).containsExactly(false)
    assertThat(consentedChanges).containsExactly(false)
  }

  @Test
  fun clickingOnDoneAndBackShouldNotify() {
    val clicks = mutableListOf<String>()
    setContent(
        teleconsultationType = TeleconsultationType.Video,
        onBackClick = { clicks.add("back") },
        onDoneClick = { clicks.add("done") }
    )

    composeRule.onNodeWithTag(TELECONSULT_RECORD_DONE_TEST_TAG).performClick()
    composeRule.onNodeWithTag(TELECONSULT_RECORD_BACK_TEST_TAG).performClick()

    assertThat(clicks).containsExactly("done", "back").inOrder()
  }

  @Test
  fun clickingOnDoneWhileInProgressShouldDoNothing() {
    var doneClicks = 0
    setContent(
        teleconsultationType = TeleconsultationType.Video,
        isDoneInProgress = true,
        onDoneClick = { doneClicks++ }
    )

    composeRule.onNodeWithTag(TELECONSULT_RECORD_DONE_PROGRESS_TEST_TAG, useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithTag(TELECONSULT_RECORD_DONE_TEST_TAG).performClick()

    assertThat(doneClicks).isEqualTo(0)
  }

  private fun setContent(
      teleconsultationType: TeleconsultationType?,
      patientTookMedicines: Boolean = true,
      patientConsented: Boolean = true,
      isDoneInProgress: Boolean = false,
      onBackClick: () -> Unit = {},
      onTeleconsultationTypeSelected: (TeleconsultationType) -> Unit = {},
      onPatientTookMedicinesChange: (Boolean) -> Unit = {},
      onPatientConsentedChange: (Boolean) -> Unit = {},
      onDoneClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        TeleconsultRecordScreenView(
            title = "Anish Acharya, M, 47",
            teleconsultationType = teleconsultationType,
            patientTookMedicines = patientTookMedicines,
            patientConsented = patientConsented,
            isDoneInProgress = isDoneInProgress,
            onBackClick = onBackClick,
            onTeleconsultationTypeSelected = onTeleconsultationTypeSelected,
            onPatientTookMedicinesChange = onPatientTookMedicinesChange,
            onPatientConsentedChange = onPatientConsentedChange,
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
