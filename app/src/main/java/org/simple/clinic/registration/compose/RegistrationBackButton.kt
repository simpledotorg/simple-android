package org.simple.clinic.registration.compose

import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun RegistrationBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = dimensionResource(R.dimen.spacing_56),
    tint: Color = Color.Unspecified,
) {
  IconButton(
      modifier = modifier.size(size),
      onClick = onClick
  ) {
    Icon(
        painter = painterResource(R.drawable.ic_arrow_back_24dp),
        contentDescription = null,
        tint = tint
    )
  }
}

@Preview
@Composable
private fun RegistrationBackButtonPreview() {
  SimpleTheme {
    RegistrationBackButton(onClick = {})
  }
}
