package org.simple.clinic.security.pin.compose

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.simple.clinic.security.pin.PinEntryDoneClicked
import org.simple.clinic.security.pin.PinEntryUi
import org.simple.clinic.security.pin.PinTextChanged
import java.time.Instant

class PinEntryCardStateTest {

  private val state = PinEntryCardState(initialPin = "12")
  private val events = state.events.test()

  @Test
  fun `the initial pin should be kept`() {
    assertThat(state.pin).isEqualTo("12")
    events.assertNoValues()
  }

  @Test
  fun `changing the pin should update it and emit the change`() {
    state.onPinChange("123")

    assertThat(state.pin).isEqualTo("123")
    events.assertValues(PinTextChanged("123"))
  }

  @Test
  fun `clicking done should emit the done event`() {
    state.onDoneClick()

    events.assertValues(PinEntryDoneClicked)
  }

  @Test
  fun `pin entry mode should hide the lock and request the keyboard`() {
    state.setPinEntryMode(PinEntryUi.Mode.BruteForceLocked(Instant.parse("2026-01-01T00:20:00Z")))
    val keyboardRequests = state.keyboardRequests

    state.setPinEntryMode(PinEntryUi.Mode.PinEntry)

    assertThat(state.mode).isEqualTo(PinEntryUi.Mode.PinEntry)
    assertThat(state.showBruteForceLock).isFalse()
    assertThat(state.keyboardRequests).isEqualTo(keyboardRequests + 1)
  }

  @Test
  fun `brute force locked mode should show the lock without requesting the keyboard`() {
    val lockUntil = Instant.parse("2026-01-01T00:20:00Z")

    state.setPinEntryMode(PinEntryUi.Mode.BruteForceLocked(lockUntil))

    assertThat(state.mode).isEqualTo(PinEntryUi.Mode.BruteForceLocked(lockUntil))
    assertThat(state.showBruteForceLock).isTrue()
    assertThat(state.keyboardRequests).isEqualTo(0)
  }

  @Test
  fun `progress mode should not change the lock or request the keyboard`() {
    state.setPinEntryMode(PinEntryUi.Mode.Progress)

    assertThat(state.mode).isEqualTo(PinEntryUi.Mode.Progress)
    assertThat(state.showBruteForceLock).isFalse()
    assertThat(state.keyboardRequests).isEqualTo(0)
  }

  @Test
  fun `showing an error should set the error and clear the pin`() {
    state.showIncorrectPinErrorForFirstAttempt()

    assertThat(state.error).isEqualTo(PinEntryError.IncorrectPinOnFirstAttempt)
    assertThat(state.pin).isEmpty()
    events.assertValues(PinTextChanged(""))
  }

  @Test
  fun `each error should be mapped to its error type`() {
    val errors = listOf<Pair<() -> Unit, PinEntryError>>(
        { state.showIncorrectPinErrorOnSubsequentAttempts(3) } to PinEntryError.IncorrectPinAttemptsRemaining(3),
        { state.showIncorrectAttemptsLimitReachedError(5) } to PinEntryError.IncorrectPinAttemptsLimitReached(5),
        { state.showNetworkError() } to PinEntryError.NetworkError,
        { state.showServerError() } to PinEntryError.ServerError,
        { state.showUnexpectedError() } to PinEntryError.UnexpectedError
    )

    errors.forEach { (showError, expectedError) ->
      state.onPinChange("12")

      showError()

      assertThat(state.error).isEqualTo(expectedError)
      assertThat(state.pin).isEmpty()
    }
  }

  @Test
  fun `hiding the error should clear it`() {
    state.showNetworkError()

    state.hideError()

    assertThat(state.error).isNull()
  }

  @Test
  fun `clearing the pin should emit an empty pin`() {
    state.clearPin()

    assertThat(state.pin).isEmpty()
    events.assertValues(PinTextChanged(""))
  }

  @Test
  fun `a verified pin should be delivered to the listener`() {
    val verifiedData = mutableListOf<Any?>()
    state.onPinVerified = { verifiedData.add(it) }

    state.pinVerified("user data")

    assertThat(verifiedData).containsExactly("user data")
  }

  @Test
  fun `lock time remaining should be formatted as two digit minutes and seconds`() {
    assertThat(LockTimeRemaining.fromMillis(0)).isEqualTo(LockTimeRemaining(minutes = "00", seconds = "00"))
    assertThat(LockTimeRemaining.fromMillis(5_999)).isEqualTo(LockTimeRemaining(minutes = "00", seconds = "05"))
    assertThat(LockTimeRemaining.fromMillis(65_000)).isEqualTo(LockTimeRemaining(minutes = "01", seconds = "05"))
    assertThat(LockTimeRemaining.fromMillis(1_199_999)).isEqualTo(LockTimeRemaining(minutes = "19", seconds = "59"))
  }

  @Test
  fun `lock time remaining should drop whole hours`() {
    assertThat(LockTimeRemaining.fromMillis(3_725_000)).isEqualTo(LockTimeRemaining(minutes = "02", seconds = "05"))
  }
}
