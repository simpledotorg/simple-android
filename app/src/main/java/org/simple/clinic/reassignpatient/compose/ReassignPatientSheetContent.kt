package org.simple.clinic.reassignpatient.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Divider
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

const val REASSIGN_PATIENT_FACILITY_NAME_TEST_TAG = "REASSIGN_PATIENT_FACILITY_NAME"
const val REASSIGN_PATIENT_NOT_NOW_TEST_TAG = "REASSIGN_PATIENT_NOT_NOW"
const val REASSIGN_PATIENT_CHANGE_TEST_TAG = "REASSIGN_PATIENT_CHANGE"

@Composable
fun ReassignPatientSheetContent(
    assignedFacilityName: String,
    onNotNowClick: () -> Unit,
    onChangeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(horizontal = dimensionResource(R.dimen.spacing_16))
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_32)),
        text = stringResource(R.string.reassign_patient_title),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_8)),
        text = stringResource(R.string.reassign_patient_description),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )

    Divider(
        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_16)),
        color = SimpleTheme.colors.onSurface11
    )

    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(R.string.assigned_facility_view_title),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.onSurface67
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_4))
            .testTag(REASSIGN_PATIENT_FACILITY_NAME_TEST_TAG),
        text = assignedFacilityName,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.body0Medium,
        color = SimpleTheme.colors.material.onSurface
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = dimensionResource(R.dimen.spacing_24),
                bottom = dimensionResource(R.dimen.spacing_16)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedButton(
          modifier = Modifier
              .weight(1f)
              .testTag(REASSIGN_PATIENT_NOT_NOW_TEST_TAG),
          onClick = onNotNowClick
      ) {
        Text(
            text = stringResource(R.string.scheduleappointment_not_now).uppercase(),
            textAlign = TextAlign.Center
        )
      }

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

      FilledButton(
          modifier = Modifier
              .weight(1f)
              .testTag(REASSIGN_PATIENT_CHANGE_TEST_TAG),
          onClick = onChangeClick
      ) {
        Text(
            text = stringResource(R.string.change_patient_facility).uppercase(),
            textAlign = TextAlign.Center
        )
      }
    }
  }
}

@Preview
@Composable
private fun ReassignPatientSheetContentPreview() {
  SimpleTheme {
    Surface {
      ReassignPatientSheetContent(
          assignedFacilityName = "UHC Bandaragama",
          onNotNowClick = {},
          onChangeClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun ReassignPatientSheetContentLongTextPreview() {
  SimpleTheme {
    Surface {
      ReassignPatientSheetContent(
          assignedFacilityName = "Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe",
          onNotNowClick = {},
          onChangeClick = {}
      )
    }
  }
}
