package org.simple.clinic.home.help.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme

const val HELP_BACK_BUTTON_TEST_TAG = "HELP_BACK_BUTTON"
const val HELP_NO_CONTENT_TEST_TAG = "HELP_NO_CONTENT"
const val HELP_TRY_AGAIN_BUTTON_TEST_TAG = "HELP_TRY_AGAIN_BUTTON"
const val HELP_PROGRESS_TEST_TAG = "HELP_PROGRESS"

@Composable
fun HelpScreenView(
    showWebView: Boolean,
    showNoContent: Boolean,
    showProgress: Boolean,
    @StringRes errorMessage: Int,
    onBackClick: () -> Unit,
    onTryAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
    webView: @Composable (visible: Boolean) -> Unit = {},
) {
  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(HELP_BACK_BUTTON_TEST_TAG),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null
            )
          }
        },
        title = {
          Text(text = stringResource(R.string.help_title))
        }
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
    ) {
      webView(showWebView)

      if (showNoContent) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag(HELP_NO_CONTENT_TEST_TAG),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
          Text(
              text = stringResource(errorMessage),
              style = SimpleTheme.typography.material.h6,
              color = SimpleTheme.colors.onSurface67
          )

          OutlinedButton(
              modifier = Modifier
                  .testTag(HELP_TRY_AGAIN_BUTTON_TEST_TAG)
                  .fillMaxWidth()
                  .padding(
                      start = dimensionResource(R.dimen.spacing_40),
                      top = dimensionResource(R.dimen.spacing_24),
                      end = dimensionResource(R.dimen.spacing_40)
                  ),
              onClick = onTryAgainClick
          ) {
            Text(text = stringResource(R.string.help_try_again).uppercase())
          }
        }
      }

      if (showProgress) {
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .testTag(HELP_PROGRESS_TEST_TAG)
        )
      }
    }
  }
}

@Preview
@Composable
private fun HelpScreenViewNoContentPreview() {
  SimpleTheme {
    HelpScreenView(
        showWebView = false,
        showNoContent = true,
        showProgress = false,
        errorMessage = R.string.help_no_connection,
        onBackClick = {},
        onTryAgainClick = {}
    )
  }
}

@Preview
@Composable
private fun HelpScreenViewLoadingPreview() {
  SimpleTheme {
    HelpScreenView(
        showWebView = false,
        showNoContent = false,
        showProgress = true,
        errorMessage = R.string.help_no_connection,
        onBackClick = {},
        onTryAgainClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun HelpScreenViewLongTextPreview() {
  SimpleTheme {
    HelpScreenView(
        showWebView = false,
        showNoContent = true,
        showProgress = false,
        errorMessage = R.string.help_something_went_wrong,
        onBackClick = {},
        onTryAgainClick = {}
    )
  }
}
