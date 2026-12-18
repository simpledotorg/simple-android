package org.simple.clinic.login.pin

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.login.pin.compose.LOGIN_PIN_BACK_BUTTON_TEST_TAG
import org.simple.clinic.login.pin.compose.LOGIN_PIN_PHONE_NUMBER_TEST_TAG
import org.simple.clinic.login.pin.compose.LoginPinScreenView
import org.simple.clinic.security.pin.compose.PIN_ENTRY_FORGOT_PIN_TEST_TAG
import org.simple.clinic.security.pin.compose.PIN_ENTRY_PIN_FIELD_TEST_TAG
import org.simple.clinic.security.pin.compose.PinEntryCardContent

class LoginPinScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun thePhoneNumberShouldBeShown() {
    setContent(phoneNumber = "1234567890")

    composeRule.onNodeWithTag(LOGIN_PIN_PHONE_NUMBER_TEST_TAG).assertTextEquals("1234567890")
  }

  @Test
  fun clickingBackShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(LOGIN_PIN_BACK_BUTTON_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun theBackButtonShouldHaveAContentDescription() {
    setContent()

    composeRule
        .onNodeWithContentDescription(composeRule.activity.getString(R.string.loginpin_go_back))
        .assertIsDisplayed()
  }

  @Test
  fun typingThePinShouldUpdateIt() {
    var pin by mutableStateOf("")
    setContent(pin = { pin }, onPinChange = { pin = it })

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput("1234")

    assertThat(pin).isEqualTo("1234")
  }

  @Test
  fun theForgotPinButtonShouldNotBeShown() {
    setContent()

    composeRule.onNodeWithTag(PIN_ENTRY_FORGOT_PIN_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      phoneNumber: String = "1234567890",
      pin: () -> String = { "" },
      onBackClick: () -> Unit = {},
      onPinChange: (String) -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        LoginPinScreenView(
            phoneNumber = phoneNumber,
            onBackClick = onBackClick,
            pinEntryCard = { modifier ->
              PinEntryCardContent(
                  modifier = modifier,
                  pin = pin(),
                  showProgress = false,
                  showBruteForceLock = false,
                  lockTimeRemaining = null,
                  error = null,
                  showForgotPinButton = false,
                  keyboardRequests = 0,
                  onPinChange = onPinChange,
                  onDoneClick = {},
                  onForgotPinClick = {}
              )
            }
        )
      }
    }
  }
}
