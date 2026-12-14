package org.simple.clinic.facility.change.confirm.compose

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

const val CONFIRM_FACILITY_CHANGE_CANCEL_TEST_TAG = "CONFIRM_FACILITY_CHANGE_CANCEL"
const val CONFIRM_FACILITY_CHANGE_YES_TEST_TAG = "CONFIRM_FACILITY_CHANGE_YES"

@Composable
fun ConfirmFacilityChangeSheetContent(
    facilityName: String,
    onCancelClick: () -> Unit,
    onYesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = dimensionResource(R.dimen.spacing_24),
                bottom = dimensionResource(R.dimen.spacing_4)
            ),
        text = stringResource(R.string.confirmfacilitychange_title),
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
            ),
        text = stringResource(R.string.confirmfacilitychange_facility_name, facilityName),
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
              .testTag(CONFIRM_FACILITY_CHANGE_CANCEL_TEST_TAG),
          onClick = onCancelClick
      ) {
        Text(
            text = stringResource(R.string.confirmfacilitychange_negative_button).uppercase(),
            textAlign = TextAlign.Center
        )
      }

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

      FilledButton(
          modifier = Modifier
              .weight(1f)
              .testTag(CONFIRM_FACILITY_CHANGE_YES_TEST_TAG),
          onClick = onYesClick
      ) {
        Text(
            text = stringResource(R.string.confirmfacilitychange_positive_button).uppercase(),
            textAlign = TextAlign.Center
        )
      }
    }
  }
}

@Preview
@Composable
private fun ConfirmFacilityChangeSheetContentPreview() {
  SimpleTheme {
    Surface {
      ConfirmFacilityChangeSheetContent(
          facilityName = "PHC Obvious",
          onCancelClick = {},
          onYesClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun ConfirmFacilityChangeSheetContentLongTextPreview() {
  SimpleTheme {
    Surface {
      ConfirmFacilityChangeSheetContent(
          facilityName = "Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe",
          onCancelClick = {},
          onYesClick = {}
      )
    }
  }
}
