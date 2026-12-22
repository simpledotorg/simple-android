package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SimpleTheme.colors.onSurface67,
    contentPadding: PaddingValues = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_16)),
) {
  Text(
      modifier = modifier
          .fillMaxWidth()
          .padding(contentPadding),
      text = text.uppercase(),
      style = SimpleTheme.typography.tag,
      color = color
  )
}

@Preview
@Composable
private fun SectionHeaderPreview() {
  SimpleTheme {
    Surface {
      SectionHeader(text = "All facilities")
    }
  }
}
