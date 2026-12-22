package org.simple.clinic.login.applock

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.login.applock.compose.APP_LOCK_FACILITY_NAME_TEST_TAG
import org.simple.clinic.login.applock.compose.APP_LOCK_FULL_NAME_TEST_TAG
import org.simple.clinic.login.applock.compose.AppLockScreenView
import org.simple.clinic.security.pin.compose.PIN_ENTRY_FORGOT_PIN_TEST_TAG
import org.simple.clinic.security.pin.compose.PIN_ENTRY_PIN_FIELD_TEST_TAG
import org.simple.clinic.security.pin.compose.PinEntryCardContent

class AppLockScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theUserAndFacilityNamesShouldBeShown() {
    setContent(facilityName = "PHC Obvious", fullName = "Anish Acharya")

    composeRule.onNodeWithTag(APP_LOCK_FACILITY_NAME_TEST_TAG).assertTextEquals("PHC Obvious")
    composeRule.onNodeWithTag(APP_LOCK_FULL_NAME_TEST_TAG).assertTextEquals("Anish Acharya")
  }

  @Test
  fun thePinEntryCardShouldBeShown() {
    setContent()

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PIN_ENTRY_FORGOT_PIN_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun typingThePinShouldUpdateIt() {
    var pin by mutableStateOf("")
    setContent(pin = { pin }, onPinChange = { pin = it })

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput("1234")

    assertThat(pin).isEqualTo("1234")
  }

  @Test
  fun clickingForgotPinShouldNotifyTheScreen() {
    var forgotPinClicks = 0
    setContent(onForgotPinClick = { forgotPinClicks++ })

    composeRule.onNodeWithTag(PIN_ENTRY_FORGOT_PIN_TEST_TAG).performClick()

    assertThat(forgotPinClicks).isEqualTo(1)
  }

  private fun setContent(
      facilityName: String = "PHC Obvious",
      fullName: String = "Anish Acharya",
      pin: () -> String = { "" },
      onPinChange: (String) -> Unit = {},
      onForgotPinClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        AppLockScreenView(
            facilityName = facilityName,
            fullName = fullName,
            pinEntryCard = { modifier ->
              PinEntryCardContent(
                  modifier = modifier,
                  pin = pin(),
                  showProgress = false,
                  showBruteForceLock = false,
                  lockTimeRemaining = null,
                  error = null,
                  showForgotPinButton = true,
                  keyboardRequests = 0,
                  onPinChange = onPinChange,
                  onDoneClick = {},
                  onForgotPinClick = onForgotPinClick
              )
            }
        )
      }
    }
  }
}
