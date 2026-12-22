package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.ui.theme.SimpleTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun FilledButtonWithFrame(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonFrameDefaults.ContentPadding,
    content: @Composable () -> Unit,
) {
  ButtonFrame(
      modifier = modifier,
      contentPadding = contentPadding
  ) {
    FilledButton(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { testTagsAsResourceId = true }
            .testTag(testTag),
        enabled = enabled,
        onClick = onClick,
    ) {
      content()
    }
  }
}

@Preview
@Composable
private fun FilledButtonWithFramePreview() {
  SimpleTheme {
    FilledButtonWithFrame(
        onClick = {
          // no-op
        }
    ) {
      Text(text = "DONE")
    }
  }
}
