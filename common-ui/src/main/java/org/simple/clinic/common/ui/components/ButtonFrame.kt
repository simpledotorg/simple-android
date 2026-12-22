package org.simple.clinic.common.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleGreenTheme
import org.simple.clinic.common.ui.theme.SimpleTheme

object ButtonFrameDefaults {
  val NoWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0)

  val ContentPadding: PaddingValues
    @Composable
    get() = PaddingValues(dimensionResource(R.dimen.spacing_12))
}

@Composable
fun ButtonFrame(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SimpleTheme.colors.material.primaryVariant,
    windowInsets: WindowInsets = WindowInsets.navigationBars.union(WindowInsets.ime),
    contentPadding: PaddingValues = ButtonFrameDefaults.ContentPadding,
    elevation: Dp = dimensionResource(R.dimen.spacing_0),
    content: @Composable ColumnScope.() -> Unit,
) {
  val shadowModifier = if (elevation > dimensionResource(R.dimen.spacing_0)) Modifier.shadow(elevation) else Modifier

  Column(
      modifier = modifier
          .fillMaxWidth()
          .then(shadowModifier)
          .background(backgroundColor)
          .windowInsetsPadding(windowInsets)
          .padding(contentPadding),
      content = content
  )
}

@Preview
@Composable
private fun ButtonFramePreview() {
  SimpleTheme {
    ButtonFrame {
      FilledButton(
          modifier = Modifier.fillMaxWidth(),
          onClick = {}
      ) {
        Text(text = "SAVE")
      }
    }
  }
}

@Preview
@Composable
private fun ButtonFrameWithTwoButtonsPreview() {
  SimpleTheme {
    ButtonFrame {
      Row {
        SimpleGreenTheme {
          FilledButton(
              modifier = Modifier.weight(1f),
              onClick = {}
          ) {
            Text(text = "TELECONSULT")
          }
        }
        Spacer(modifier = Modifier.width(16.dp))
        FilledButton(
            modifier = Modifier.weight(1f),
            onClick = {}
        ) {
          Text(text = "DONE")
        }
      }
    }
  }
}

@Preview
@Composable
private fun ButtonFrameInProgressPreview() {
  SimpleTheme {
    ButtonFrame(windowInsets = ButtonFrameDefaults.NoWindowInsets) {
      ProgressFilledButton(
          modifier = Modifier.fillMaxWidth(),
          isInProgress = true,
          onClick = {}
      ) {
        Text(text = "SAVE")
      }
    }
  }
}
