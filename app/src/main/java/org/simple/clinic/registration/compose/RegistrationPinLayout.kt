package org.simple.clinic.registration.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.CardOverToolbarBand
import org.simple.clinic.common.ui.components.PinEntryField
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun RegistrationPinLayout(
    onBackClick: () -> Unit,
    backButtonSize: Dp,
    logoTopPadding: Dp,
    logoBottomPadding: Dp,
    modifier: Modifier = Modifier,
    backButtonModifier: Modifier = Modifier,
    cardContent: @Composable ColumnScope.() -> Unit,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(SimpleTheme.colors.toolbarPrimary)
            .statusBarsPadding()
    ) {
      Image(
          modifier = Modifier
              .align(Alignment.TopCenter)
              .padding(top = logoTopPadding, bottom = logoBottomPadding),
          painter = painterResource(R.drawable.logo_large),
          contentDescription = null
      )

      RegistrationBackButton(
          modifier = backButtonModifier.align(Alignment.TopStart),
          size = backButtonSize,
          onClick = onBackClick
      )
    }

    CardOverToolbarBand(content = cardContent)
  }
}

@Preview
@Composable
private fun RegistrationPinLayoutPreview() {
  SimpleTheme {
    RegistrationPinLayout(
        onBackClick = {},
        backButtonSize = dimensionResource(R.dimen.spacing_56),
        logoTopPadding = dimensionResource(R.dimen.spacing_44),
        logoBottomPadding = dimensionResource(R.dimen.spacing_40)
    ) {
      PinEntryField(
          modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .padding(dimensionResource(R.dimen.spacing_24)),
          value = "12",
          onValueChange = {},
          length = 4
      )
    }
  }
}
