package org.simple.clinic.enterotp.compose

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import org.simple.clinic.common.ui.components.KeyboardRequestEffect
import org.simple.clinic.common.ui.components.PinEntryField

const val ENTER_OTP_BACK_TEST_TAG = "ENTER_OTP_BACK"
const val ENTER_OTP_FIELD_TEST_TAG = "ENTER_OTP_FIELD"
const val ENTER_OTP_LOCKED_TEST_TAG = "ENTER_OTP_LOCKED"
const val ENTER_OTP_ERROR_TEST_TAG = "ENTER_OTP_ERROR"
const val ENTER_OTP_SMS_SENT_TEST_TAG = "ENTER_OTP_SMS_SENT"
const val ENTER_OTP_PROGRESS_TEST_TAG = "ENTER_OTP_PROGRESS"
const val ENTER_OTP_RESEND_SMS_TEST_TAG = "ENTER_OTP_RESEND_SMS"


@Composable
fun EnterOtpScreenView(
    phoneNumber: String,
    otp: TextFieldValue,
    otpLength: Int,
    isOtpEntryLocked: Boolean,
    timeRemainingTillUnlock: String,
    errorMessage: String?,
    showSmsSentMessage: Boolean,
    showProgress: Boolean,
    showResendSmsButton: Boolean,
    requestKeyboard: Boolean,
    onKeyboardRequested: () -> Unit,
    onBackClick: () -> Unit,
    onOtpChange: (TextFieldValue) -> Unit,
    onOtpDone: () -> Unit,
    onResendSmsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Header(
        phoneNumber = phoneNumber,
        onBackClick = onBackClick
    )

    Box(modifier = Modifier.fillMaxWidth()) {
      Box(
          modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .background(SimpleTheme.colors.toolbarPrimary)
      )

      Card(
          modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = dimensionResource(R.dimen.spacing_24)),
          shape = RoundedCornerShape(2.dp)
      ) {
        Box(modifier = Modifier.animateContentSize()) {
          OtpEntryContainer(
              modifier = Modifier.invisibleIf(showProgress),
              otp = otp,
              otpLength = otpLength,
              isOtpEntryLocked = isOtpEntryLocked,
              timeRemainingTillUnlock = timeRemainingTillUnlock,
              errorMessage = errorMessage,
              showSmsSentMessage = showSmsSentMessage,
              showResendSmsButton = showResendSmsButton,
              requestKeyboard = requestKeyboard,
              onKeyboardRequested = onKeyboardRequested,
              onOtpChange = onOtpChange,
              onOtpDone = onOtpDone,
              onResendSmsClick = onResendSmsClick
          )

          if (showProgress) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag(ENTER_OTP_PROGRESS_TEST_TAG)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun Header(
    phoneNumber: String,
    onBackClick: () -> Unit,
) {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .background(SimpleTheme.colors.toolbarPrimary)
          .statusBarsPadding()
          .padding(bottom = dimensionResource(R.dimen.spacing_16)),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    IconButton(
        modifier = Modifier
            .align(Alignment.Start)
            .padding(dimensionResource(R.dimen.spacing_4))
            .testTag(ENTER_OTP_BACK_TEST_TAG),
        onClick = onBackClick
    ) {
      Icon(
          painter = painterResource(R.drawable.ic_arrow_back_24dp),
          contentDescription = null,
          tint = SimpleTheme.colors.onToolbarPrimary
      )
    }

    Text(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_4)),
        text = stringResource(R.string.enterotp_check_sms_sent_to),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = SimpleTheme.typography.material.body2,
        color = colorResource(R.color.white_72)
    )

    Text(
        text = phoneNumber,
        style = SimpleTheme.typography.h6Numeric,
        color = SimpleTheme.colors.onToolbarPrimary
    )
  }
}

@Composable
private fun OtpEntryContainer(
    otp: TextFieldValue,
    otpLength: Int,
    isOtpEntryLocked: Boolean,
    timeRemainingTillUnlock: String,
    errorMessage: String?,
    showSmsSentMessage: Boolean,
    showResendSmsButton: Boolean,
    requestKeyboard: Boolean,
    onKeyboardRequested: () -> Unit,
    onOtpChange: (TextFieldValue) -> Unit,
    onOtpDone: () -> Unit,
    onResendSmsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(
              start = dimensionResource(R.dimen.spacing_24),
              top = dimensionResource(R.dimen.spacing_24),
              end = dimensionResource(R.dimen.spacing_24),
              bottom = dimensionResource(R.dimen.spacing_12)
          ),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        text = stringResource(R.string.enterotp_enter_verification_code),
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    if (isOtpEntryLocked) {
      OtpEntryLocked(
          modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_24)),
          timeRemainingTillUnlock = timeRemainingTillUnlock
      )
    } else {
      val otpFocusRequester = remember { FocusRequester() }
      KeyboardRequestEffect(
          requestKeyboard = requestKeyboard,
          focusRequester = otpFocusRequester,
          onKeyboardRequested = onKeyboardRequested
      )
      PinEntryField(
          modifier = Modifier
              .padding(top = dimensionResource(R.dimen.spacing_24))
              .focusRequester(otpFocusRequester)
              .testTag(ENTER_OTP_FIELD_TEST_TAG),
          value = otp.text,
          onValueChange = { newOtp -> onOtpChange(TextFieldValue(text = newOtp, selection = TextRange(newOtp.length))) },
          length = otpLength,
          masked = false,
          keyboardActions = KeyboardActions(onDone = { onOtpDone() })
      )
    }

    if (errorMessage != null) {
      Text(
          modifier = Modifier.testTag(ENTER_OTP_ERROR_TEST_TAG),
          text = errorMessage,
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.material.error
      )
    }

    if (showSmsSentMessage) {
      Text(
          modifier = Modifier.testTag(ENTER_OTP_SMS_SENT_TEST_TAG),
          text = stringResource(R.string.enterotp_sms_sent),
          style = SimpleTheme.typography.material.body2,
          color = colorResource(R.color.simple_green_600)
      )
    }

    if (showResendSmsButton) {
      TextButton(
          modifier = Modifier
              .padding(top = dimensionResource(R.dimen.spacing_8))
              .testTag(ENTER_OTP_RESEND_SMS_TEST_TAG),
          onClick = onResendSmsClick
      ) {
        Text(
            text = stringResource(R.string.enterotp_resend_sms).uppercase(),
            style = SimpleTheme.typography.material.button
        )
      }
    }
  }
}

@Composable
private fun OtpEntryLocked(
    timeRemainingTillUnlock: String,
    modifier: Modifier = Modifier,
) {
  val shape = SimpleTheme.shapes.small

  Column(
      modifier = modifier
          .fillMaxWidth()
          .border(width = dimensionResource(R.dimen.spacing_2), color = SimpleTheme.colors.onSurface11, shape = shape)
          .padding(dimensionResource(R.dimen.spacing_16))
          .testTag(ENTER_OTP_LOCKED_TEST_TAG),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        text = stringResource(R.string.enterotp_try_again_after),
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)),
        text = timeRemainingTillUnlock,
        style = SimpleTheme.typography.h5Numeric,
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

private fun Modifier.invisibleIf(invisible: Boolean): Modifier = layout { measurable, constraints ->
  val placeable = measurable.measure(constraints)
  layout(placeable.width, placeable.height) {
    if (!invisible) {
      placeable.place(0, 0)
    }
  }
}

@Preview
@Composable
private fun EnterOtpScreenViewPreview() {
  SimpleTheme {
    EnterOtpScreenView(
        phoneNumber = "+91 1111111111",
        otp = TextFieldValue("123", selection = TextRange(3)),
        otpLength = 6,
        isOtpEntryLocked = false,
        timeRemainingTillUnlock = "",
        errorMessage = null,
        showSmsSentMessage = true,
        showProgress = false,
        showResendSmsButton = true,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onBackClick = {},
        onOtpChange = {},
        onOtpDone = {},
        onResendSmsClick = {}
    )
  }
}

@Preview
@Composable
private fun EnterOtpScreenViewLockedPreview() {
  SimpleTheme {
    EnterOtpScreenView(
        phoneNumber = "+91 1111111111",
        otp = TextFieldValue(""),
        otpLength = 6,
        isOtpEntryLocked = true,
        timeRemainingTillUnlock = "13:25",
        errorMessage = "You have made 5 incorrect attempts",
        showSmsSentMessage = false,
        showProgress = false,
        showResendSmsButton = false,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onBackClick = {},
        onOtpChange = {},
        onOtpDone = {},
        onResendSmsClick = {}
    )
  }
}

@Preview
@Composable
private fun EnterOtpScreenViewLongTextPreview() {
  SimpleTheme {
    EnterOtpScreenView(
        phoneNumber = "+880 01711111111",
        otp = TextFieldValue("123456", selection = TextRange(6)),
        otpLength = 6,
        isOtpEntryLocked = false,
        timeRemainingTillUnlock = "",
        errorMessage = "ভুল কোড, অনুগ্রহ করে আবার চেষ্টা করুন। আপনার আর মাত্র ২ বার চেষ্টা করার সুযোগ আছে।",
        showSmsSentMessage = false,
        showProgress = false,
        showResendSmsButton = true,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onBackClick = {},
        onOtpChange = {},
        onOtpDone = {},
        onResendSmsClick = {}
    )
  }
}
