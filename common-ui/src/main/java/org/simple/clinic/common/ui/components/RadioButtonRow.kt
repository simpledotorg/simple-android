package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun SimpleRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
  RadioButton(
      modifier = modifier,
      selected = selected,
      onClick = onClick,
      enabled = enabled,
      colors = RadioButtonDefaults.colors(selectedColor = colorResource(R.color.simple_light_blue_500))
  )
}

@Composable
fun RadioButtonRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textStyle: TextStyle = SimpleTheme.typography.material.body1,
    textColor: Color = SimpleTheme.colors.material.onSurface,
    textPadding: PaddingValues = PaddingValues(start = dimensionResource(R.dimen.spacing_16)),
    contentPadding: PaddingValues = PaddingValues(dimensionResource(R.dimen.spacing_0)),
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .heightIn(min = dimensionResource(R.dimen.spacing_48))
          .selectable(
              selected = selected,
              enabled = enabled,
              role = Role.RadioButton,
              onClick = onClick
          )
          .padding(contentPadding),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
        modifier = Modifier.width(dimensionResource(R.dimen.spacing_32)),
        contentAlignment = Alignment.Center
    ) {
      SimpleRadioButton(
          selected = selected,
          onClick = null,
          enabled = enabled
      )
    }
    Text(
        modifier = Modifier
            .weight(1f)
            .padding(textPadding),
        text = text,
        style = textStyle.copy(
            lineHeight = TextUnit.Unspecified,
            platformStyle = PlatformTextStyle(includeFontPadding = true)
        ),
        color = textColor
    )
  }
}

@Preview
@Composable
private fun RadioButtonRowPreview() {
  SimpleTheme {
    Surface {
      Column(modifier = Modifier.selectableGroup()) {
        RadioButtonRow(
            text = "Yes",
            selected = true,
            onClick = {}
        )
        RadioButtonRow(
            text = "No",
            selected = false,
            onClick = {}
        )
      }
    }
  }
}

@Preview
@Composable
private fun RadioButtonRowWithTextPaddingPreview() {
  SimpleTheme {
    Surface {
      RadioButtonRow(
          text = "A really long option that does not fit on a single line and has to wrap to the next one",
          selected = false,
          onClick = {},
          textColor = SimpleTheme.colors.onSurface67,
          textPadding = PaddingValues(dimensionResource(R.dimen.spacing_16))
      )
    }
  }
}
