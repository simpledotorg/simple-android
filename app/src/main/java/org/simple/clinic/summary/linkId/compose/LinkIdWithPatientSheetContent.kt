package org.simple.clinic.summary.linkId.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.theme.SimpleTheme

const val LINK_ID_PATIENT_NAME_TEST_TAG = "LINK_ID_PATIENT_NAME"
const val LINK_ID_CANCEL_TEST_TAG = "LINK_ID_CANCEL"
const val LINK_ID_ADD_TEST_TAG = "LINK_ID_ADD"
const val LINK_ID_ADD_PROGRESS_TEST_TAG = "LINK_ID_ADD_PROGRESS"

@Composable
fun LinkIdWithPatientSheetContent(
    patientName: String?,
    isAddInProgress: Boolean,
    onCancelClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(dimensionResource(R.dimen.spacing_16))
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                top = dimensionResource(R.dimen.spacing_8),
                end = dimensionResource(R.dimen.spacing_16)
            ),
        text = stringResource(R.string.linkidwithpatient_text),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_16)
            )
            .testTag(LINK_ID_PATIENT_NAME_TEST_TAG),
        text = if (patientName != null) stringResource(R.string.linkidwithpatient_patient_text, patientName) else "",
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_32)),
        verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedButton(
          modifier = Modifier
              .weight(1f)
              .testTag(LINK_ID_CANCEL_TEST_TAG),
          onClick = onCancelClick
      ) {
        Text(
            text = stringResource(R.string.linkidwithpatient_button_back).uppercase(),
            textAlign = TextAlign.Center
        )
      }

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

      FilledButton(
          modifier = Modifier
              .weight(1f)
              .testTag(LINK_ID_ADD_TEST_TAG),
          onClick = {
            if (!isAddInProgress) onAddClick()
          }
      ) {
        if (isAddInProgress) {
          CircularProgressIndicator(
              modifier = Modifier
                  .size(dimensionResource(R.dimen.spacing_24))
                  .testTag(LINK_ID_ADD_PROGRESS_TEST_TAG),
              color = SimpleTheme.colors.material.onPrimary
          )
        } else {
          Text(
              text = stringResource(R.string.linkidwithpatient_button_yes).uppercase(),
              textAlign = TextAlign.Center
          )
        }
      }
    }
  }
}

@Preview
@Composable
private fun LinkIdWithPatientSheetContentPreview() {
  SimpleTheme {
    Surface {
      LinkIdWithPatientSheetContent(
          patientName = "Anish Acharya",
          isAddInProgress = false,
          onCancelClick = {},
          onAddClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun LinkIdWithPatientSheetContentInProgressPreview() {
  SimpleTheme {
    Surface {
      LinkIdWithPatientSheetContent(
          patientName = "Anish Acharya",
          isAddInProgress = true,
          onCancelClick = {},
          onAddClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun LinkIdWithPatientSheetContentLongTextPreview() {
  SimpleTheme {
    Surface {
      LinkIdWithPatientSheetContent(
          patientName = "Venkata Narasimha Raju Vari Peta Lakshmi Ananthapadmanabhan",
          isAddInProgress = false,
          onCancelClick = {},
          onAddClick = {}
      )
    }
  }
}
