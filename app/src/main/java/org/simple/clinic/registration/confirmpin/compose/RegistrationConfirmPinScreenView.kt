package org.simple.clinic.registration.confirmpin.compose

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.compose.RegistrationPinLayout
import androidx.compose.foundation.text.KeyboardActions
import org.simple.clinic.common.ui.components.PinEntryField

const val CONFIRM_PIN_TEST_TAG = "REGISTRATION_CONFIRM_PIN"
const val CONFIRM_PIN_HINT_TEST_TAG = "REGISTRATION_CONFIRM_PIN_HINT"
const val CONFIRM_PIN_ERROR_TEST_TAG = "REGISTRATION_CONFIRM_PIN_ERROR"
const val CONFIRM_PIN_RESET_PIN_TEST_TAG = "REGISTRATION_CONFIRM_PIN_RESET_PIN"
const val CONFIRM_PIN_BACK_BUTTON_TEST_TAG = "REGISTRATION_CONFIRM_PIN_BACK"

@Composable
fun RegistrationConfirmPinScreenView(
    confirmPin: String,
    pinLength: Int,
    showPinMismatchError: Boolean,
    onConfirmPinChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onDoneClick: () -> Unit,
    onResetPinClick: () -> Unit,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
    keyboardController?.show()
  }

  RegistrationPinLayout(
      onBackClick = onBackClick,
      backButtonSize = 48.dp,
      logoTopPadding = dimensionResource(R.dimen.spacing_40),
      logoBottomPadding = dimensionResource(R.dimen.spacing_44),
      backButtonModifier = Modifier.testTag(CONFIRM_PIN_BACK_BUTTON_TEST_TAG)
  ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis = 200))
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_24),
                bottom = dimensionResource(R.dimen.spacing_12)
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
          text = stringResource(R.string.registrationconfirmpin_confirm_pin_label),
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.material.onSurface
      )

      PinEntryField(
          modifier = Modifier
              .padding(top = dimensionResource(R.dimen.spacing_8))
              .focusRequester(focusRequester)
              .testTag(CONFIRM_PIN_TEST_TAG),
          value = confirmPin,
          onValueChange = onConfirmPinChange,
          length = pinLength,
          keyboardActions = KeyboardActions(onDone = { onDoneClick() })
      )

      if (showPinMismatchError) {
        Text(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.spacing_8))
                .testTag(CONFIRM_PIN_ERROR_TEST_TAG),
            text = stringResource(R.string.registrationconfirmpin_error_pin_mismatch),
            style = SimpleTheme.typography.material.body2,
            color = SimpleTheme.colors.material.error
        )

        TextButton(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.spacing_12))
                .testTag(CONFIRM_PIN_RESET_PIN_TEST_TAG),
            onClick = onResetPinClick
        ) {
          Text(text = stringResource(R.string.registrationconfirmpin_reset_pin).uppercase())
        }
      } else {
        Text(
            modifier = Modifier
                .padding(
                    top = dimensionResource(R.dimen.spacing_8),
                    bottom = dimensionResource(R.dimen.spacing_16)
                )
                .testTag(CONFIRM_PIN_HINT_TEST_TAG),
            text = stringResource(R.string.registrationconfirmpin_hint),
            style = SimpleTheme.typography.material.body2,
            color = SimpleTheme.colors.onSurface67
        )
      }
    }
  }
}

@Preview
@Composable
private fun RegistrationConfirmPinScreenViewPreview() {
  SimpleTheme {
    RegistrationConfirmPinScreenView(
        confirmPin = "123",
        pinLength = 4,
        showPinMismatchError = false,
        onConfirmPinChange = {},
        onBackClick = {},
        onDoneClick = {},
        onResetPinClick = {}
    )
  }
}

@Preview
@Composable
private fun RegistrationConfirmPinScreenViewMismatchPreview() {
  SimpleTheme {
    RegistrationConfirmPinScreenView(
        confirmPin = "",
        pinLength = 4,
        showPinMismatchError = true,
        onConfirmPinChange = {},
        onBackClick = {},
        onDoneClick = {},
        onResetPinClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun RegistrationConfirmPinScreenViewLongTextPreview() {
  SimpleTheme {
    RegistrationConfirmPinScreenView(
        confirmPin = "",
        pinLength = 4,
        showPinMismatchError = true,
        onConfirmPinChange = {},
        onBackClick = {},
        onDoneClick = {},
        onResetPinClick = {}
    )
  }
}
