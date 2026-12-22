package org.simple.clinic.registration.confirmfacility.compose

import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.ConfirmationSheetContent

const val CONFIRM_FACILITY_NAME_TEST_TAG = "CONFIRM_FACILITY_NAME"
const val CONFIRM_FACILITY_YES_TEST_TAG = "CONFIRM_FACILITY_YES"
const val CONFIRM_FACILITY_CANCEL_TEST_TAG = "CONFIRM_FACILITY_CANCEL"

@Composable
fun ConfirmFacilitySheetView(
    facilityName: String,
    onYesClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
  ConfirmationSheetContent(
      title = stringResource(R.string.registrationconfirmfacility_title),
      message = facilityName,
      negativeButtonText = stringResource(R.string.registrationconfirmfacility_negative_button),
      positiveButtonText = stringResource(R.string.registrationconfirmfacility_positive_button),
      onNegativeClick = onCancelClick,
      onPositiveClick = onYesClick,
      messageTestTag = CONFIRM_FACILITY_NAME_TEST_TAG,
      negativeButtonTestTag = CONFIRM_FACILITY_CANCEL_TEST_TAG,
      positiveButtonTestTag = CONFIRM_FACILITY_YES_TEST_TAG
  )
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
