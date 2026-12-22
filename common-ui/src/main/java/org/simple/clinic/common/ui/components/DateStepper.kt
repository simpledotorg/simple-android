package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun DateStepperRow(
    label: String,
    decrementPainter: Painter,
    incrementPainter: Painter,
    decrementEnabled: Boolean,
    incrementEnabled: Boolean,
    onDecrementClick: () -> Unit,
    onIncrementClick: () -> Unit,
    modifier: Modifier = Modifier,
    subLabel: String? = null,
    decrementTestTag: String = "",
    incrementTestTag: String = "",
    labelTestTag: String = "",
) {
  val labelPadding = if (subLabel == null) {
    PaddingValues(horizontal = dimensionResource(R.dimen.spacing_8))
  } else {
    PaddingValues(
        start = dimensionResource(R.dimen.date_stepper_label_start_spacing),
        top = dimensionResource(R.dimen.date_stepper_label_top_spacing),
        end = dimensionResource(R.dimen.spacing_8)
    )
  }

  Row(
      modifier = modifier
          .fillMaxWidth()
          .padding(horizontal = dimensionResource(R.dimen.spacing_44)),
      verticalAlignment = if (subLabel == null) Alignment.CenterVertically else Alignment.Top
  ) {
    DateStepper(
        modifier = Modifier.testTag(decrementTestTag),
        painter = decrementPainter,
        enabled = decrementEnabled,
        onClick = onDecrementClick
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .padding(labelPadding)
    ) {
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .testTag(labelTestTag),
          text = label,
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.h4,
          color = SimpleTheme.colors.material.onSurface
      )

      if (subLabel != null) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = subLabel,
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.body1,
            color = SimpleTheme.colors.onSurface67
        )
      }
    }

    DateStepper(
        modifier = Modifier.testTag(incrementTestTag),
        painter = incrementPainter,
        enabled = incrementEnabled,
        onClick = onIncrementClick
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

@Preview
@Composable
private fun DateStepperRowPreview() {
  SimpleTheme {
    Surface {
      DateStepperRow(
          label = "4 weeks",
          decrementPainter = rememberVectorPainter(Icons.Outlined.RemoveCircleOutline),
          incrementPainter = rememberVectorPainter(Icons.Outlined.AddCircleOutline),
          decrementEnabled = true,
          incrementEnabled = true,
          onDecrementClick = {},
          onIncrementClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun DateStepperRowWithSubLabelPreview() {
  SimpleTheme {
    Surface {
      DateStepperRow(
          label = "Tomorrow",
          subLabel = "11-Nov-2026",
          decrementPainter = rememberVectorPainter(Icons.Outlined.RemoveCircleOutline),
          incrementPainter = rememberVectorPainter(Icons.Outlined.AddCircleOutline),
          decrementEnabled = false,
          incrementEnabled = true,
          onDecrementClick = {},
          onIncrementClick = {}
      )
    }
  }
}

@Preview(locale = "bn")
@Composable
private fun DateStepperRowBanglaPreview() {
  SimpleTheme {
    Surface {
      DateStepperRow(
          label = "৪ সপ্তাহ",
          subLabel = "১৯ জানুয়ারি, ২০২৭, মঙ্গলবার",
          decrementPainter = rememberVectorPainter(Icons.Outlined.RemoveCircleOutline),
          incrementPainter = rememberVectorPainter(Icons.Outlined.AddCircleOutline),
          decrementEnabled = true,
          incrementEnabled = true,
          onDecrementClick = {},
          onIncrementClick = {}
      )
    }
  }
}
