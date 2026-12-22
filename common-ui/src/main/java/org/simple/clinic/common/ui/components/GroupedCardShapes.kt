package org.simple.clinic.common.ui.components

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.runtime.Composable
import org.simple.clinic.common.ui.theme.SimpleTheme

object GroupedCardShapes {

  val top: CornerBasedShape
    @Composable
    get() = SimpleTheme.shapes.medium.copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize)

  val bottom: CornerBasedShape
    @Composable
    get() = SimpleTheme.shapes.medium.copy(topStart = ZeroCornerSize, topEnd = ZeroCornerSize)
}
