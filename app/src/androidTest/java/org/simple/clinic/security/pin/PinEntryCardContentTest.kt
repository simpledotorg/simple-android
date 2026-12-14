package org.simple.clinic.security.pin

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.security.pin.compose.LockTimeRemaining
import org.simple.clinic.security.pin.compose.PIN_ENTRY_BRUTE_FORCE_LOCK_TEST_TAG
import org.simple.clinic.security.pin.compose.PIN_ENTRY_ERROR_TEST_TAG
import org.simple.clinic.security.pin.compose.PIN_ENTRY_FORGOT_PIN_TEST_TAG
import org.simple.clinic.security.pin.compose.PIN_ENTRY_PIN_FIELD_TEST_TAG
import org.simple.clinic.security.pin.compose.PIN_ENTRY_PROGRESS_TEST_TAG
import org.simple.clinic.security.pin.compose.PinEntryCardContent
import org.simple.clinic.security.pin.compose.PinEntryError

class PinEntryCardContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingDigitsShouldUpdateThePin() {
    var pin by mutableStateOf("")
    setContent(
        pin = { pin },
        onPinChange = { pin = it }
    )

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput("12")

    assertThat(pin).isEqualTo("12")
  }

  @Test
  fun thePinShouldBeLimitedToFourDigits() {
    var pin by mutableStateOf("")
    setContent(
        pin = { pin },
        onPinChange = { pin = it }
    )

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput("123456")

    assertThat(pin).isEqualTo("1234")
  }

  @Test
  fun pressingDoneOnTheKeyboardShouldNotifyTheCaller() {
    var doneClicks = 0
    setContent(onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performImeAction()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun clickingForgotPinShouldNotifyTheCaller() {
    var forgotPinClicks = 0
    setContent(onForgotPinClick = { forgotPinClicks++ })

    composeRule.onNodeWithTag(PIN_ENTRY_FORGOT_PIN_TEST_TAG).performClick()

    assertThat(forgotPinClicks).isEqualTo(1)
  }

  @Test
  fun forgotPinButtonShouldNotBeShownWhenItIsHidden() {
    setContent(showForgotPinButton = false)

    composeRule.onNodeWithTag(PIN_ENTRY_FORGOT_PIN_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun errorShouldBeShownWhenPresent() {
    setContent(error = PinEntryError.NetworkError)

    composeRule.onNodeWithTag(PIN_ENTRY_ERROR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.api_network_error)).assertIsDisplayed()
  }

  @Test
  fun progressShouldBeShownWhenThePinIsBeingVerified() {
    setContent(showProgress = true)

    composeRule.onNodeWithTag(PIN_ENTRY_PROGRESS_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun bruteForceLockShouldReplaceThePinFieldWhenLocked() {
    setContent(
        showBruteForceLock = true,
        lockTimeRemaining = LockTimeRemaining(minutes = "19", seconds = "42")
    )

    composeRule.onNodeWithTag(PIN_ENTRY_BRUTE_FORCE_LOCK_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText("19:42").assertIsDisplayed()
    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      pin: () -> String = { "" },
      showProgress: Boolean = false,
      showBruteForceLock: Boolean = false,
      lockTimeRemaining: LockTimeRemaining? = null,
      error: PinEntryError? = null,
      showForgotPinButton: Boolean = true,
      onPinChange: (String) -> Unit = {},
      onDoneClick: () -> Unit = {},
      onForgotPinClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        PinEntryCardContent(
            pin = pin(),
            showProgress = showProgress,
            showBruteForceLock = showBruteForceLock,
            lockTimeRemaining = lockTimeRemaining,
            error = error,
            showForgotPinButton = showForgotPinButton,
            keyboardRequests = 0,
            onPinChange = onPinChange,
            onDoneClick = onDoneClick,
            onForgotPinClick = onForgotPinClick
        )
      }
    }
  }
}
