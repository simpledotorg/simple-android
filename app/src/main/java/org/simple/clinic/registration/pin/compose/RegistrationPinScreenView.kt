package org.simple.clinic.registration.pin.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.compose.RegistrationPinLayout
import androidx.compose.foundation.text.KeyboardActions
import org.simple.clinic.common.ui.components.PinEntryField

const val PIN_TEST_TAG = "REGISTRATION_PIN"
const val PIN_HINT_TEST_TAG = "REGISTRATION_PIN_HINT"
const val PIN_ERROR_TEST_TAG = "REGISTRATION_PIN_ERROR"
const val PIN_BACK_BUTTON_TEST_TAG = "REGISTRATION_PIN_BACK"

@Composable
fun RegistrationPinScreenView(
    pin: String,
    pinLength: Int,
    errorMessage: String?,
    onPinChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onDoneClick: () -> Unit,
) {
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
  }

  RegistrationPinLayout(
      onBackClick = onBackClick,
      backButtonSize = 56.dp,
      logoTopPadding = dimensionResource(R.dimen.spacing_44),
      logoBottomPadding = dimensionResource(R.dimen.spacing_40),
      backButtonModifier = Modifier.testTag(PIN_BACK_BUTTON_TEST_TAG)
  ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_24)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
          text = stringResource(R.string.registrationpin_pin_label),
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.material.onSurface
      )

      PinEntryField(
          modifier = Modifier
              .padding(top = dimensionResource(R.dimen.spacing_24))
              .focusRequester(focusRequester)
              .testTag(PIN_TEST_TAG),
          value = pin,
          onValueChange = onPinChange,
          length = pinLength,
          keyboardActions = KeyboardActions(onDone = { onDoneClick() })
      )

      if (errorMessage == null) {
        Text(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.spacing_16))
                .testTag(PIN_HINT_TEST_TAG),
            text = stringResource(R.string.registrationpin_pin_hint),
            style = SimpleTheme.typography.material.body2,
            color = SimpleTheme.colors.onSurface67
        )
      } else {
        Text(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.spacing_8))
                .testTag(PIN_ERROR_TEST_TAG),
            text = errorMessage,
            style = SimpleTheme.typography.material.body2,
            color = SimpleTheme.colors.material.error
        )
      }
    }
  }
}

@Preview
@Composable
private fun RegistrationPinScreenViewPreview() {
  SimpleTheme {
    RegistrationPinScreenView(
        pin = "12",
        pinLength = 4,
        errorMessage = null,
        onPinChange = {},
        onBackClick = {},
        onDoneClick = {}
    )
  }
}

@Preview
@Composable
private fun RegistrationPinScreenViewLongErrorPreview() {
  SimpleTheme {
    RegistrationPinScreenView(
        pin = "1",
        pinLength = 4,
        errorMessage = "A really long error message to test wrapping when the translated text does not fit on a single line of the card.",
        onPinChange = {},
        onBackClick = {},
        onDoneClick = {}
    )
  }
}
