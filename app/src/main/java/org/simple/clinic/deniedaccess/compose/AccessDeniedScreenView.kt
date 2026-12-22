package org.simple.clinic.deniedaccess.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val ACCESS_DENIED_USER_NAME_TEST_TAG = "ACCESS_DENIED_USER_NAME"

private val DescriptionLineHeight = 22.sp

@Composable
fun AccessDeniedScreenView(
    fullName: String,
    modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.spacing_192))
            .background(SimpleTheme.colors.toolbarPrimary)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_64),
                  end = dimensionResource(R.dimen.spacing_24),
                  bottom = dimensionResource(R.dimen.spacing_24)
              )
              .testTag(ACCESS_DENIED_USER_NAME_TEST_TAG),
          text = fullName,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.onToolbarPrimary
      )

      Card(
          modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = dimensionResource(R.dimen.spacing_16)),
          shape = RoundedCornerShape(dimensionResource(R.dimen.spacing_2))
      ) {
        Column(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.spacing_32),
                vertical = dimensionResource(R.dimen.spacing_24)
            )
        ) {
          Text(
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = dimensionResource(R.dimen.spacing_12)),
              text = stringResource(R.string.accessdeniedscreen_title_access_denied),
              style = SimpleTheme.typography.material.h6,
              color = SimpleTheme.colors.material.onSurface
          )

          Text(
              modifier = Modifier.fillMaxWidth(),
              text = stringResource(R.string.accessdeniedscreen_description),
              style = SimpleTheme.typography.material.body2.copy(lineHeight = DescriptionLineHeight),
              color = SimpleTheme.colors.onSurface67
          )
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun AccessDeniedScreenViewPreview() {
  SimpleTheme {
    AccessDeniedScreenView(fullName = "Anish Acharya")
  }
}

@Preview(showBackground = true, locale = "bn-rBD")
@Composable
private fun AccessDeniedScreenViewLongTextPreview() {
  SimpleTheme {
    AccessDeniedScreenView(fullName = "Gangadhar Vidyadhar Mayadhar Omkarnath Shastri")
  }
}
