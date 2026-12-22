package org.simple.clinic.facility.alertchange.compose

import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import androidx.compose.foundation.layout.PaddingValues
import org.simple.clinic.common.ui.components.ConfirmationSheetContent

const val ALERT_FACILITY_CHANGE_CHANGE_TEST_TAG = "ALERT_FACILITY_CHANGE_CHANGE"
const val ALERT_FACILITY_CHANGE_YES_TEST_TAG = "ALERT_FACILITY_CHANGE_YES"

@Composable
fun AlertFacilityChangeSheetView(
    facilityName: String,
    onChangeClick: () -> Unit,
    onYesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  ConfirmationSheetContent(
      modifier = modifier,
      title = stringResource(R.string.alertfacilitychange_title),
      message = stringResource(R.string.alertfacilitychange_facility_name, facilityName),
      negativeButtonText = stringResource(R.string.alertfacilitychange_change_button),
      positiveButtonText = stringResource(R.string.alertfacilitychange_yes_button),
      onNegativeClick = onChangeClick,
      onPositiveClick = onYesClick,
      titlePadding = PaddingValues(
          top = dimensionResource(R.dimen.spacing_24),
          bottom = dimensionResource(R.dimen.spacing_4)
      ),
      negativeButtonTestTag = ALERT_FACILITY_CHANGE_CHANGE_TEST_TAG,
      positiveButtonTestTag = ALERT_FACILITY_CHANGE_YES_TEST_TAG
  )
}

@Preview
@Composable
private fun AlertFacilityChangeSheetViewPreview() {
  SimpleTheme {
    Surface {
      AlertFacilityChangeSheetView(
          facilityName = "PHC Obvious",
          onChangeClick = {},
          onYesClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun AlertFacilityChangeSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      AlertFacilityChangeSheetView(
          facilityName = "Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe",
          onChangeClick = {},
          onYesClick = {}
      )
    }
  }
}
