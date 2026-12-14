package org.simple.clinic.login.applock.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.security.pin.compose.PinEntryCardContent

const val APP_LOCK_FACILITY_NAME_TEST_TAG = "APP_LOCK_FACILITY_NAME"
const val APP_LOCK_FULL_NAME_TEST_TAG = "APP_LOCK_FULL_NAME"

@Composable
fun AppLockScreenView(
    facilityName: String,
    fullName: String,
    pinEntryCard: @Composable (Modifier) -> Unit
) {
  Box(modifier = Modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.spacing_192))
            .background(SimpleTheme.colors.toolbarPrimary)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
      AppLockHeader(
          facilityName = facilityName,
          fullName = fullName
      )

      pinEntryCard(
          Modifier.padding(
              start = dimensionResource(R.dimen.spacing_16),
              end = dimensionResource(R.dimen.spacing_16)
          )
      )
    }
  }
}

@Composable
private fun AppLockHeader(
    facilityName: String,
    fullName: String
) {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(
              start = dimensionResource(R.dimen.spacing_24),
              top = dimensionResource(R.dimen.spacing_4),
              end = dimensionResource(R.dimen.spacing_24),
              bottom = dimensionResource(R.dimen.spacing_16)
          )
  ) {
    Row(
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_24)
            )
            .padding(dimensionResource(R.dimen.spacing_8)),
        verticalAlignment = Alignment.CenterVertically
    ) {
      Image(
          painter = painterResource(R.drawable.ic_location_20dp),
          contentDescription = null
      )

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))

      Text(
          modifier = Modifier
              .weight(1f, fill = false)
              .testTag(APP_LOCK_FACILITY_NAME_TEST_TAG),
          text = facilityName,
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.onToolbarPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
      )
    }

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_16))
            .testTag(APP_LOCK_FULL_NAME_TEST_TAG),
        text = fullName,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.onToolbarPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
  }
}

@Preview
@Composable
private fun AppLockScreenViewPreview() {
  SimpleTheme {
    AppLockScreenView(
        facilityName = "PHC Obvious",
        fullName = "Anish Acharya",
        pinEntryCard = { modifier ->
          PinEntryCardContent(
              modifier = modifier,
              pin = "",
              showProgress = false,
              showBruteForceLock = false,
              lockTimeRemaining = null,
              error = null,
              showForgotPinButton = true,
              keyboardRequests = 0,
              onPinChange = {},
              onDoneClick = {},
              onForgotPinClick = {}
          )
        }
    )
  }
}

@Preview
@Composable
private fun AppLockScreenViewLongTextPreview() {
  SimpleTheme {
    AppLockScreenView(
        facilityName = "Community Health Centre Bhatinda Rural Primary Health Facility Block A",
        fullName = "Anish Acharya Venkata Subramanian Ramachandran",
        pinEntryCard = { modifier ->
          PinEntryCardContent(
              modifier = modifier,
              pin = "12",
              showProgress = false,
              showBruteForceLock = false,
              lockTimeRemaining = null,
              error = null,
              showForgotPinButton = true,
              keyboardRequests = 0,
              onPinChange = {},
              onDoneClick = {},
              onForgotPinClick = {}
          )
        }
    )
  }
}
