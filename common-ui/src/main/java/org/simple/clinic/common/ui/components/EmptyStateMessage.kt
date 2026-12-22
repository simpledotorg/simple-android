package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun EmptyStateMessage(
    title: String,
    message: String,
    topPadding: Dp,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(
              top = topPadding,
              start = dimensionResource(R.dimen.spacing_32),
              end = dimensionResource(R.dimen.spacing_32)
          )
  ) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = title,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.onSurface67
    )
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_12)),
        text = message,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.onSurface67
    )
  }
}

@Preview
@Composable
private fun EmptyStateMessagePreview() {
  SimpleTheme {
    Surface {
      EmptyStateMessage(
          title = "No results found",
          message = "Try searching with a different name or village",
          topPadding = dimensionResource(R.dimen.spacing_64)
      )
    }
  }
}
