package org.simple.clinic.registration.pin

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
import org.simple.clinic.registration.pin.compose.PIN_BACK_BUTTON_TEST_TAG
import org.simple.clinic.registration.pin.compose.PIN_ERROR_TEST_TAG
import org.simple.clinic.registration.pin.compose.PIN_HINT_TEST_TAG
import org.simple.clinic.registration.pin.compose.PIN_TEST_TAG
import org.simple.clinic.registration.pin.compose.RegistrationPinScreenView

class RegistrationPinScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingAPinShouldUpdateThePin() {
    var pin by mutableStateOf("")
    setContent(
        pin = { pin },
        onPinChange = { pin = it }
    )

    composeRule.onNodeWithTag(PIN_TEST_TAG).performTextInput("1234")

    assertThat(pin).isEqualTo("1234")
  }

  @Test
  fun thePinShouldOnlyAcceptDigitsUpToThePinLength() {
    var pin by mutableStateOf("")
    setContent(
        pin = { pin },
        onPinChange = { pin = it }
    )

    composeRule.onNodeWithTag(PIN_TEST_TAG).performTextInput("1a2-345")

    assertThat(pin).isEqualTo("1234")
  }

  @Test
  fun pressingTheImeDoneActionShouldSubmitThePin() {
    var doneClicks = 0
    setContent(onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(PIN_TEST_TAG).performImeAction()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(PIN_BACK_BUTTON_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun whenThereIsNoErrorThenShowTheHint() {
    setContent(errorMessage = null)

    composeRule.onNodeWithTag(PIN_HINT_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PIN_ERROR_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun whenThereIsAnErrorThenShowTheErrorInsteadOfTheHint() {
    val errorMessage = composeRule.activity.getString(R.string.registrationpin_error_incomplete_pin)

    setContent(errorMessage = errorMessage)

    composeRule.onNodeWithText(errorMessage).assertIsDisplayed()
    composeRule.onNodeWithTag(PIN_HINT_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      pin: () -> String = { "" },
      errorMessage: String? = null,
      onPinChange: (String) -> Unit = {},
      onBackClick: () -> Unit = {},
      onDoneClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        RegistrationPinScreenView(
            pin = pin(),
            pinLength = 4,
            errorMessage = errorMessage,
            onPinChange = onPinChange,
            onBackClick = onBackClick,
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
