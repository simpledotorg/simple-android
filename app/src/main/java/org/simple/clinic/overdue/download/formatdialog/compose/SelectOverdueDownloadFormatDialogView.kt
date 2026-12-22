package org.simple.clinic.overdue.download.formatdialog.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.overdue.download.OverdueListFileFormat
import org.simple.clinic.common.ui.components.TextButton
import androidx.compose.material.ButtonDefaults
import androidx.compose.foundation.layout.defaultMinSize

const val SELECT_OVERDUE_DOWNLOAD_FORMAT_TITLE_TEST_TAG = "SELECT_OVERDUE_DOWNLOAD_FORMAT_TITLE"
const val SELECT_OVERDUE_DOWNLOAD_FORMAT_PDF_TEST_TAG = "SELECT_OVERDUE_DOWNLOAD_FORMAT_PDF"
const val SELECT_OVERDUE_DOWNLOAD_FORMAT_CSV_TEST_TAG = "SELECT_OVERDUE_DOWNLOAD_FORMAT_CSV"
const val SELECT_OVERDUE_DOWNLOAD_FORMAT_PROGRESS_TEST_TAG = "SELECT_OVERDUE_DOWNLOAD_FORMAT_PROGRESS"
const val SELECT_OVERDUE_DOWNLOAD_FORMAT_CANCEL_TEST_TAG = "SELECT_OVERDUE_DOWNLOAD_FORMAT_CANCEL"
const val SELECT_OVERDUE_DOWNLOAD_FORMAT_POSITIVE_TEST_TAG = "SELECT_OVERDUE_DOWNLOAD_FORMAT_POSITIVE"

@Composable
fun SelectOverdueDownloadFormatDialogView(
    @StringRes titleRes: Int?,
    showTitle: Boolean,
    selectedFileFormat: OverdueListFileFormat?,
    showContent: Boolean,
    showProgress: Boolean,
    @StringRes positiveButtonLabelRes: Int?,
    showPositiveButton: Boolean,
    onFileFormatSelected: (OverdueListFileFormat) -> Unit,
    onCancelClick: () -> Unit,
    onPositiveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(
              start = dimensionResource(R.dimen.spacing_24),
              end = dimensionResource(R.dimen.spacing_24),
              top = dimensionResource(R.dimen.spacing_24),
              bottom = dimensionResource(R.dimen.spacing_8)
          )
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.fillMaxWidth()) {
        if (showTitle && titleRes != null) {
          Text(
              modifier = Modifier
                  .fillMaxWidth()
                  .testTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_TITLE_TEST_TAG),
              text = stringResource(titleRes),
              style = SimpleTheme.typography.material.h6,
              color = SimpleTheme.colors.material.onSurface
          )
        }

        if (showContent) {
          Column(
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(
                      top = dimensionResource(R.dimen.spacing_16),
                      bottom = dimensionResource(R.dimen.spacing_24)
                  )
                  .selectableGroup()
          ) {
            FileFormatRadioButton(
                modifier = Modifier.testTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_PDF_TEST_TAG),
                text = stringResource(R.string.select_overdue_download_format_dialog_radio_button_pdf),
                selected = selectedFileFormat == OverdueListFileFormat.PDF,
                onClick = { onFileFormatSelected(OverdueListFileFormat.PDF) }
            )
            FileFormatRadioButton(
                modifier = Modifier.testTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_CSV_TEST_TAG),
                text = stringResource(R.string.select_overdue_download_format_dialog_radio_button_spreadsheet),
                selected = selectedFileFormat == OverdueListFileFormat.CSV,
                onClick = { onFileFormatSelected(OverdueListFileFormat.CSV) }
            )
          }
        }
      }

      if (showProgress) {
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(dimensionResource(R.dimen.spacing_64))
                .testTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_PROGRESS_TEST_TAG)
        )
      }
    }

    Row(modifier = Modifier.align(Alignment.End)) {
      TextButton(
          modifier = Modifier
              .defaultMinSize(minHeight = ButtonDefaults.MinHeight)
              .testTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_CANCEL_TEST_TAG),
          onClick = onCancelClick
      ) {
        Text(
            text = stringResource(R.string.select_overdue_download_format_dialog_action_negative).uppercase(),
            color = SimpleTheme.colors.onSurface67
        )
      }

      if (showPositiveButton && positiveButtonLabelRes != null) {
        TextButton(
            modifier = Modifier
                .defaultMinSize(minHeight = ButtonDefaults.MinHeight)
                .padding(start = dimensionResource(R.dimen.spacing_8))
                .testTag(SELECT_OVERDUE_DOWNLOAD_FORMAT_POSITIVE_TEST_TAG),
            onClick = onPositiveClick
        ) {
          Text(text = stringResource(positiveButtonLabelRes).uppercase())
        }
      }
    }
  }
}

@Composable
private fun FileFormatRadioButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
          .padding(vertical = dimensionResource(R.dimen.spacing_8)),
      verticalAlignment = Alignment.CenterVertically
  ) {
    RadioButton(
        selected = selected,
        onClick = null,
        colors = RadioButtonDefaults.colors(selectedColor = colorResource(R.color.simple_light_blue_500))
    )
    Text(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_16)),
        text = text,
        style = SimpleTheme.typography.body0,
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

@Preview
@Composable
private fun SelectOverdueDownloadFormatDialogDownloadPreview() {
  SimpleTheme {
    Surface {
      SelectOverdueDownloadFormatDialogView(
          titleRes = R.string.select_overdue_download_format_dialog_title_download,
          showTitle = true,
          selectedFileFormat = OverdueListFileFormat.PDF,
          showContent = true,
          showProgress = false,
          positiveButtonLabelRes = R.string.select_overdue_download_format_dialog_action_positive_download,
          showPositiveButton = true,
          onFileFormatSelected = {},
          onCancelClick = {},
          onPositiveClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun SelectOverdueDownloadFormatDialogSharingInProgressPreview() {
  SimpleTheme {
    Surface {
      SelectOverdueDownloadFormatDialogView(
          titleRes = null,
          showTitle = false,
          selectedFileFormat = OverdueListFileFormat.CSV,
          showContent = false,
          showProgress = true,
          positiveButtonLabelRes = null,
          showPositiveButton = false,
          onFileFormatSelected = {},
          onCancelClick = {},
          onPositiveClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun SelectOverdueDownloadFormatDialogLongTextPreview() {
  SimpleTheme {
    Surface {
      SelectOverdueDownloadFormatDialogView(
          titleRes = R.string.select_overdue_download_format_dialog_title_share,
          showTitle = true,
          selectedFileFormat = OverdueListFileFormat.CSV,
          showContent = true,
          showProgress = false,
          positiveButtonLabelRes = R.string.select_overdue_download_format_dialog_action_positive_share,
          showPositiveButton = true,
          onFileFormatSelected = {},
          onCancelClick = {},
          onPositiveClick = {}
      )
    }
  }
}
