package org.simple.clinic.reassignpatient.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.TwoButtonRow

private val viewLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Top,
    trim = LineHeightStyle.Trim.LastLineBottom
)

private fun TextStyle.withViewLineHeight() = copy(
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = viewLineHeightStyle
)

const val REASSIGN_PATIENT_FACILITY_NAME_TEST_TAG = "REASSIGN_PATIENT_FACILITY_NAME"
const val REASSIGN_PATIENT_NOT_NOW_TEST_TAG = "REASSIGN_PATIENT_NOT_NOW"
const val REASSIGN_PATIENT_CHANGE_TEST_TAG = "REASSIGN_PATIENT_CHANGE"

@Composable
fun ReassignPatientSheetView(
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
        style = SimpleTheme.typography.material.h6.withViewLineHeight(),
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_8)),
        text = stringResource(R.string.reassign_patient_description),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.body1.withViewLineHeight(),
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
        style = SimpleTheme.typography.material.body1.withViewLineHeight(),
        color = SimpleTheme.colors.onSurface67
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_4))
            .testTag(REASSIGN_PATIENT_FACILITY_NAME_TEST_TAG),
        text = assignedFacilityName,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.body0Medium.withViewLineHeight(),
        color = SimpleTheme.colors.material.onSurface
    )

    TwoButtonRow(
        modifier = Modifier
            .padding(
                top = dimensionResource(R.dimen.spacing_24),
                bottom = dimensionResource(R.dimen.spacing_16)
            ),
        negativeButton = {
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
        },
        positiveButton = {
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
    )
  }
}

@Preview
@Composable
private fun ReassignPatientSheetViewPreview() {
  SimpleTheme {
    Surface {
      ReassignPatientSheetView(
          assignedFacilityName = "UHC Bandaragama",
          onNotNowClick = {},
          onChangeClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun ReassignPatientSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      ReassignPatientSheetView(
          assignedFacilityName = "Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe",
          onNotNowClick = {},
          onChangeClick = {}
      )
    }
  }
}

@Preview(locale = "bn")
@Composable
private fun ReassignPatientSheetViewBanglaPreview() {
  SimpleTheme {
    Surface {
      ReassignPatientSheetView(
          assignedFacilityName = "কমিউনিটি হেলথ সেন্টার কল্যাণ সুখা ধনৌলা বার্নালা জেলা হাসপাতাল",
          onNotNowClick = {},
          onChangeClick = {}
      )
    }
  }
}
