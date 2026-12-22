package org.simple.clinic.common.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun SimpleCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
  Card(
      modifier = modifier,
      shape = SimpleTheme.shapes.small
  ) {
    Column(content = content)
  }
}

@Composable
fun CardOverToolbarBand(
    modifier: Modifier = Modifier,
    bandHeight: Dp = dimensionResource(R.dimen.spacing_48),
    horizontalPadding: Dp = dimensionResource(R.dimen.spacing_24),
    content: @Composable ColumnScope.() -> Unit,
) {
  Box(modifier = modifier.fillMaxWidth()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(bandHeight)
            .background(SimpleTheme.colors.toolbarPrimary)
    )

    SimpleCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
        content = content
    )
  }
}

@Preview
@Composable
private fun CardOverToolbarBandPreview() {
  SimpleTheme {
    CardOverToolbarBand {
      Text(
          modifier = Modifier.padding(dimensionResource(R.dimen.spacing_24)),
          text = "Enter your 4-digit PIN"
      )
    }
  }
}

@Preview
@Composable
private fun SimpleCardPreview() {
  SimpleTheme {
    SimpleCard {
      Text(
          modifier = Modifier.padding(dimensionResource(R.dimen.spacing_24)),
          text = "Card content"
      )
    }
  }
}
