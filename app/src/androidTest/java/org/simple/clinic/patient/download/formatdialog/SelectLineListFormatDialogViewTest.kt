package org.simple.clinic.patient.download.formatdialog

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.download.PatientLineListFileFormat
import org.simple.clinic.patient.download.formatdialog.compose.SELECT_LINE_LIST_FORMAT_CANCEL_TEST_TAG
import org.simple.clinic.patient.download.formatdialog.compose.SELECT_LINE_LIST_FORMAT_CSV_TEST_TAG
import org.simple.clinic.patient.download.formatdialog.compose.SELECT_LINE_LIST_FORMAT_DOWNLOAD_TEST_TAG
import org.simple.clinic.patient.download.formatdialog.compose.SELECT_LINE_LIST_FORMAT_PDF_TEST_TAG
import org.simple.clinic.patient.download.formatdialog.compose.SelectLineListFormatDialogView

class SelectLineListFormatDialogViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val selectedFileFormats = mutableListOf<PatientLineListFileFormat>()
  private var cancelClicks = 0
  private var downloadClicks = 0

  @Test
  fun theTitleShouldBeShown() {
    val title = composeRule.activity.getString(R.string.select_patient_line_list_download_format_dialog_title_download)
    setContent()

    composeRule.onNodeWithText(title).assertIsDisplayed()
  }

  @Test
  fun theSelectedFileFormatShouldBeChecked() {
    setContent(selectedFileFormat = PatientLineListFileFormat.CSV)

    composeRule.onNodeWithTag(SELECT_LINE_LIST_FORMAT_CSV_TEST_TAG).assertIsSelected()
  }

  @Test
  fun selectingAFileFormatShouldNotifyTheDialog() {
    setContent(selectedFileFormat = PatientLineListFileFormat.PDF)

    composeRule.onNodeWithTag(SELECT_LINE_LIST_FORMAT_CSV_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SELECT_LINE_LIST_FORMAT_PDF_TEST_TAG).performClick()

    assertThat(selectedFileFormats).containsExactly(PatientLineListFileFormat.CSV, PatientLineListFileFormat.PDF).inOrder()
  }

  @Test
  fun clickingOnTheButtonsShouldNotifyTheDialog() {
    setContent()

    composeRule.onNodeWithTag(SELECT_LINE_LIST_FORMAT_CANCEL_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SELECT_LINE_LIST_FORMAT_DOWNLOAD_TEST_TAG).performClick()

    assertThat(cancelClicks).isEqualTo(1)
    assertThat(downloadClicks).isEqualTo(1)
  }

  private fun setContent(selectedFileFormat: PatientLineListFileFormat = PatientLineListFileFormat.PDF) {
    composeRule.setContent {
      SimpleTheme {
        SelectLineListFormatDialogView(
            selectedFileFormat = selectedFileFormat,
            onFileFormatSelected = { selectedFileFormats.add(it) },
            onCancelClick = { cancelClicks++ },
            onDownloadClick = { downloadClicks++ }
        )
      }
    }
  }
}
