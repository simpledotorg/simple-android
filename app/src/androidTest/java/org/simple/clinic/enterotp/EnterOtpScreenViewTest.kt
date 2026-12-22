package org.simple.clinic.enterotp

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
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
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.enterotp.compose.ENTER_OTP_BACK_TEST_TAG
import org.simple.clinic.enterotp.compose.ENTER_OTP_ERROR_TEST_TAG
import org.simple.clinic.enterotp.compose.ENTER_OTP_FIELD_TEST_TAG
import org.simple.clinic.enterotp.compose.ENTER_OTP_LOCKED_TEST_TAG
import org.simple.clinic.enterotp.compose.ENTER_OTP_PROGRESS_TEST_TAG
import org.simple.clinic.enterotp.compose.ENTER_OTP_RESEND_SMS_TEST_TAG
import org.simple.clinic.enterotp.compose.EnterOtpScreenView

class EnterOtpScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private var otp by mutableStateOf(TextFieldValue(""))
  private var otpDoneActions = 0
  private var backClicks = 0
  private var resendSmsClicks = 0

  @Test
  fun thePhoneNumberShouldBeShown() {
    setContent()

    composeRule.onNodeWithText("+91 1111111111").assertIsDisplayed()
  }

  @Test
  fun typingInTheOtpFieldShouldUpdateTheOtp() {
    setContent()

    composeRule.onNodeWithTag(ENTER_OTP_FIELD_TEST_TAG).performTextInput("123456")

    assertThat(otp.text).isEqualTo("123456")
  }

  @Test
  fun onlyDigitsUpToTheOtpLengthShouldBeAccepted() {
    setContent()

    composeRule.onNodeWithTag(ENTER_OTP_FIELD_TEST_TAG).performTextInput("12a34-5678")

    assertThat(otp.text).isEqualTo("123456")
  }

  @Test
  fun pressingDoneOnTheKeyboardShouldSubmitTheOtp() {
    setContent()

    composeRule.onNodeWithTag(ENTER_OTP_FIELD_TEST_TAG).performImeAction()

    assertThat(otpDoneActions).isEqualTo(1)
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    setContent()

    composeRule.onNodeWithTag(ENTER_OTP_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnResendSmsShouldNotifyTheScreen() {
    setContent()

    composeRule.onNodeWithTag(ENTER_OTP_RESEND_SMS_TEST_TAG).performClick()

    assertThat(resendSmsClicks).isEqualTo(1)
  }

  @Test
  fun whenOtpEntryIsLockedThenTheTimerShouldBeShownInsteadOfTheOtpField() {
    setContent(isOtpEntryLocked = true, timeRemainingTillUnlock = "13:25")

    composeRule.onNodeWithTag(ENTER_OTP_LOCKED_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText("13:25").assertIsDisplayed()
    composeRule.onNodeWithTag(ENTER_OTP_FIELD_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theErrorMessageShouldBeShown() {
    setContent(errorMessage = "Incorrect code, please try again")

    composeRule.onNodeWithTag(ENTER_OTP_ERROR_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun whenValidatingTheOtpThenTheProgressShouldBeShownAndTheOtpEntryHidden() {
    setContent(showProgress = true)

    composeRule.onNodeWithTag(ENTER_OTP_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(ENTER_OTP_RESEND_SMS_TEST_TAG).assertIsNotDisplayed()
  }

  private fun setContent(
      isOtpEntryLocked: Boolean = false,
      timeRemainingTillUnlock: String = "",
      errorMessage: String? = null,
      showProgress: Boolean = false
  ) {
    composeRule.setContent {
      SimpleTheme {
        EnterOtpScreenView(
            phoneNumber = "+91 1111111111",
            otp = otp,
            otpLength = 6,
            isOtpEntryLocked = isOtpEntryLocked,
            timeRemainingTillUnlock = timeRemainingTillUnlock,
            errorMessage = errorMessage,
            showSmsSentMessage = false,
            showProgress = showProgress,
            showResendSmsButton = true,
            requestKeyboard = false,
            onKeyboardRequested = {},
            onBackClick = { backClicks++ },
            onOtpChange = { otp = it },
            onOtpDone = { otpDoneActions++ },
            onResendSmsClick = { resendSmsClicks++ }
        )
      }
    }
  }
}
