package org.simple.clinic.forgotpin.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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

const val CONFIRM_PIN_TEST_TAG = "FORGOT_PIN_CONFIRM_PIN"
const val CONFIRM_PIN_BACK_TEST_TAG = "FORGOT_PIN_CONFIRM_PIN_BACK"
const val CONFIRM_PIN_PROGRESS_TEST_TAG = "FORGOT_PIN_CONFIRM_PIN_PROGRESS"

@Composable
fun ForgotPinConfirmPinScreenView(
    userName: String,
    facilityName: String,
    pin: String,
    @StringRes errorMessage: Int?,
    showProgress: Boolean,
    requestKeyboard: Boolean,
    onKeyboardRequested: () -> Unit,
    onBackClick: () -> Unit,
    onPinChange: (String) -> Unit,
    onPinSubmit: () -> Unit
) {
  Column(modifier = Modifier.fillMaxSize()) {
    ConfirmPinHeader(
        userName = userName,
        facilityName = facilityName,
        onBackClick = onBackClick
    )

    CardOverToolbarBand {
      Box(contentAlignment = Alignment.Center) {
        val pinEntryModifier = if (showProgress) {
          Modifier
              .alpha(0f)
              .clearAndSetSemantics {}
        } else {
          Modifier
        }

        Column(
            modifier = pinEntryModifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_24)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
              text = stringResource(R.string.forgotpin_confirm_pin),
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
                  .testTag(CONFIRM_PIN_TEST_TAG),
              value = pin,
              onValueChange = onPinChange,
              length = FORGOT_PIN_LENGTH,
              enabled = !showProgress,
              keyboardActions = KeyboardActions(onDone = { onPinSubmit() })
          )
          if (errorMessage != null) {
            Text(
                modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)),
                text = stringResource(errorMessage),
                style = SimpleTheme.typography.material.body2,
                color = SimpleTheme.colors.material.error,
                textAlign = TextAlign.Center
            )
          } else {
            Text(
                modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)),
                text = stringResource(R.string.forgotpin_confirm_pin_message),
                style = SimpleTheme.typography.material.body2,
                color = SimpleTheme.colors.onSurface67,
                textAlign = TextAlign.Center
            )
          }
        }

        if (showProgress) {
          CircularProgressIndicator(modifier = Modifier.testTag(CONFIRM_PIN_PROGRESS_TEST_TAG))
        }
      }
    }
  }
}

@Composable
private fun ConfirmPinHeader(
    userName: String,
    facilityName: String,
    onBackClick: () -> Unit
) {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .background(SimpleTheme.colors.toolbarPrimary)
          .statusBarsPadding()
          .padding(
              top = dimensionResource(R.dimen.spacing_4),
              bottom = dimensionResource(R.dimen.spacing_16)
          )
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      IconButton(
          modifier = Modifier.testTag(CONFIRM_PIN_BACK_TEST_TAG),
          onClick = onBackClick
      ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back_24dp),
            contentDescription = null,
            tint = Color.Unspecified
        )
      }

      val facilityNameHorizontalMargins = dimensionResource(R.dimen.spacing_96) + dimensionResource(R.dimen.spacing_24)
      FacilityNameLabel(
          modifier = Modifier
              .align(Alignment.TopCenter)
              .padding(top = dimensionResource(R.dimen.spacing_8))
              .widthIn(max = (maxWidth - facilityNameHorizontalMargins).coerceAtLeast(0.dp)),
          facilityName = facilityName
      )
    }

    Text(
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .padding(top = dimensionResource(R.dimen.spacing_32)),
        text = userName,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.onToolbarPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
  }
}

@Preview
@Composable
private fun ForgotPinConfirmPinScreenViewPreview() {
  SimpleTheme {
    ForgotPinConfirmPinScreenView(
        userName = "Anish Acharya",
        facilityName = "CHC Bucho",
        pin = "12",
        errorMessage = null,
        showProgress = false,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onBackClick = {},
        onPinChange = {},
        onPinSubmit = {}
    )
  }
}

@Preview
@Composable
private fun ForgotPinConfirmPinScreenViewProgressPreview() {
  SimpleTheme {
    ForgotPinConfirmPinScreenView(
        userName = "Anish Acharya",
        facilityName = "CHC Bucho",
        pin = "1234",
        errorMessage = null,
        showProgress = true,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onBackClick = {},
        onPinChange = {},
        onPinSubmit = {}
    )
  }
}

@Preview
@Composable
private fun ForgotPinConfirmPinScreenViewLongTextPreview() {
  SimpleTheme {
    ForgotPinConfirmPinScreenView(
        userName = "Anish Acharya Venkata Subramanian Ramachandran Krishnamurthy",
        facilityName = "Community Health Centre Bucho Kalan, a really long facility name that does not fit",
        pin = "1234",
        errorMessage = R.string.api_unexpected_error,
        showProgress = false,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onBackClick = {},
        onPinChange = {},
        onPinSubmit = {}
    )
  }
}
