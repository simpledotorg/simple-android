package org.simple.clinic.facility.change.confirm.compose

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

const val CONFIRM_FACILITY_CHANGE_CANCEL_TEST_TAG = "CONFIRM_FACILITY_CHANGE_CANCEL"
const val CONFIRM_FACILITY_CHANGE_YES_TEST_TAG = "CONFIRM_FACILITY_CHANGE_YES"

@Composable
fun ConfirmFacilityChangeSheetView(
    facilityName: String,
    onCancelClick: () -> Unit,
    onYesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  ConfirmationSheetContent(
      modifier = modifier,
      title = stringResource(R.string.confirmfacilitychange_title),
      message = stringResource(R.string.confirmfacilitychange_facility_name, facilityName),
      negativeButtonText = stringResource(R.string.confirmfacilitychange_negative_button),
      positiveButtonText = stringResource(R.string.confirmfacilitychange_positive_button),
      onNegativeClick = onCancelClick,
      onPositiveClick = onYesClick,
      titlePadding = PaddingValues(
          top = dimensionResource(R.dimen.spacing_24),
          bottom = dimensionResource(R.dimen.spacing_4)
      ),
      negativeButtonTestTag = CONFIRM_FACILITY_CHANGE_CANCEL_TEST_TAG,
      positiveButtonTestTag = CONFIRM_FACILITY_CHANGE_YES_TEST_TAG
  )
}

@Preview
@Composable
private fun ConfirmFacilityChangeSheetViewPreview() {
  SimpleTheme {
    Surface {
      ConfirmFacilityChangeSheetView(
          facilityName = "PHC Obvious",
          onCancelClick = {},
          onYesClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun ConfirmFacilityChangeSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      ConfirmFacilityChangeSheetView(
          facilityName = "Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe",
          onCancelClick = {},
          onYesClick = {}
      )
    }
  }
}
