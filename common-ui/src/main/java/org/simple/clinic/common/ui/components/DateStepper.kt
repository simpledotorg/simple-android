package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun DateStepper(
    painter: Painter,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  IconButton(
      modifier = modifier.size(dimensionResource(R.dimen.spacing_56)),
      enabled = enabled,
      onClick = onClick
  ) {
    Icon(
        painter = painter,
        contentDescription = null,
        tint = if (enabled) {
          SimpleTheme.colors.material.primary
        } else {
          colorResource(R.color.color_on_surface_34)
        }
    )
  }
}

@Preview
@Composable
private fun DateStepperPreview() {
  SimpleTheme {
    Surface {
      Row(verticalAlignment = Alignment.CenterVertically) {
        DateStepper(
            painter = rememberVectorPainter(Icons.Outlined.RemoveCircleOutline),
            enabled = false,
            onClick = {}
        )

        Text(text = "4 weeks")

        DateStepper(
            painter = rememberVectorPainter(Icons.Outlined.AddCircleOutline),
            enabled = true,
            onClick = {}
        )
      }
    }
  }
}

@Preview
@Composable
private fun DateStepperLongTextPreview() {
  SimpleTheme {
    Surface {
      Row(verticalAlignment = Alignment.CenterVertically) {
        DateStepper(
            painter = rememberVectorPainter(Icons.Outlined.RemoveCircleOutline),
            enabled = true,
            onClick = {}
        )

        Text(
            modifier = Modifier.weight(1f),
            text = "A really long time to appointment label that wraps onto the next line"
        )

        DateStepper(
            painter = rememberVectorPainter(Icons.Outlined.AddCircleOutline),
            enabled = true,
            onClick = {}
        )
      }
    }
  }
}
