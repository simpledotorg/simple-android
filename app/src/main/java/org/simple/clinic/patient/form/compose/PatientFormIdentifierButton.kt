package org.simple.clinic.patient.form.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.theme.SimpleTheme

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun PatientFormIdentifierButton(
    text: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topPadding: Dp = dimensionResource(R.dimen.spacing_8),
) {
  CompositionLocalProvider(LocalMinimumInteractiveComponentEnforcement provides false) {
    TextButton(
        modifier = modifier
            .padding(top = topPadding)
            .defaultMinSize(minHeight = dimensionResource(R.dimen.spacing_32)),
        contentPadding = PaddingValues(
            start = dimensionResource(R.dimen.spacing_0),
            top = dimensionResource(R.dimen.spacing_4),
            end = dimensionResource(R.dimen.spacing_0),
            bottom = dimensionResource(R.dimen.spacing_4)
        ),
        onClick = onClick
    ) {
      Icon(
          painter = painterResource(iconRes),
          contentDescription = null
      )
      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
      Text(
          text = text.uppercase(),
          style = SimpleTheme.typography.material.button
      )
    }
  }
}


@Preview
@Composable
private fun PatientFormIdentifierButtonPreview() {
  SimpleTheme {
    Surface {
      PatientFormIdentifierButton(
          text = stringResource(R.string.patientedit_add_button),
          iconRes = R.drawable.ic_add_circle_outline_24px,
          onClick = {}
      )
    }
  }
}

@Preview(locale = "bn")
@Composable
private fun PatientFormIdentifierButtonRemovePreview() {
  SimpleTheme {
    Surface {
      PatientFormIdentifierButton(
          text = stringResource(R.string.patientedit_remove_id_button),
          iconRes = R.drawable.ic_highlight_off_24px,
          onClick = {}
      )
    }
  }
}
