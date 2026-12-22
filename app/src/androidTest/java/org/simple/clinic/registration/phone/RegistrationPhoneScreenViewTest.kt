package org.simple.clinic.registration.phone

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
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.phone.compose.PHONE_ERROR_TEST_TAG
import org.simple.clinic.registration.phone.compose.PHONE_NEXT_BUTTON_TEST_TAG
import org.simple.clinic.registration.phone.compose.PHONE_NUMBER_TEST_TAG
import org.simple.clinic.registration.phone.compose.PHONE_PROGRESS_TEST_TAG
import org.simple.clinic.registration.phone.compose.RegistrationPhoneScreenView

class RegistrationPhoneScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingAPhoneNumberShouldUpdateThePhoneNumber() {
    var phoneNumber by mutableStateOf(TextFieldValue(""))
    setContent(
        phoneNumber = { phoneNumber },
        onPhoneNumberChange = { phoneNumber = it }
    )

    composeRule.onNodeWithTag(PHONE_NUMBER_TEST_TAG).performTextInput("9876543210")

    assertThat(phoneNumber.text).isEqualTo("9876543210")
  }

  @Test
  fun nonDigitCharactersShouldBeDroppedAndThePhoneNumberShouldBeLimitedToTenDigits() {
    var phoneNumber by mutableStateOf(TextFieldValue(""))
    setContent(
        phoneNumber = { phoneNumber },
        onPhoneNumberChange = { phoneNumber = it }
    )

    composeRule.onNodeWithTag(PHONE_NUMBER_TEST_TAG).performTextInput("+98-765 432 1099")

    assertThat(phoneNumber.text).isEqualTo("9876543210")
  }

  @Test
  fun clickingOnNextShouldSubmitThePhoneNumber() {
    var doneClicks = 0
    setContent(onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(PHONE_NEXT_BUTTON_TEST_TAG).performClick()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun pressingTheImeDoneActionShouldSubmitThePhoneNumber() {
    var doneClicks = 0
    setContent(onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(PHONE_NUMBER_TEST_TAG).performImeAction()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun theErrorMessageShouldBeShownWhenPresent() {
    val errorMessage = composeRule.activity.getString(R.string.registrationphone_error_invalid_number)

    setContent(errorMessage = errorMessage)

    composeRule.onNodeWithTag(PHONE_ERROR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(errorMessage).assertIsDisplayed()
  }

  @Test
  fun whenRegistrationIsOngoingThenShowProgressAndHideTheNextButton() {
    setContent(showProgress = true, showNextButton = false)

    composeRule.onNodeWithTag(PHONE_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PHONE_NEXT_BUTTON_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      phoneNumber: () -> TextFieldValue = { TextFieldValue("") },
      errorMessage: String? = null,
      showProgress: Boolean = false,
      showNextButton: Boolean = true,
      onPhoneNumberChange: (TextFieldValue) -> Unit = {},
      onDoneClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        RegistrationPhoneScreenView(
            isdCode = "+91",
            phoneNumber = phoneNumber(),
            errorMessage = errorMessage,
            showProgress = showProgress,
            showNextButton = showNextButton,
            onPhoneNumberChange = onPhoneNumberChange,
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
