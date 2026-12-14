package org.simple.clinic.security.pin.compose

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.security.pin.PinEntryDoneClicked
import org.simple.clinic.security.pin.PinEntryUi
import org.simple.clinic.security.pin.PinTextChanged
import org.simple.clinic.security.pin.UiActions
import org.simple.clinic.widgets.UiEvent

internal class PinEntryCardState(initialPin: String) : PinEntryUi, UiActions {

  val events: PublishSubject<UiEvent> = PublishSubject.create()

  var onPinVerified: (Any?) -> Unit = {}

  var pin by mutableStateOf(initialPin)
    private set

  var mode by mutableStateOf<PinEntryUi.Mode>(PinEntryUi.Mode.PinEntry)
    private set

  var showBruteForceLock by mutableStateOf(false)
    private set

  var error by mutableStateOf<PinEntryError?>(null)
    private set

  var keyboardRequests by mutableIntStateOf(0)
    private set

  fun onPinChange(newPin: String) {
    pin = newPin
    events.onNext(PinTextChanged(newPin))
  }

  fun onDoneClick() {
    events.onNext(PinEntryDoneClicked)
  }

  override fun setPinEntryMode(mode: PinEntryUi.Mode) {
    this.mode = mode

    when (mode) {
      is PinEntryUi.Mode.PinEntry -> {
        showBruteForceLock = false
        keyboardRequests += 1
      }
      is PinEntryUi.Mode.BruteForceLocked -> showBruteForceLock = true
      is PinEntryUi.Mode.Progress -> Unit
    }
  }

  override fun hideError() {
    error = null
  }

  override fun showIncorrectPinErrorForFirstAttempt() {
    showError(PinEntryError.IncorrectPinOnFirstAttempt)
  }

  override fun showIncorrectPinErrorOnSubsequentAttempts(remaining: Int) {
    showError(PinEntryError.IncorrectPinAttemptsRemaining(remaining))
  }

  override fun showIncorrectAttemptsLimitReachedError(attemptsMade: Int) {
    showError(PinEntryError.IncorrectPinAttemptsLimitReached(attemptsMade))
  }

  override fun showNetworkError() {
    showError(PinEntryError.NetworkError)
  }

  override fun showServerError() {
    showError(PinEntryError.ServerError)
  }

  override fun showUnexpectedError() {
    showError(PinEntryError.UnexpectedError)
  }

  override fun clearPin() {
    onPinChange("")
  }

  override fun pinVerified(data: Any?) {
    onPinVerified(data)
  }

  private fun showError(error: PinEntryError) {
    this.error = error
    clearPin()
  }
}

sealed interface PinEntryError {
  data object IncorrectPinOnFirstAttempt : PinEntryError
  data class IncorrectPinAttemptsRemaining(val remaining: Int) : PinEntryError
  data class IncorrectPinAttemptsLimitReached(val attemptsMade: Int) : PinEntryError
  data object NetworkError : PinEntryError
  data object ServerError : PinEntryError
  data object UnexpectedError : PinEntryError
}

data class LockTimeRemaining(
    val minutes: String,
    val seconds: String
) {

  companion object {
    private const val MILLIS_IN_SECOND = 1000L
    private const val SECONDS_IN_HOUR = 3600L
    private const val SECONDS_IN_MINUTE = 60L

    fun fromMillis(millisUntilFinished: Long): LockTimeRemaining {
      val secondsRemaining = millisUntilFinished / MILLIS_IN_SECOND

      val minutes = (secondsRemaining % SECONDS_IN_HOUR / SECONDS_IN_MINUTE).toString()
      val seconds = (secondsRemaining % SECONDS_IN_MINUTE).toString()

      return LockTimeRemaining(
          minutes = minutes.padStart(2, padChar = '0'),
          seconds = seconds.padStart(2, padChar = '0')
      )
    }
  }
}
