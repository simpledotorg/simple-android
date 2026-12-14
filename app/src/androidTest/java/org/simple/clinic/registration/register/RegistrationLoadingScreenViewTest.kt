package org.simple.clinic.registration.register

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.register.compose.REGISTRATION_LOADING_BACK_BUTTON_TEST_TAG
import org.simple.clinic.registration.register.compose.REGISTRATION_LOADING_ERROR_MESSAGE_TEST_TAG
import org.simple.clinic.registration.register.compose.REGISTRATION_LOADING_PROGRESS_TEST_TAG
import org.simple.clinic.registration.register.compose.REGISTRATION_LOADING_RETRY_TEST_TAG
import org.simple.clinic.registration.register.compose.RegistrationLoadingError
import org.simple.clinic.registration.register.compose.RegistrationLoadingScreenView

class RegistrationLoadingScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun whenThereIsNoErrorThenShowTheProgressIndicator() {
    setContent(error = null)

    composeRule.onNodeWithTag(REGISTRATION_LOADING_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(REGISTRATION_LOADING_RETRY_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun whenThereIsANetworkErrorThenShowTheTitleWithoutAMessage() {
    val title = composeRule.activity.getString(R.string.registrationloader_error_internet_connection_title)

    setContent(error = RegistrationLoadingError(title = title, message = null))

    composeRule.onNodeWithText(title).assertIsDisplayed()
    composeRule.onNodeWithTag(REGISTRATION_LOADING_ERROR_MESSAGE_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(REGISTRATION_LOADING_PROGRESS_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun whenThereIsAnUnexpectedErrorThenShowTheTitleAndTheMessage() {
    val title = composeRule.activity.getString(R.string.registrationloader_error_unexpected_title)
    val message = composeRule.activity.getString(R.string.registrationloader_error_unexpected_message)

    setContent(error = RegistrationLoadingError(title = title, message = message))

    composeRule.onNodeWithText(title).assertIsDisplayed()
    composeRule.onNodeWithText(message).assertIsDisplayed()
  }

  @Test
  fun clickingOnRetryShouldNotifyTheScreen() {
    var retryClicks = 0
    setContent(
        error = RegistrationLoadingError(title = "Error", message = null),
        onRetryClick = { retryClicks++ }
    )

    composeRule.onNodeWithTag(REGISTRATION_LOADING_RETRY_TEST_TAG).performClick()

    assertThat(retryClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(
        error = RegistrationLoadingError(title = "Error", message = null),
        onBackClick = { backClicks++ }
    )

    composeRule.onNodeWithTag(REGISTRATION_LOADING_BACK_BUTTON_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun setContent(
      error: RegistrationLoadingError?,
      onBackClick: () -> Unit = {},
      onRetryClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        RegistrationLoadingScreenView(
            error = error,
            onBackClick = onBackClick,
            onRetryClick = onRetryClick
        )
      }
    }
  }
}
