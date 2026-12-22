package org.simple.clinic.summary.updatephone

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.updatephone.compose.UPDATE_PHONE_NUMBER_ERROR_TEST_TAG
import org.simple.clinic.summary.updatephone.compose.UPDATE_PHONE_NUMBER_TEST_TAG
import org.simple.clinic.summary.updatephone.compose.UpdatePhoneNumberDialogView

class UpdatePhoneNumberDialogViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingAPhoneNumberShouldUpdateThePhoneNumber() {
    var phoneNumber by mutableStateOf(TextFieldValue(""))
    setContent(phoneNumber = { phoneNumber }, onPhoneNumberChange = { phoneNumber = it })

    composeRule.onNodeWithTag(UPDATE_PHONE_NUMBER_TEST_TAG).performTextInput("9876543210")

    assertThat(phoneNumber.text).isEqualTo("9876543210")
  }

  @Test
  fun charactersThatAreNotDigitsShouldBeDroppedFromThePhoneNumber() {
    var phoneNumber by mutableStateOf(TextFieldValue(""))
    setContent(phoneNumber = { phoneNumber }, onPhoneNumberChange = { phoneNumber = it })

    composeRule.onNodeWithTag(UPDATE_PHONE_NUMBER_TEST_TAG).performTextInput("98-76a5")

    assertThat(phoneNumber.text).isEqualTo("98765")
  }

  @Test
  fun theErrorShouldBeShownWhenThereIsOne() {
    setContent(errorMessage = "Phone number cannot be empty")

    composeRule.onNodeWithTag(UPDATE_PHONE_NUMBER_ERROR_TEST_TAG)
        .assertIsDisplayed()
        .assertTextEquals("Phone number cannot be empty")
  }

  @Test
  fun theErrorShouldNotBeShownWhenThereIsNone() {
    setContent(errorMessage = null)

    composeRule.onNodeWithTag(UPDATE_PHONE_NUMBER_ERROR_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      phoneNumber: () -> TextFieldValue = { TextFieldValue("") },
      errorMessage: String? = null,
      onPhoneNumberChange: (TextFieldValue) -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        UpdatePhoneNumberDialogView(
            phoneNumber = phoneNumber(),
            errorMessage = errorMessage,
            onPhoneNumberChange = onPhoneNumberChange
        )
      }
    }
  }
}
