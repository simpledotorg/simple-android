package org.simple.clinic.registration.confirmfacility.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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

const val CONFIRM_FACILITY_NAME_TEST_TAG = "CONFIRM_FACILITY_NAME"
const val CONFIRM_FACILITY_YES_TEST_TAG = "CONFIRM_FACILITY_YES"
const val CONFIRM_FACILITY_CANCEL_TEST_TAG = "CONFIRM_FACILITY_CANCEL"

@Composable
fun ConfirmFacilitySheetView(
    facilityName: String,
    onYesClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
  Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_24)),
        text = stringResource(R.string.registrationconfirmfacility_title),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = dimensionResource(R.dimen.spacing_32),
                bottom = dimensionResource(R.dimen.spacing_24)
            )
            .testTag(CONFIRM_FACILITY_NAME_TEST_TAG),
        text = facilityName,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h5,
        color = SimpleTheme.colors.material.onSurface
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_16)),
        verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedButton(
          modifier = Modifier
              .weight(1f)
              .testTag(CONFIRM_FACILITY_CANCEL_TEST_TAG),
          onClick = onCancelClick
      ) {
        Text(text = stringResource(R.string.registrationconfirmfacility_negative_button).uppercase())
      }

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

      FilledButton(
          modifier = Modifier
              .weight(1f)
              .testTag(CONFIRM_FACILITY_YES_TEST_TAG),
          onClick = onYesClick
      ) {
        Text(text = stringResource(R.string.registrationconfirmfacility_positive_button).uppercase())
      }
    }
  }
}

@Preview
@Composable
private fun ConfirmFacilitySheetViewPreview() {
  SimpleTheme {
    Surface {
      ConfirmFacilitySheetView(
          facilityName = "PHC Obvious",
          onYesClick = {},
          onCancelClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun ConfirmFacilitySheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      ConfirmFacilitySheetView(
          facilityName = "Community Health Centre Kalyan Sukha Upazila Health Complex, Satkhira Sadar",
          onYesClick = {},
          onCancelClick = {}
      )
    }
  }
}
