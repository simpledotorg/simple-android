package org.simple.clinic.scanid.scannedqrcode.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleInverseTheme
import org.simple.clinic.common.ui.theme.SimpleTheme

const val SCANNED_QR_CODE_IDENTIFIER_TEST_TAG = "SCANNED_QR_CODE_IDENTIFIER"
const val SCANNED_QR_CODE_REGISTER_NEW_PATIENT_TEST_TAG = "SCANNED_QR_CODE_REGISTER_NEW_PATIENT"
const val SCANNED_QR_CODE_ADD_TO_EXISTING_PATIENT_TEST_TAG = "SCANNED_QR_CODE_ADD_TO_EXISTING_PATIENT"

@Composable
fun ScannedQrCodeSheetView(
    identifierText: String,
    onRegisterNewPatientClick: () -> Unit,
    onAddToExistingPatientClick: () -> Unit,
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
            .padding(vertical = dimensionResource(R.dimen.spacing_16))
            .testTag(SCANNED_QR_CODE_IDENTIFIER_TEST_TAG),
        text = identifierText,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    FilledButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.spacing_16))
            .testTag(SCANNED_QR_CODE_REGISTER_NEW_PATIENT_TEST_TAG),
        icon = {
          Icon(
              painter = painterResource(R.drawable.ic_person_add_24px),
              contentDescription = null
          )
        },
        onClick = onRegisterNewPatientClick
    ) {
      Text(
          text = stringResource(R.string.sheet_bp_passport_register_new_patient).uppercase(),
          textAlign = TextAlign.Center
      )
    }

    SimpleInverseTheme {
      FilledButton(
          modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = dimensionResource(R.dimen.spacing_16))
              .testTag(SCANNED_QR_CODE_ADD_TO_EXISTING_PATIENT_TEST_TAG),
          onClick = onAddToExistingPatientClick
      ) {
        Text(
            text = stringResource(R.string.sheet_bp_passport_add_to_existing_patient).uppercase(),
            textAlign = TextAlign.Center
        )
      }
    }
  }
}

@Preview
@Composable
private fun ScannedQrCodeSheetViewPreview() {
  SimpleTheme {
    Surface {
      ScannedQrCodeSheetView(
          identifierText = stringResource(R.string.sheet_bp_passport_number, "123 4567"),
          onRegisterNewPatientClick = {},
          onAddToExistingPatientClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun ScannedQrCodeSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      ScannedQrCodeSheetView(
          identifierText = "Bangladesh national shared health record identifier 1234 5678 9012 3456 7890",
          onRegisterNewPatientClick = {},
          onAddToExistingPatientClick = {}
      )
    }
  }
}
