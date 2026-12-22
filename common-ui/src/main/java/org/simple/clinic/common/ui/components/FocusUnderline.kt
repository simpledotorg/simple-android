package org.simple.clinic.common.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.dimensionResource
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

private const val UNFOCUSED_INDICATOR_ALPHA = 0.42f

@Composable
fun Modifier.focusUnderline(isFocused: Boolean): Modifier {
  val indicatorColor = if (isFocused) {
    SimpleTheme.colors.material.primary
  } else {
    SimpleTheme.colors.material.onSurface.copy(alpha = UNFOCUSED_INDICATOR_ALPHA)
  }
  val indicatorWidth = if (isFocused) {
    dimensionResource(R.dimen.spacing_2)
  } else {
    dimensionResource(R.dimen.spacing_1)
  }

  return drawBehind {
    val strokeWidth = indicatorWidth.toPx()
    val y = size.height - strokeWidth / 2
    drawLine(
        color = indicatorColor,
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = strokeWidth
    )
  }
}
