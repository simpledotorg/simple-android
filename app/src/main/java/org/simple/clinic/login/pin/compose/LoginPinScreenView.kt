package org.simple.clinic.login.pin.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.security.pin.compose.PinEntryCardContent

const val LOGIN_PIN_BACK_BUTTON_TEST_TAG = "LOGIN_PIN_BACK_BUTTON"
const val LOGIN_PIN_PHONE_NUMBER_TEST_TAG = "LOGIN_PIN_PHONE_NUMBER"

@Composable
fun LoginPinScreenView(
    phoneNumber: String,
    onBackClick: () -> Unit,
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
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .statusBarsPadding()
      ) {
        IconButton(
            modifier = Modifier
                .padding(4.dp)
                .testTag(LOGIN_PIN_BACK_BUTTON_TEST_TAG),
            onClick = onBackClick
        ) {
          Image(
              painter = painterResource(R.drawable.ic_arrow_back_24dp),
              contentDescription = stringResource(R.string.loginpin_go_back)
          )
        }

        Text(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .testTag(LOGIN_PIN_PHONE_NUMBER_TEST_TAG),
            text = phoneNumber,
            style = SimpleTheme.typography.material.h6,
            color = SimpleTheme.colors.material.onPrimary
        )
      }

      pinEntryCard(
          Modifier.padding(
              start = dimensionResource(R.dimen.spacing_24),
              top = dimensionResource(R.dimen.spacing_44),
              end = dimensionResource(R.dimen.spacing_24)
          )
      )
    }
  }
}

@Preview
@Composable
private fun LoginPinScreenViewPreview() {
  SimpleTheme {
    LoginPinScreenView(
        phoneNumber = "1234567890",
        onBackClick = {},
        pinEntryCard = { modifier ->
          PinEntryCardContent(
              modifier = modifier,
              pin = "",
              showProgress = false,
              showBruteForceLock = false,
              lockTimeRemaining = null,
              error = null,
              showForgotPinButton = false,
              keyboardRequests = 0,
              onPinChange = {},
              onDoneClick = {},
              onForgotPinClick = {}
          )
        }
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun LoginPinScreenViewLongTextPreview() {
  SimpleTheme {
    LoginPinScreenView(
        phoneNumber = "+880 1234 567 890 123 456 789",
        onBackClick = {},
        pinEntryCard = { modifier ->
          PinEntryCardContent(
              modifier = modifier,
              pin = "12",
              showProgress = false,
              showBruteForceLock = false,
              lockTimeRemaining = null,
              error = null,
              showForgotPinButton = false,
              keyboardRequests = 0,
              onPinChange = {},
              onDoneClick = {},
              onForgotPinClick = {}
          )
        }
    )
  }
}
