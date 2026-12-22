package org.simple.clinic.common.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.theme.withTextViewMetrics

@Composable
fun SheetOptionItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = SimpleTheme.colors.material.onSurface,
    showDivider: Boolean = false,
    dividerPadding: PaddingValues = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_16)),
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .clickable(onClick = onClick)
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.spacing_24),
                vertical = dimensionResource(R.dimen.spacing_16)
            ),
        text = text,
        style = SimpleTheme.typography.material.body1.withTextViewMetrics(),
        color = color
    )

    if (showDivider) {
      Divider(
          modifier = Modifier.padding(dividerPadding),
          color = SimpleTheme.colors.onSurface11
      )
    }
  }
}

@Preview
@Composable
private fun SheetOptionItemPreview() {
  SimpleTheme {
    Surface {
      Column {
        SheetOptionItem(text = "Random", onClick = {}, showDivider = true)
        SheetOptionItem(text = "Fasting", onClick = {})
      }
    }
  }
}
