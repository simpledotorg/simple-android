package org.simple.clinic.forgotpin.confirmpin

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
import org.simple.clinic.forgotpin.compose.CONFIRM_PIN_BACK_TEST_TAG
import org.simple.clinic.forgotpin.compose.CONFIRM_PIN_PROGRESS_TEST_TAG
import org.simple.clinic.forgotpin.compose.CONFIRM_PIN_TEST_TAG
import org.simple.clinic.forgotpin.compose.ForgotPinConfirmPinScreenView

class ForgotPinConfirmPinScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun userNameFacilityNameAndHintShouldBeShown() {
    setContent(userName = "Anish Acharya", facilityName = "CHC Bucho")

    composeRule.onNodeWithText("Anish Acharya").assertIsDisplayed()
    composeRule.onNodeWithText("CHC Bucho").assertIsDisplayed()
    composeRule.onNodeWithText(string(R.string.forgotpin_confirm_pin)).assertIsDisplayed()
    composeRule.onNodeWithText(string(R.string.forgotpin_confirm_pin_message)).assertIsDisplayed()
  }

  @Test
  fun typingAPinShouldUpdateThePin() {
    var pin by mutableStateOf("")
    setContent(
        pin = { pin },
        onPinChange = { pin = it }
    )

    composeRule.onNodeWithTag(CONFIRM_PIN_TEST_TAG).performTextInput("1234")

    assertThat(pin).isEqualTo("1234")
  }

  @Test
  fun pressingDoneOnTheKeyboardShouldSubmitThePin() {
    var submits = 0
    setContent(onPinSubmit = { submits++ })

    composeRule.onNodeWithTag(CONFIRM_PIN_TEST_TAG).performImeAction()

    assertThat(submits).isEqualTo(1)
  }

  @Test
  fun clickingBackShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(CONFIRM_PIN_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun errorShouldReplaceTheHint() {
    var errorMessage by mutableStateOf<Int?>(null)
    setContent(errorMessage = { errorMessage })

    errorMessage = R.string.forgotpin_error_pin_mismatch

    composeRule.onNodeWithText(string(R.string.forgotpin_error_pin_mismatch)).assertIsDisplayed()
    composeRule.onNodeWithText(string(R.string.forgotpin_confirm_pin_message)).assertDoesNotExist()
  }

  @Test
  fun progressShouldHideThePinEntry() {
    var showProgress by mutableStateOf(false)
    setContent(showProgress = { showProgress })

    composeRule.onNodeWithTag(CONFIRM_PIN_PROGRESS_TEST_TAG).assertDoesNotExist()

    showProgress = true

    composeRule.onNodeWithTag(CONFIRM_PIN_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(CONFIRM_PIN_TEST_TAG).assertDoesNotExist()
  }

  private fun string(resId: Int) = composeRule.activity.getString(resId)

  private fun setContent(
      userName: String = "Anish Acharya",
      facilityName: String = "CHC Bucho",
      pin: () -> String = { "" },
      errorMessage: () -> Int? = { null },
      showProgress: () -> Boolean = { false },
      onBackClick: () -> Unit = {},
      onPinChange: (String) -> Unit = {},
      onPinSubmit: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        ForgotPinConfirmPinScreenView(
            userName = userName,
            facilityName = facilityName,
            pin = pin(),
            errorMessage = errorMessage(),
            showProgress = showProgress(),
            requestKeyboard = false,
            onKeyboardRequested = {},
            onBackClick = onBackClick,
            onPinChange = onPinChange,
            onPinSubmit = onPinSubmit
        )
      }
    }
  }
}
