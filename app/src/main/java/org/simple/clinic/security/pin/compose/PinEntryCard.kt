package org.simple.clinic.security.pin.compose

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.spotify.mobius.Connection
import com.spotify.mobius.android.MobiusAndroid
import com.spotify.mobius.rx2.RxMobius
import io.reactivex.rxkotlin.ofType
import kotlinx.coroutines.delay
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.components.PinEntryField
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.security.pin.PinEntryEffect
import org.simple.clinic.security.pin.PinEntryEffectHandler
import org.simple.clinic.security.pin.PinEntryEvent
import org.simple.clinic.security.pin.PinEntryInit
import org.simple.clinic.security.pin.PinEntryModel
import org.simple.clinic.security.pin.PinEntryUi
import org.simple.clinic.security.pin.PinEntryUiRenderer
import org.simple.clinic.security.pin.PinEntryUpdate
import org.simple.clinic.security.pin.PinTextChanged
import org.simple.clinic.security.pin.verification.PinVerificationMethod
import org.simple.clinic.util.UtcClock
import java.time.Duration
import java.time.Instant
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

const val PIN_ENTRY_PIN_FIELD_TEST_TAG = "PIN_ENTRY_PIN_FIELD"
const val PIN_ENTRY_ERROR_TEST_TAG = "PIN_ENTRY_ERROR"
const val PIN_ENTRY_FORGOT_PIN_TEST_TAG = "PIN_ENTRY_FORGOT_PIN"
const val PIN_ENTRY_BRUTE_FORCE_LOCK_TEST_TAG = "PIN_ENTRY_BRUTE_FORCE_LOCK"
const val PIN_ENTRY_PROGRESS_TEST_TAG = "PIN_ENTRY_PROGRESS"

private const val PIN_LENGTH = 4
private const val MILLIS_IN_SECOND = 1000L

@Composable
fun PinEntryCard(
    effectHandlerFactory: PinEntryEffectHandler.Factory,
    pinVerificationMethod: PinVerificationMethod,
    clock: UtcClock,
    showForgotPinButton: Boolean,
    onForgotPinClick: () -> Unit,
    onPinAuthenticated: (Any?) -> Unit,
    modifier: Modifier = Modifier
) {
  var model by rememberSaveable { mutableStateOf(PinEntryModel.default()) }
  val state = remember { PinEntryCardState(initialPin = model.enteredPin) }
  val currentOnPinAuthenticated by rememberUpdatedState(onPinAuthenticated)

  DisposableEffect(state, effectHandlerFactory, pinVerificationMethod) {
    state.onPinVerified = { data -> currentOnPinAuthenticated(data) }

    val uiRenderer = PinEntryUiRenderer(state)
    val loop = RxMobius.loop(
        PinEntryUpdate(submitPinAtLength = PIN_LENGTH),
        effectHandlerFactory.create(
            uiActions = state,
            pinVerificationMethod = pinVerificationMethod
        ).build()
    )
    val controller = MobiusAndroid.controller<PinEntryModel, PinEntryEvent, PinEntryEffect>(loop, model, PinEntryInit())

    controller.connect { output ->
      val eventsDisposable = state.events
          .startWith(PinTextChanged(state.pin))
          .compose(ReportAnalyticsEvents())
          .ofType<PinEntryEvent>()
          .subscribe(output::accept)

      object : Connection<PinEntryModel> {
        override fun accept(value: PinEntryModel) {
          model = value
          uiRenderer.render(value)
        }

        override fun dispose() {
          eventsDisposable.dispose()
        }
      }
    }
    controller.start()

    onDispose {
      if (controller.isRunning) {
        controller.stop()
      }
      controller.disconnect()
    }
  }

  val lockUntil = (state.mode as? PinEntryUi.Mode.BruteForceLocked)?.lockUntil
  var lockTimeRemaining by remember { mutableStateOf<LockTimeRemaining?>(null) }

  LaunchedEffect(lockUntil) {
    if (lockUntil != null) {
      while (true) {
        val millisUntilFinished = Duration.between(Instant.now(clock), lockUntil).toMillis()
        if (millisUntilFinished < MILLIS_IN_SECOND) break

        lockTimeRemaining = LockTimeRemaining.fromMillis(millisUntilFinished)
        delay(MILLIS_IN_SECOND)
      }
    }
  }

  PinEntryCardContent(
      modifier = modifier,
      pin = state.pin,
      showProgress = state.mode is PinEntryUi.Mode.Progress,
      showBruteForceLock = state.showBruteForceLock,
      lockTimeRemaining = lockTimeRemaining,
      error = state.error,
      showForgotPinButton = showForgotPinButton,
      keyboardRequests = state.keyboardRequests,
      onPinChange = state::onPinChange,
      onDoneClick = state::onDoneClick,
      onForgotPinClick = onForgotPinClick
  )
}

@Composable
fun PinEntryCardContent(
    pin: String,
    showProgress: Boolean,
    showBruteForceLock: Boolean,
    lockTimeRemaining: LockTimeRemaining?,
    error: PinEntryError?,
    showForgotPinButton: Boolean,
    keyboardRequests: Int,
    onPinChange: (String) -> Unit,
    onDoneClick: () -> Unit,
    onForgotPinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  val isPinEntryAllowed = !showProgress && !showBruteForceLock

  LaunchedEffect(keyboardRequests, isPinEntryAllowed) {
    if (isPinEntryAllowed) {
      focusRequester.requestFocus()
      keyboardController?.show()
    } else {
      keyboardController?.hide()
    }
  }

  val contentBottomPadding = if (showForgotPinButton) {
    dimensionResource(R.dimen.pinentry_content_bottom_spacing_with_forgot_pin)
  } else {
    dimensionResource(R.dimen.pinentry_content_bottom_spacing_without_forgot_pin)
  }

  Card(
      modifier = modifier.fillMaxWidth(),
      shape = SimpleTheme.shapes.small
  ) {
    Box(
        modifier = Modifier.animateContentSize(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
    ) {
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .alpha(if (showProgress) 0f else 1f)
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_24),
                  end = dimensionResource(R.dimen.spacing_24),
                  bottom = contentBottomPadding
              ),
          horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
            text = stringResource(R.string.pinentry_pin_number_hint),
            style = SimpleTheme.typography.material.h6,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_24)))

        if (showBruteForceLock) {
          BruteForceLock(lockTimeRemaining = lockTimeRemaining)
        } else {
          val pinFieldLabel = stringResource(R.string.pinentry_pin_number_hint)
          PinEntryField(
              modifier = Modifier
                  .focusRequester(focusRequester)
                  .semantics { contentDescription = pinFieldLabel }
                  .testTag(PIN_ENTRY_PIN_FIELD_TEST_TAG),
              value = pin,
              onValueChange = onPinChange,
              length = PIN_LENGTH,
              enabled = !showProgress,
              keyboardActions = KeyboardActions(onDone = { onDoneClick() })
          )
        }

        if (error != null) {
          Text(
              modifier = Modifier
                  .padding(top = dimensionResource(R.dimen.spacing_8))
                  .testTag(PIN_ENTRY_ERROR_TEST_TAG),
              text = errorMessage(error),
              style = SimpleTheme.typography.material.body2,
              color = SimpleTheme.colors.material.error
          )
        }

        if (showForgotPinButton) {
          TextButton(
              modifier = Modifier
                  .padding(top = dimensionResource(R.dimen.spacing_16))
                  .heightIn(min = 48.dp)
                  .testTag(PIN_ENTRY_FORGOT_PIN_TEST_TAG),
              enabled = !showProgress,
              onClick = onForgotPinClick
          ) {
            Text(text = stringResource(R.string.pinentry_forgotpin).uppercase())
          }
        }
      }

      if (showProgress) {
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .testTag(PIN_ENTRY_PROGRESS_TEST_TAG)
        )
      }
    }
  }
}

@Composable
private fun BruteForceLock(
    lockTimeRemaining: LockTimeRemaining?,
    modifier: Modifier = Modifier
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .border(
              border = BorderStroke(width = dimensionResource(R.dimen.spacing_2), color = SimpleTheme.colors.onSurface11),
              shape = SimpleTheme.shapes.small
          )
          .padding(dimensionResource(R.dimen.spacing_16))
          .testTag(PIN_ENTRY_BRUTE_FORCE_LOCK_TEST_TAG),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        text = stringResource(R.string.pinentry_bruteforcelock_timer_label),
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)),
        text = if (lockTimeRemaining != null) {
          stringResource(R.string.pinentry_bruteforcelock_timer, lockTimeRemaining.minutes, lockTimeRemaining.seconds)
        } else {
          ""
        },
        style = SimpleTheme.typography.h5Numeric,
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

@Composable
private fun errorMessage(error: PinEntryError): String {
  return when (error) {
    PinEntryError.IncorrectPinOnFirstAttempt -> stringResource(R.string.pinentry_error_incorrect_pin_on_first_attempt)
    is PinEntryError.IncorrectPinAttemptsRemaining -> stringResource(R.string.pinentry_error_incorrect_pin_attempts_remaining, error.remaining.toString())
    is PinEntryError.IncorrectPinAttemptsLimitReached -> stringResource(R.string.pinentry_error_incorrect_pin_attempts_limit_reached, error.attemptsMade.toString())
    PinEntryError.NetworkError -> stringResource(R.string.api_network_error)
    PinEntryError.ServerError -> stringResource(R.string.api_server_error)
    PinEntryError.UnexpectedError -> stringResource(R.string.api_unexpected_error)
  }
}

@Preview
@Composable
private fun PinEntryCardContentPreview() {
  SimpleTheme {
    PinEntryCardContent(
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
}

@Preview
@Composable
private fun PinEntryCardContentWithErrorPreview() {
  SimpleTheme {
    PinEntryCardContent(
        pin = "",
        showProgress = false,
        showBruteForceLock = false,
        lockTimeRemaining = null,
        error = PinEntryError.IncorrectPinAttemptsRemaining(remaining = 3),
        showForgotPinButton = false,
        keyboardRequests = 0,
        onPinChange = {},
        onDoneClick = {},
        onForgotPinClick = {}
    )
  }
}

@Preview
@Composable
private fun PinEntryCardContentProgressPreview() {
  SimpleTheme {
    PinEntryCardContent(
        pin = "1234",
        showProgress = true,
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
}

@Preview
@Composable
private fun PinEntryCardContentBruteForceLockedPreview() {
  SimpleTheme {
    PinEntryCardContent(
        pin = "",
        showProgress = false,
        showBruteForceLock = true,
        lockTimeRemaining = LockTimeRemaining(minutes = "19", seconds = "42"),
        error = PinEntryError.IncorrectPinAttemptsLimitReached(attemptsMade = 5),
        showForgotPinButton = true,
        keyboardRequests = 0,
        onPinChange = {},
        onDoneClick = {},
        onForgotPinClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun PinEntryCardContentLongTextPreview() {
  SimpleTheme {
    PinEntryCardContent(
        pin = "",
        showProgress = false,
        showBruteForceLock = false,
        lockTimeRemaining = null,
        error = PinEntryError.ServerError,
        showForgotPinButton = true,
        keyboardRequests = 0,
        onPinChange = {},
        onDoneClick = {},
        onForgotPinClick = {}
    )
  }
}
