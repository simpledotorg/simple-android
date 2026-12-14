package org.simple.clinic.registration.name.compose

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButtonWithFrame
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.compose.RegistrationBackButton
import org.simple.clinic.registration.compose.RegistrationCard
import org.simple.clinic.registration.compose.RegistrationTextField

const val FULL_NAME_TEST_TAG = "REGISTRATION_FULL_NAME"
const val FULL_NAME_ERROR_TEST_TAG = "REGISTRATION_FULL_NAME_ERROR"
const val FULL_NAME_NEXT_BUTTON_TEST_TAG = "REGISTRATION_FULL_NAME_NEXT"
const val FULL_NAME_BACK_BUTTON_TEST_TAG = "REGISTRATION_FULL_NAME_BACK"

@Composable
fun RegistrationNameScreenView(
    fullName: TextFieldValue,
    errorMessage: String?,
    onFullNameChange: (TextFieldValue) -> Unit,
    onBackClick: () -> Unit,
    onDoneClick: () -> Unit,
) {
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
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
            .zIndex(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Image(
          modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_40)),
          painter = painterResource(R.drawable.logo_large),
          contentDescription = null
      )

      RegistrationCard(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_44),
                  end = dimensionResource(R.dimen.spacing_24)
              )
      ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(durationMillis = 200))
                .padding(dimensionResource(R.dimen.spacing_24)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
              text = stringResource(R.string.registrationname_name_label),
              style = SimpleTheme.typography.material.h6,
              color = Color.Black
          )

          RegistrationTextField(
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(
                      top = dimensionResource(R.dimen.spacing_24),
                      bottom = dimensionResource(R.dimen.spacing_12)
                  )
                  .focusRequester(focusRequester)
                  .testTag(FULL_NAME_TEST_TAG),
              value = fullName,
              onValueChange = onFullNameChange,
              textAlign = TextAlign.Center,
              keyboardOptions = KeyboardOptions(
                  capitalization = KeyboardCapitalization.Words,
                  keyboardType = KeyboardType.Text,
                  imeAction = ImeAction.Done
              ),
              keyboardActions = KeyboardActions(onDone = { onDoneClick() })
          )

          Text(
              text = stringResource(R.string.registrationname_name_and_role_hint),
              style = SimpleTheme.typography.material.body2,
              color = SimpleTheme.colors.onSurface67
          )

          if (errorMessage != null) {
            Text(
                modifier = Modifier
                    .padding(
                        top = dimensionResource(R.dimen.spacing_8),
                        bottom = dimensionResource(R.dimen.spacing_12)
                    )
                    .testTag(FULL_NAME_ERROR_TEST_TAG),
                text = errorMessage,
                textAlign = TextAlign.Center,
                style = SimpleTheme.typography.material.body2,
                color = SimpleTheme.colors.material.error
            )
          }
        }
      }
    }

    RegistrationBackButton(
        modifier = Modifier
            .statusBarsPadding()
            .testTag(FULL_NAME_BACK_BUTTON_TEST_TAG),
        onClick = onBackClick
    )

    FilledButtonWithFrame(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth(),
        testTag = FULL_NAME_NEXT_BUTTON_TEST_TAG,
        onClick = onDoneClick
    ) {
      Text(text = stringResource(R.string.registrationname_next).uppercase())
    }
  }
}

@Preview
@Composable
private fun RegistrationNameScreenViewPreview() {
  SimpleTheme {
    RegistrationNameScreenView(
        fullName = TextFieldValue("Anish Acharya"),
        errorMessage = null,
        onFullNameChange = {},
        onBackClick = {},
        onDoneClick = {}
    )
  }
}

@Preview
@Composable
private fun RegistrationNameScreenViewLongErrorPreview() {
  SimpleTheme {
    RegistrationNameScreenView(
        fullName = TextFieldValue(""),
        errorMessage = "A really long error message to test wrapping when the translated text does not fit on a single line of the card.",
        onFullNameChange = {},
        onBackClick = {},
        onDoneClick = {}
    )
  }
}
