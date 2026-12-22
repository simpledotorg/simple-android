package org.simple.clinic.forgotpin.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import org.simple.clinic.common.ui.components.KeyboardRequestEffect
import org.simple.clinic.common.ui.components.PinEntryField
import org.simple.clinic.common.ui.components.CardOverToolbarBand
import org.simple.clinic.common.ui.components.FacilityNameLabel

internal const val FORGOT_PIN_LENGTH = 4

const val CREATE_PIN_TEST_TAG = "FORGOT_PIN_CREATE_PIN"
const val CREATE_PIN_ERROR_TEST_TAG = "FORGOT_PIN_CREATE_PIN_ERROR"

@Composable
fun ForgotPinCreateNewPinScreenView(
    userName: String,
    facilityName: String,
    pin: String,
    showInvalidPinError: Boolean,
    requestKeyboard: Boolean,
    onKeyboardRequested: () -> Unit,
    onPinChange: (String) -> Unit,
    onPinSubmit: () -> Unit
) {
  Column(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SimpleTheme.colors.toolbarPrimary)
            .statusBarsPadding()
            .padding(
                horizontal = dimensionResource(R.dimen.spacing_24),
                vertical = dimensionResource(R.dimen.spacing_16)
            )
    ) {
      FacilityNameLabel(
          modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .padding(horizontal = dimensionResource(R.dimen.spacing_24)),
          facilityName = facilityName
      )
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(top = dimensionResource(R.dimen.spacing_24)),
          text = userName,
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.onToolbarPrimary,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
      )
    }

    CardOverToolbarBand {
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .padding(dimensionResource(R.dimen.spacing_24)),
          horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
            text = stringResource(R.string.forgotpin_create_new_pin),
            style = SimpleTheme.typography.material.h6,
            color = SimpleTheme.colors.material.onSurface
        )
        val pinFocusRequester = remember { FocusRequester() }
        KeyboardRequestEffect(
            requestKeyboard = requestKeyboard,
            focusRequester = pinFocusRequester,
            onKeyboardRequested = onKeyboardRequested
        )
        PinEntryField(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.spacing_24))
                .focusRequester(pinFocusRequester)
                .testTag(CREATE_PIN_TEST_TAG),
            value = pin,
            onValueChange = onPinChange,
            length = FORGOT_PIN_LENGTH,
            keyboardActions = KeyboardActions(onDone = { onPinSubmit() })
        )
        AnimatedVisibility(visible = showInvalidPinError) {
          Text(
              modifier = Modifier
                  .padding(top = dimensionResource(R.dimen.spacing_8))
                  .testTag(CREATE_PIN_ERROR_TEST_TAG),
              text = stringResource(R.string.forgotpin_create_new_pin_invalid_pin),
              style = SimpleTheme.typography.material.body2,
              color = SimpleTheme.colors.material.error,
              textAlign = TextAlign.Center
          )
        }
      }
    }
  }
}

@Preview
@Composable
private fun ForgotPinCreateNewPinScreenViewPreview() {
  SimpleTheme {
    ForgotPinCreateNewPinScreenView(
        userName = "Anish Acharya",
        facilityName = "CHC Bucho",
        pin = "12",
        showInvalidPinError = false,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onPinChange = {},
        onPinSubmit = {}
    )
  }
}

@Preview
@Composable
private fun ForgotPinCreateNewPinScreenViewErrorPreview() {
  SimpleTheme {
    ForgotPinCreateNewPinScreenView(
        userName = "Anish Acharya",
        facilityName = "CHC Bucho",
        pin = "",
        showInvalidPinError = true,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onPinChange = {},
        onPinSubmit = {}
    )
  }
}

@Preview
@Composable
private fun ForgotPinCreateNewPinScreenViewLongTextPreview() {
  SimpleTheme {
    ForgotPinCreateNewPinScreenView(
        userName = "Anish Acharya Venkata Subramanian Ramachandran Krishnamurthy",
        facilityName = "Community Health Centre Bucho Kalan, a really long facility name that does not fit",
        pin = "1234",
        showInvalidPinError = true,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onPinChange = {},
        onPinSubmit = {}
    )
  }
}
