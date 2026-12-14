package org.simple.clinic.monthlyreports.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun MonthlyReportsButtonFrame(
    text: String,
    buttonTestTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Box(
      modifier = modifier
          .fillMaxWidth()
          .background(SimpleTheme.colors.material.primaryVariant)
          .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
          .padding(dimensionResource(R.dimen.spacing_12))
  ) {
    FilledButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_8))
            .testTag(buttonTestTag),
        onClick = onClick
    ) {
      Text(text = text.uppercase())
    }
  }
}

@Preview
@Composable
private fun MonthlyReportsButtonFramePreview() {
  SimpleTheme {
    MonthlyReportsButtonFrame(
        text = stringResource(R.string.reports_done),
        buttonTestTag = "",
        onClick = {}
    )
  }
}

@Preview
@Composable
private fun MonthlyReportsButtonFrameLongTextPreview() {
  SimpleTheme {
    MonthlyReportsButtonFrame(
        text = "A very long button label that might not fit on a single line of the screen",
        buttonTestTag = "",
        onClick = {}
    )
  }
}
