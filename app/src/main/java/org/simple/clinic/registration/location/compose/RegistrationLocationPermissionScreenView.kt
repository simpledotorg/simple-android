package org.simple.clinic.registration.location.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme

const val LOCATION_PERMISSION_ALLOW_ACCESS_TEST_TAG = "REGISTRATION_LOCATION_ALLOW_ACCESS"
const val LOCATION_PERMISSION_SKIP_TEST_TAG = "REGISTRATION_LOCATION_SKIP"
const val LOCATION_PERMISSION_BACK_BUTTON_TEST_TAG = "REGISTRATION_LOCATION_BACK"
const val LOCATION_PERMISSION_ILLUSTRATION_TEST_TAG = "REGISTRATION_LOCATION_ILLUSTRATION"

@Composable
fun RegistrationLocationPermissionScreenView(
    onBackClick: () -> Unit,
    onSkipClick: () -> Unit,
    onAllowAccessClick: () -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize()) {
    Image(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.Center)
            .testTag(LOCATION_PERMISSION_ILLUSTRATION_TEST_TAG),
        painter = painterResource(R.drawable.illustration_location),
        contentDescription = null,
        contentScale = ContentScale.FillWidth
    )

    TopAppBar(
        modifier = Modifier.align(Alignment.TopCenter),
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(LOCATION_PERMISSION_BACK_BUTTON_TEST_TAG),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null
            )
          }
        },
        title = {
          Text(
              text = stringResource(R.string.registrationlocation_screen_title),
              maxLines = 1
          )
        },
        actions = {
          SkipButton(onClick = onSkipClick)
        }
    )

    PermissionRationale(
        modifier = Modifier.align(Alignment.BottomCenter),
        onAllowAccessClick = onAllowAccessClick
    )
  }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun SkipButton(onClick: () -> Unit) {
  Surface(
      modifier = Modifier
          .padding(end = dimensionResource(R.dimen.spacing_16))
          .testTag(LOCATION_PERMISSION_SKIP_TEST_TAG),
      onClick = onClick,
      shape = SimpleTheme.shapes.small,
      color = colorResource(R.color.black_24),
      contentColor = SimpleTheme.colors.material.onPrimary
  ) {
    Text(
        modifier = Modifier.padding(
            horizontal = dimensionResource(R.dimen.spacing_8),
            vertical = dimensionResource(R.dimen.spacing_4)
        ),
        text = stringResource(R.string.registrationlocation_skip_permission).uppercase(),
        style = SimpleTheme.typography.material.button
    )
  }
}

@Composable
private fun PermissionRationale(
    modifier: Modifier = Modifier,
    onAllowAccessClick: () -> Unit,
) {
  Card(
      modifier = modifier.fillMaxWidth(),
      shape = RoundedCornerShape(
          topStart = dimensionResource(R.dimen.spacing_4),
          topEnd = dimensionResource(R.dimen.spacing_4)
      ),
      backgroundColor = SimpleTheme.colors.material.surface,
      elevation = dimensionResource(R.dimen.spacing_1)
  ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(vertical = dimensionResource(R.dimen.spacing_24)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
          text = stringResource(R.string.registrationlocation_permission_rationale_title),
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.material.onSurface
      )

      Text(
          modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_12)),
          text = stringResource(R.string.registrationlocation_permission_rationale_description),
          style = SimpleTheme.typography.material.subtitle1,
          color = SimpleTheme.colors.onSurface67,
          textAlign = TextAlign.Start
      )

      FilledButton(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_24),
                  end = dimensionResource(R.dimen.spacing_16)
              )
              .testTag(LOCATION_PERMISSION_ALLOW_ACCESS_TEST_TAG),
          icon = {
            Icon(
                painter = painterResource(R.drawable.ic_my_location_24dp),
                contentDescription = null
            )
          },
          onClick = onAllowAccessClick
      ) {
        Text(text = stringResource(R.string.registrationlocation_allow_access).uppercase())
      }
    }
  }
}

@Preview
@Composable
private fun RegistrationLocationPermissionScreenViewPreview() {
  SimpleTheme {
    RegistrationLocationPermissionScreenView(
        onBackClick = {},
        onSkipClick = {},
        onAllowAccessClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun RegistrationLocationPermissionScreenViewLongTextPreview() {
  SimpleTheme {
    RegistrationLocationPermissionScreenView(
        onBackClick = {},
        onSkipClick = {},
        onAllowAccessClick = {}
    )
  }
}
