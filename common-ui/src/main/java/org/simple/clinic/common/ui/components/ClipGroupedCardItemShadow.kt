package org.simple.clinic.common.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

fun Modifier.clipGroupedCardItemShadow(
    shadowExtent: Dp,
    showTopShadow: Boolean = false,
    showBottomShadow: Boolean = false,
): Modifier = this.clip(
    GroupedCardItemShadowClipShape(
        shadowExtent = shadowExtent,
        showTopShadow = showTopShadow,
        showBottomShadow = showBottomShadow
    )
)

private data class GroupedCardItemShadowClipShape(
    private val shadowExtent: Dp,
    private val showTopShadow: Boolean,
    private val showBottomShadow: Boolean,
) : Shape {

  override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
    val extent = with(density) { shadowExtent.toPx() }

    return Outline.Rectangle(
        Rect(
            left = -extent,
            top = if (showTopShadow) -extent else 0f,
            right = size.width + extent,
            bottom = if (showBottomShadow) size.height + extent else size.height
        )
    )
  }
}
