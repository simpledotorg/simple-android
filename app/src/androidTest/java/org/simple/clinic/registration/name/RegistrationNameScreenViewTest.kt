package org.simple.clinic.registration.name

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
import org.simple.clinic.registration.name.compose.FULL_NAME_BACK_BUTTON_TEST_TAG
import org.simple.clinic.registration.name.compose.FULL_NAME_ERROR_TEST_TAG
import org.simple.clinic.registration.name.compose.FULL_NAME_NEXT_BUTTON_TEST_TAG
import org.simple.clinic.registration.name.compose.FULL_NAME_TEST_TAG
import org.simple.clinic.registration.name.compose.RegistrationNameScreenView

class RegistrationNameScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingANameShouldUpdateTheFullName() {
    var fullName by mutableStateOf(TextFieldValue(""))
    setContent(
        fullName = { fullName },
        onFullNameChange = { fullName = it }
    )

    composeRule.onNodeWithTag(FULL_NAME_TEST_TAG).performTextInput("Anish Acharya")

    assertThat(fullName.text).isEqualTo("Anish Acharya")
  }

  @Test
  fun clickingOnNextShouldSubmitTheName() {
    var doneClicks = 0
    setContent(onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(FULL_NAME_NEXT_BUTTON_TEST_TAG).performClick()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun pressingTheImeDoneActionShouldSubmitTheName() {
    var doneClicks = 0
    setContent(onDoneClick = { doneClicks++ })

    composeRule.onNodeWithTag(FULL_NAME_TEST_TAG).performImeAction()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(FULL_NAME_BACK_BUTTON_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun theValidationErrorShouldBeShownWhenPresent() {
    val errorMessage = composeRule.activity.getString(R.string.registrationname_error_empty_name)

    setContent(errorMessage = errorMessage)

    composeRule.onNodeWithTag(FULL_NAME_ERROR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(errorMessage).assertIsDisplayed()
  }

  @Test
  fun theValidationErrorShouldNotBeShownWhenAbsent() {
    setContent(errorMessage = null)

    composeRule.onNodeWithTag(FULL_NAME_ERROR_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      fullName: () -> TextFieldValue = { TextFieldValue("") },
      errorMessage: String? = null,
      onFullNameChange: (TextFieldValue) -> Unit = {},
      onBackClick: () -> Unit = {},
      onDoneClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        RegistrationNameScreenView(
            fullName = fullName(),
            errorMessage = errorMessage,
            onFullNameChange = onFullNameChange,
            onBackClick = onBackClick,
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
