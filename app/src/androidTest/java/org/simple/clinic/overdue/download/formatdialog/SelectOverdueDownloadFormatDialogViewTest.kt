package org.simple.clinic.overdue.download.formatdialog

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.overdue.download.OverdueListFileFormat
import org.simple.clinic.overdue.download.formatdialog.compose.SELECT_OVERDUE_DOWNLOAD_FORMAT_CANCEL_TEST_TAG
import org.simple.clinic.overdue.download.formatdialog.compose.SELECT_OVERDUE_DOWNLOAD_FORMAT_CSV_TEST_TAG
import org.simple.clinic.overdue.download.formatdialog.compose.SELECT_OVERDUE_DOWNLOAD_FORMAT_PDF_TEST_TAG
import org.simple.clinic.overdue.download.formatdialog.compose.SELECT_OVERDUE_DOWNLOAD_FORMAT_POSITIVE_TEST_TAG
import org.simple.clinic.overdue.download.formatdialog.compose.SELECT_OVERDUE_DOWNLOAD_FORMAT_PROGRESS_TEST_TAG
import org.simple.clinic.overdue.download.formatdialog.compose.SELECT_OVERDUE_DOWNLOAD_FORMAT_TITLE_TEST_TAG
import org.simple.clinic.overdue.download.formatdialog.compose.SelectOverdueDownloadFormatDialogView

class SelectOverdueDownloadFormatDialogViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val selectedFileFormats = mutableListOf<OverdueListFileFormat>()
  private var cancelClicks = 0
  private var positiveClicks = 0

  @Test
  fun theDownloadTitleAndButtonShouldBeShown() {
    val title = composeRule.activity.getString(R.string.select_overdue_download_format_dialog_title_download)
    val positiveLabel = composeRule.activity.getString(R.string.select_overdue_download_format_dialog_action_positive_download)
    setContent()

    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_TITLE_TEST_TAG).assertTextEquals(title)
    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_POSITIVE_TEST_TAG).assertTextEquals(positiveLabel.uppercase())
  }

  @Test
  fun theSelectedFileFormatShouldBeChecked() {
    setContent(selectedFileFormat = OverdueListFileFormat.CSV)

    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_CSV_TEST_TAG).assertIsSelected()
  }

  @Test
  fun selectingAFileFormatShouldNotifyTheDialog() {
    setContent(selectedFileFormat = OverdueListFileFormat.PDF)

    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_CSV_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_PDF_TEST_TAG).performClick()

    assertThat(selectedFileFormats).containsExactly(OverdueListFileFormat.CSV, OverdueListFileFormat.PDF).inOrder()
  }

  @Test
  fun clickingOnTheButtonsShouldNotifyTheDialog() {
    setContent()

    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_CANCEL_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_POSITIVE_TEST_TAG).performClick()

    assertThat(cancelClicks).isEqualTo(1)
    assertThat(positiveClicks).isEqualTo(1)
  }

  @Test
  fun whenSharingIsInProgressThenOnlyTheProgressAndCancelButtonShouldBeShown() {
    setContent(
        showTitle = false,
        showContent = false,
        showProgress = true,
        showPositiveButton = false
    )

    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_CANCEL_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_TITLE_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_PDF_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_POSITIVE_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      selectedFileFormat: OverdueListFileFormat = OverdueListFileFormat.PDF,
      showTitle: Boolean = true,
      showContent: Boolean = true,
      showProgress: Boolean = false,
      showPositiveButton: Boolean = true,
  ) {
    composeRule.setContent {
      SimpleTheme {
        SelectOverdueDownloadFormatDialogView(
            titleRes = R.string.select_overdue_download_format_dialog_title_download,
            showTitle = showTitle,
            selectedFileFormat = selectedFileFormat,
            showContent = showContent,
            showProgress = showProgress,
            positiveButtonLabelRes = R.string.select_overdue_download_format_dialog_action_positive_download,
            showPositiveButton = showPositiveButton,
            onFileFormatSelected = { selectedFileFormats.add(it) },
            onCancelClick = { cancelClicks++ },
            onPositiveClick = { positiveClicks++ }
        )
      }
    }
  }
}
