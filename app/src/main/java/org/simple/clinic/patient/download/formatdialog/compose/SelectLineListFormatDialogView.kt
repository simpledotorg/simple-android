package org.simple.clinic.patient.download.formatdialog.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import org.simple.clinic.patient.download.PatientLineListFileFormat
import org.simple.clinic.common.ui.components.TextButton
import androidx.compose.material.ButtonDefaults
import androidx.compose.foundation.layout.defaultMinSize

const val SELECT_LINE_LIST_FORMAT_PDF_TEST_TAG = "SELECT_LINE_LIST_FORMAT_PDF"
const val SELECT_LINE_LIST_FORMAT_CSV_TEST_TAG = "SELECT_LINE_LIST_FORMAT_CSV"
const val SELECT_LINE_LIST_FORMAT_CANCEL_TEST_TAG = "SELECT_LINE_LIST_FORMAT_CANCEL"
const val SELECT_LINE_LIST_FORMAT_DOWNLOAD_TEST_TAG = "SELECT_LINE_LIST_FORMAT_DOWNLOAD"

@Composable
fun SelectLineListFormatDialogView(
    selectedFileFormat: PatientLineListFileFormat?,
    onFileFormatSelected: (PatientLineListFileFormat) -> Unit,
    onCancelClick: () -> Unit,
    onDownloadClick: () -> Unit,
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
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(R.string.select_patient_line_list_download_format_dialog_title_download),
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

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
          modifier = Modifier.testTag(SELECT_LINE_LIST_FORMAT_PDF_TEST_TAG),
          text = stringResource(R.string.select_patient_line_list_download_format_dialog_radio_button_pdf),
          selected = selectedFileFormat == PatientLineListFileFormat.PDF,
          onClick = { onFileFormatSelected(PatientLineListFileFormat.PDF) }
      )
      FileFormatRadioButton(
          modifier = Modifier.testTag(SELECT_LINE_LIST_FORMAT_CSV_TEST_TAG),
          text = stringResource(R.string.select_patient_line_list_download_format_dialog_radio_button_spreadsheet),
          selected = selectedFileFormat == PatientLineListFileFormat.CSV,
          onClick = { onFileFormatSelected(PatientLineListFileFormat.CSV) }
      )
    }

    Row(modifier = Modifier.align(Alignment.End)) {
      TextButton(
          modifier = Modifier
              .defaultMinSize(minHeight = ButtonDefaults.MinHeight)
              .testTag(SELECT_LINE_LIST_FORMAT_CANCEL_TEST_TAG),
          onClick = onCancelClick
      ) {
        Text(
            text = stringResource(R.string.select_patient_line_list_download_format_dialog_action_negative).uppercase(),
            color = SimpleTheme.colors.onSurface67
        )
      }

      TextButton(
          modifier = Modifier
              .defaultMinSize(minHeight = ButtonDefaults.MinHeight)
              .padding(start = dimensionResource(R.dimen.spacing_8))
              .testTag(SELECT_LINE_LIST_FORMAT_DOWNLOAD_TEST_TAG),
          onClick = onDownloadClick
      ) {
        Text(text = stringResource(R.string.select_patient_line_list_download_format_dialog_action_positive).uppercase())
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
private fun SelectLineListFormatDialogViewPreview() {
  SimpleTheme {
    Surface {
      SelectLineListFormatDialogView(
          selectedFileFormat = PatientLineListFileFormat.PDF,
          onFileFormatSelected = {},
          onCancelClick = {},
          onDownloadClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun SelectLineListFormatDialogViewLongTextPreview() {
  SimpleTheme {
    Surface {
      SelectLineListFormatDialogView(
          selectedFileFormat = PatientLineListFileFormat.CSV,
          onFileFormatSelected = {},
          onCancelClick = {},
          onDownloadClick = {}
      )
    }
  }
}
