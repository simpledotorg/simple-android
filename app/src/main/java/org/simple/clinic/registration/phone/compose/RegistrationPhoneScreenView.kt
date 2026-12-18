package org.simple.clinic.registration.phone.compose

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButtonWithFrame
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.compose.RegistrationCard
import org.simple.clinic.registration.compose.RegistrationTextField

const val PHONE_NUMBER_TEST_TAG = "REGISTRATION_PHONE_NUMBER"
const val PHONE_ERROR_TEST_TAG = "REGISTRATION_PHONE_ERROR"
const val PHONE_PROGRESS_TEST_TAG = "REGISTRATION_PHONE_PROGRESS"
const val PHONE_NEXT_BUTTON_TEST_TAG = "nextButton"

private const val PHONE_NUMBER_MAX_LENGTH = 10
private const val PHONE_NUMBER_ALLOWED_CHARACTERS = "1234567890"

@Composable
fun RegistrationPhoneScreenView(
    isdCode: String,
    phoneNumber: TextFieldValue,
    errorMessage: String?,
    showProgress: Boolean,
    showNextButton: Boolean,
    onPhoneNumberChange: (TextFieldValue) -> Unit,
    onDoneClick: () -> Unit,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
    keyboardController?.show()
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.spacing_192))
            .background(SimpleTheme.colors.toolbarPrimary)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .zIndex(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Image(
          modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_40)),
          painter = painterResource(R.drawable.logo_large),
          contentDescription = stringResource(R.string.selectcountry_logo_contentdescription)
      )

      RegistrationCard(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_44),
                  end = dimensionResource(R.dimen.spacing_16)
              )
      ) {
        Box {
          Column(
              modifier = Modifier
                  .fillMaxWidth()
                  .animateContentSize(animationSpec = tween(durationMillis = 200))
                  .padding(
                      start = dimensionResource(R.dimen.spacing_24),
                      top = dimensionResource(R.dimen.spacing_24),
                      end = dimensionResource(R.dimen.spacing_24),
                      bottom = dimensionResource(R.dimen.spacing_40)
                  ),
              horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
                text = stringResource(R.string.registrationphone_phone_number_label),
                style = SimpleTheme.typography.material.h6,
                color = Color.Black
            )

            Row(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_24))) {
              RegistrationTextField(
                  value = TextFieldValue(isdCode),
                  onValueChange = {},
                  enabled = false,
                  wrapContentWidth = true
              )

              Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_4)))

              RegistrationTextField(
                  modifier = Modifier
                      .widthIn(min = dimensionResource(R.dimen.spacing_150))
                      .focusRequester(focusRequester)
                      .testTag(PHONE_NUMBER_TEST_TAG),
                  value = phoneNumber,
                  onValueChange = { newValue ->
                    val filteredText = newValue.text
                        .filter { it in PHONE_NUMBER_ALLOWED_CHARACTERS }
                        .take(PHONE_NUMBER_MAX_LENGTH)

                    onPhoneNumberChange(
                        if (filteredText == newValue.text) newValue
                        else TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
                    )
                  },
                  keyboardOptions = KeyboardOptions(
                      keyboardType = KeyboardType.Phone,
                      imeAction = ImeAction.Done
                  ),
                  keyboardActions = KeyboardActions(onDone = { onDoneClick() }),
                  wrapContentWidth = true
              )
            }

            if (errorMessage != null) {
              Text(
                  modifier = Modifier
                      .padding(top = dimensionResource(R.dimen.spacing_8))
                      .testTag(PHONE_ERROR_TEST_TAG),
                  text = errorMessage,
                  textAlign = TextAlign.Center,
                  style = SimpleTheme.typography.material.body2,
                  color = SimpleTheme.colors.material.error
              )
            }
          }

          if (showProgress) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(SimpleTheme.colors.material.surface)
                    .testTag(PHONE_PROGRESS_TEST_TAG),
                contentAlignment = Alignment.Center
            ) {
              CircularProgressIndicator()
            }
          }
        }
      }
    }

    if (showNextButton) {
      FilledButtonWithFrame(
          modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth(),
          testTag = PHONE_NEXT_BUTTON_TEST_TAG,
          onClick = onDoneClick
      ) {
        Text(text = stringResource(R.string.registrationphone_next).uppercase())
      }
    }
  }
}

@Preview
@Composable
private fun RegistrationPhoneScreenViewPreview() {
  SimpleTheme {
    RegistrationPhoneScreenView(
        isdCode = "+91",
        phoneNumber = TextFieldValue("9876543210"),
        errorMessage = null,
        showProgress = false,
        showNextButton = true,
        onPhoneNumberChange = {},
        onDoneClick = {}
    )
  }
}

@Preview
@Composable
private fun RegistrationPhoneScreenViewProgressPreview() {
  SimpleTheme {
    RegistrationPhoneScreenView(
        isdCode = "+880",
        phoneNumber = TextFieldValue("1712345678"),
        errorMessage = null,
        showProgress = true,
        showNextButton = false,
        onPhoneNumberChange = {},
        onDoneClick = {}
    )
  }
}

@Preview
@Composable
private fun RegistrationPhoneScreenViewLongErrorPreview() {
  SimpleTheme {
    RegistrationPhoneScreenView(
        isdCode = "+880",
        phoneNumber = TextFieldValue("17"),
        errorMessage = "A really long error message to test wrapping when the translated text does not fit on a single line of the card.",
        showProgress = false,
        showNextButton = true,
        onPhoneNumberChange = {},
        onDoneClick = {}
    )
  }
}
