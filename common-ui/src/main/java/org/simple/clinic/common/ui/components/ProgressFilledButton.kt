package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun ProgressFilledButton(
    isInProgress: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progressModifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
  FilledButton(
      modifier = modifier.then(if (isInProgress) Modifier.inProgress() else Modifier),
      enabled = enabled,
      contentPadding = contentPadding,
      onClick = {
        if (!isInProgress) onClick()
      }
  ) {
    if (isInProgress) {
      CircularProgressIndicator(
          modifier = progressModifier.size(dimensionResource(R.dimen.spacing_24)),
          color = SimpleTheme.colors.material.onPrimary
      )
    } else {
      content()
    }
  }
}

private fun Modifier.inProgress(): Modifier = this
    .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
    .pointerInput(Unit) {
      awaitPointerEventScope {
        while (true) {
          awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
        }
      }
    }

@Preview
@Composable
private fun ProgressFilledButtonPreview() {
  SimpleTheme {
    ProgressFilledButton(
        modifier = Modifier.fillMaxWidth(),
        isInProgress = false,
        onClick = {}
    ) {
      Text(text = "SAVE")
    }
  }
}

@Preview
@Composable
private fun ProgressFilledButtonInProgressPreview() {
  SimpleTheme {
    ProgressFilledButton(
        modifier = Modifier.fillMaxWidth(),
        isInProgress = true,
        onClick = {}
    ) {
      Text(text = "SAVE")
    }
  }
}

@Preview
@Composable
private fun ProgressFilledButtonWithIconPreview() {
  SimpleTheme {
    ProgressFilledButton(
        modifier = Modifier.fillMaxWidth(),
        isInProgress = false,
        onClick = {}
    ) {
      Icon(imageVector = Icons.Filled.Done, contentDescription = null)
      Text(text = "DONE")
    }
  }
}

@Preview
@Composable
private fun ProgressFilledButtonLongTextPreview() {
  SimpleTheme {
    ProgressFilledButton(
        modifier = Modifier.fillMaxWidth(),
        isInProgress = false,
        onClick = {}
    ) {
      Text(text = "A REALLY LONG BUTTON LABEL TO CHECK HOW THE TEXT WRAPS INSIDE THE BUTTON")
    }
  }
}
