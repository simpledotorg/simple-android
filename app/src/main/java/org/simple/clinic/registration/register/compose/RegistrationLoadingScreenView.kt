package org.simple.clinic.registration.register.compose

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.compose.RegistrationBackButton

const val REGISTRATION_LOADING_PROGRESS_TEST_TAG = "REGISTRATION_LOADING_PROGRESS"
const val REGISTRATION_LOADING_ERROR_MESSAGE_TEST_TAG = "REGISTRATION_LOADING_ERROR_MESSAGE"
const val REGISTRATION_LOADING_RETRY_TEST_TAG = "REGISTRATION_LOADING_RETRY"
const val REGISTRATION_LOADING_BACK_BUTTON_TEST_TAG = "REGISTRATION_LOADING_BACK"

data class RegistrationLoadingError(
    val title: String,
    val message: String?,
)

@Composable
fun RegistrationLoadingScreenView(
    error: RegistrationLoadingError?,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
) {
  Crossfade(
      modifier = Modifier.fillMaxSize(),
      targetState = error,
      label = "RegistrationLoadingCrossfade"
  ) { currentError ->
    if (currentError == null) {
      Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
      ) {
        CircularProgressIndicator(modifier = Modifier.testTag(REGISTRATION_LOADING_PROGRESS_TEST_TAG))
      }
    } else {
      RegistrationError(
          error = currentError,
          onBackClick = onBackClick,
          onRetryClick = onRetryClick
      )
    }
  }
}

@Composable
private fun RegistrationError(
    error: RegistrationLoadingError,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize()) {
    RegistrationBackButton(
        modifier = Modifier
            .statusBarsPadding()
            .testTag(REGISTRATION_LOADING_BACK_BUTTON_TEST_TAG),
        tint = SimpleTheme.colors.onSurface67,
        onClick = onBackClick
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(bottom = dimensionResource(R.dimen.spacing_44)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
          text = error.title,
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.onSurface67
      )

      if (error.message != null) {
        Text(
            modifier = Modifier
                .padding(
                    start = dimensionResource(R.dimen.spacing_48),
                    top = dimensionResource(R.dimen.spacing_8),
                    end = dimensionResource(R.dimen.spacing_48)
                )
                .testTag(REGISTRATION_LOADING_ERROR_MESSAGE_TEST_TAG),
            text = error.message,
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.body1,
            color = SimpleTheme.colors.onSurface67
        )
      }

      OutlinedButton(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_40),
                  top = dimensionResource(R.dimen.spacing_24),
                  end = dimensionResource(R.dimen.spacing_40)
              )
              .testTag(REGISTRATION_LOADING_RETRY_TEST_TAG),
          onClick = onRetryClick
      ) {
        Text(text = stringResource(R.string.registrationloader_retry).uppercase())
      }
    }
  }
}

@Preview
@Composable
private fun RegistrationLoadingScreenViewLoadingPreview() {
  SimpleTheme {
    RegistrationLoadingScreenView(
        error = null,
        onBackClick = {},
        onRetryClick = {}
    )
  }
}

@Preview
@Composable
private fun RegistrationLoadingScreenViewNetworkErrorPreview() {
  SimpleTheme {
    RegistrationLoadingScreenView(
        error = RegistrationLoadingError(
            title = stringResource(R.string.registrationloader_error_internet_connection_title),
            message = null
        ),
        onBackClick = {},
        onRetryClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun RegistrationLoadingScreenViewUnexpectedErrorLongTextPreview() {
  SimpleTheme {
    RegistrationLoadingScreenView(
        error = RegistrationLoadingError(
            title = stringResource(R.string.registrationloader_error_unexpected_title),
            message = stringResource(R.string.registrationloader_error_unexpected_message)
        ),
        onBackClick = {},
        onRetryClick = {}
    )
  }
}
