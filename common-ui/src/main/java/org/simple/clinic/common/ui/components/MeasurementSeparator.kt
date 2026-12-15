package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun MeasurementSeparator(modifier: Modifier = Modifier) {
  Text(
      modifier = modifier.padding(horizontal = dimensionResource(R.dimen.spacing_8)),
      text = "/",
      style = SimpleTheme.typography.material.h3,
      color = SimpleTheme.colors.material.onSurface.copy(alpha = 0.34f)
  )
}

@Preview
@Composable
private fun MeasurementSeparatorPreview() {
  SimpleTheme {
    Surface {
      Row {
        MeasurementTextField(
            modifier = Modifier.alignByBaseline(),
            value = TextFieldValue("120"),
            onValueChange = {}
        )

        MeasurementSeparator(modifier = Modifier.alignByBaseline())

        MeasurementTextField(
            modifier = Modifier.alignByBaseline(),
            value = TextFieldValue("80"),
            onValueChange = {}
        )
      }
    }
  }
}

@Preview
@Composable
private fun MeasurementSeparatorLongTextPreview() {
  SimpleTheme {
    Surface {
      Row {
        MeasurementTextField(
            modifier = Modifier.alignByBaseline(),
            value = TextFieldValue("1234567"),
            onValueChange = {}
        )

        MeasurementSeparator(modifier = Modifier.alignByBaseline())

        MeasurementTextField(
            modifier = Modifier.alignByBaseline(),
            value = TextFieldValue("7654321"),
            onValueChange = {}
        )
      }
    }
  }
}
