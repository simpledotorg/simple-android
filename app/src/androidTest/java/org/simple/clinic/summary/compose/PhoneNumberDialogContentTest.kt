package org.simple.clinic.summary.compose

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

class PhoneNumberDialogContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun only_latin_digits_should_be_accepted() {
    var phoneNumber = ""
    setContent(errorMessage = null, onPhoneNumberChange = { phoneNumber = it })

    composeRule.onNodeWithTag(FIELD_TAG).performTextInput("98a7-6")

    assertThat(phoneNumber).isEqualTo("9876")
  }

  @Test
  fun the_error_should_be_shown_when_present() {
    setContent(errorMessage = "Phone number cannot be empty")

    composeRule.onNodeWithTag(ERROR_TAG).assertIsDisplayed().assertTextEquals("Phone number cannot be empty")
  }

  @Test
  fun the_error_should_not_be_shown_when_absent() {
    setContent(errorMessage = null)

    composeRule.onNodeWithTag(ERROR_TAG).assertDoesNotExist()
  }

  private fun setContent(errorMessage: String?, onPhoneNumberChange: (String) -> Unit = {}) {
    composeRule.setContent {
      var phoneNumber by remember { mutableStateOf(TextFieldValue("")) }
      SimpleTheme {
        PhoneNumberDialogContent(
            phoneNumber = phoneNumber,
            hint = "Phone number",
            errorMessage = errorMessage,
            onPhoneNumberChange = {
              phoneNumber = it
              onPhoneNumberChange(it.text)
            },
            fieldTestTag = FIELD_TAG,
            errorTestTag = ERROR_TAG
        )
      }
    }
  }

  private companion object {
    const val FIELD_TAG = "PHONE_FIELD"
    const val ERROR_TAG = "PHONE_ERROR"
  }
}
