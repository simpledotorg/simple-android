package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.theme.withTextViewMetrics

@Composable
fun SheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    descriptionColor: Color = SimpleTheme.colors.material.onSurface,
    titleTestTag: String = "",
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_24)
            )
            .testTag(titleTestTag),
        text = title,
        style = SimpleTheme.typography.material.h6.withTextViewMetrics(),
        color = SimpleTheme.colors.material.onSurface
    )

    if (description != null) {
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_8),
                  end = dimensionResource(R.dimen.spacing_24)
              ),
          text = description,
          style = SimpleTheme.typography.material.body1.withTextViewMetrics(),
          color = descriptionColor
      )
    }
  }
}

@Preview
@Composable
private fun SheetHeaderPreview() {
  SimpleTheme {
    Surface {
      SheetHeader(
          title = "Select blood sugar type",
          description = "Choose the type of blood sugar measurement"
      )
    }
  }
}
