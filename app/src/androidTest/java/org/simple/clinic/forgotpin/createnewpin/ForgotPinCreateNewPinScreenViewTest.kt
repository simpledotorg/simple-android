package org.simple.clinic.forgotpin.createnewpin

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.forgotpin.compose.CREATE_PIN_ERROR_TEST_TAG
import org.simple.clinic.forgotpin.compose.CREATE_PIN_TEST_TAG
import org.simple.clinic.forgotpin.compose.ForgotPinCreateNewPinScreenView

class ForgotPinCreateNewPinScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun userNameAndFacilityNameShouldBeShown() {
    setContent(userName = "Anish Acharya", facilityName = "CHC Bucho")

    composeRule.onNodeWithText("Anish Acharya").assertIsDisplayed()
    composeRule.onNodeWithText("CHC Bucho").assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.forgotpin_create_new_pin)).assertIsDisplayed()
  }

  @Test
  fun typingAPinShouldUpdateThePin() {
    var pin by mutableStateOf("")
    setContent(
        pin = { pin },
        onPinChange = { pin = it }
    )

    composeRule.onNodeWithTag(CREATE_PIN_TEST_TAG).performTextInput("1234")

    assertThat(pin).isEqualTo("1234")
  }

  @Test
  fun onlyFourDigitsShouldBeAcceptedInThePin() {
    var pin by mutableStateOf("")
    setContent(
        pin = { pin },
        onPinChange = { pin = it }
    )

    composeRule.onNodeWithTag(CREATE_PIN_TEST_TAG).performTextInput("1a2-345")

    assertThat(pin).isEqualTo("1234")
  }

  @Test
  fun pressingDoneOnTheKeyboardShouldSubmitThePin() {
    var submits = 0
    setContent(onPinSubmit = { submits++ })

    composeRule.onNodeWithTag(CREATE_PIN_TEST_TAG).performImeAction()

    assertThat(submits).isEqualTo(1)
  }

  @Test
  fun invalidPinErrorShouldBeShownOnlyWhenRequested() {
    var showInvalidPinError by mutableStateOf(false)
    setContent(showInvalidPinError = { showInvalidPinError })

    composeRule.onNodeWithTag(CREATE_PIN_ERROR_TEST_TAG).assertDoesNotExist()

    showInvalidPinError = true

    composeRule.onNodeWithTag(CREATE_PIN_ERROR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.forgotpin_create_new_pin_invalid_pin)).assertIsDisplayed()
  }

  private fun setContent(
      userName: String = "Anish Acharya",
      facilityName: String = "CHC Bucho",
      pin: () -> String = { "" },
      showInvalidPinError: () -> Boolean = { false },
      onPinChange: (String) -> Unit = {},
      onPinSubmit: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        ForgotPinCreateNewPinScreenView(
            userName = userName,
            facilityName = facilityName,
            pin = pin(),
            showInvalidPinError = showInvalidPinError(),
            requestKeyboard = false,
            onKeyboardRequested = {},
            onPinChange = onPinChange,
            onPinSubmit = onPinSubmit
        )
      }
    }
  }
}
