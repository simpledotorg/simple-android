package org.simple.clinic.registration.confirmpin

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.confirmpin.compose.CONFIRM_PIN_BACK_BUTTON_TEST_TAG
import org.simple.clinic.registration.confirmpin.compose.CONFIRM_PIN_ERROR_TEST_TAG
import org.simple.clinic.registration.confirmpin.compose.CONFIRM_PIN_HINT_TEST_TAG
import org.simple.clinic.registration.confirmpin.compose.CONFIRM_PIN_RESET_PIN_TEST_TAG
import org.simple.clinic.registration.confirmpin.compose.CONFIRM_PIN_TEST_TAG
import org.simple.clinic.registration.confirmpin.compose.RegistrationConfirmPinScreenView

class RegistrationConfirmPinScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingAPinShouldUpdateTheConfirmPin() {
    var confirmPin by mutableStateOf("")
    setContent(
        confirmPin = { confirmPin },
        onConfirmPinChange = { confirmPin = it }
    )

    composeRule.onNodeWithTag(CONFIRM_PIN_TEST_TAG).performTextInput("1234")

    assertThat(confirmPin).isEqualTo("1234")
  }

  @Test
  fun pressingTheImeDoneActionShouldSubmitTheConfirmPin() {
    var doneClicks = 0
    setContent(onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(CONFIRM_PIN_TEST_TAG).performImeAction()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(CONFIRM_PIN_BACK_BUTTON_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun whenThePinsMatchThenShowTheHint() {
    setContent(showPinMismatchError = false)

    composeRule.onNodeWithTag(CONFIRM_PIN_HINT_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(CONFIRM_PIN_ERROR_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(CONFIRM_PIN_RESET_PIN_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun whenThePinsDoNotMatchThenShowTheErrorAndTheResetPinButton() {
    var resetPinClicks = 0
    setContent(
        showPinMismatchError = true,
        onResetPinClick = { resetPinClicks++ }
    )

    composeRule.onNodeWithTag(CONFIRM_PIN_ERROR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(CONFIRM_PIN_HINT_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(CONFIRM_PIN_RESET_PIN_TEST_TAG).performClick()

    assertThat(resetPinClicks).isEqualTo(1)
  }

  private fun setContent(
      confirmPin: () -> String = { "" },
      showPinMismatchError: Boolean = false,
      onConfirmPinChange: (String) -> Unit = {},
      onBackClick: () -> Unit = {},
      onDoneClick: () -> Unit = {},
      onResetPinClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        RegistrationConfirmPinScreenView(
            confirmPin = confirmPin(),
            pinLength = 4,
            showPinMismatchError = showPinMismatchError,
            onConfirmPinChange = onConfirmPinChange,
            onBackClick = onBackClick,
            onDoneClick = onDoneClick,
            onResetPinClick = onResetPinClick
        )
      }
    }
  }
}
