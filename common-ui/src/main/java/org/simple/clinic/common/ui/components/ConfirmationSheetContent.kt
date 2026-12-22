package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun ConfirmationSheetContent(
    title: String,
    message: String,
    negativeButtonText: String,
    positiveButtonText: String,
    onNegativeClick: () -> Unit,
    onPositiveClick: () -> Unit,
    modifier: Modifier = Modifier,
    titlePadding: PaddingValues = PaddingValues(top = dimensionResource(R.dimen.spacing_24)),
    messagePadding: PaddingValues = PaddingValues(
        top = dimensionResource(R.dimen.spacing_32),
        bottom = dimensionResource(R.dimen.spacing_24)
    ),
    messageTestTag: String = "",
    negativeButtonTestTag: String = "",
    positiveButtonTestTag: String = "",
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(titlePadding),
        text = title,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(messagePadding)
            .testTag(messageTestTag),
        text = message,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h5,
        color = SimpleTheme.colors.material.onSurface
    )

    TwoButtonRow(
        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_16)),
        negativeButton = {
          OutlinedButton(
              modifier = Modifier
                  .weight(1f)
                  .testTag(negativeButtonTestTag),
              onClick = onNegativeClick
          ) {
            Text(
                text = negativeButtonText.uppercase(),
                textAlign = TextAlign.Center
            )
          }
        },
        positiveButton = {
          FilledButton(
              modifier = Modifier
                  .weight(1f)
                  .testTag(positiveButtonTestTag),
              onClick = onPositiveClick
          ) {
            Text(
                text = positiveButtonText.uppercase(),
                textAlign = TextAlign.Center
            )
          }
        }
    )
  }
}

@Composable
fun TwoButtonRow(
    negativeButton: @Composable RowScope.() -> Unit,
    positiveButton: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
  ) {
    negativeButton()
    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))
    positiveButton()
  }
}

@Preview
@Composable
private fun ConfirmationSheetContentPreview() {
  SimpleTheme {
    Surface {
      ConfirmationSheetContent(
          title = "Change facility?",
          message = "PHC Obvious",
          negativeButtonText = "Cancel",
          positiveButtonText = "Yes",
          onNegativeClick = {},
          onPositiveClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun ConfirmationSheetContentLongTextPreview() {
  SimpleTheme {
    Surface {
      ConfirmationSheetContent(
          title = "Are you sure you want to change the facility for this patient?",
          message = "Community Health Centre Bucho Kalan, a really long facility name",
          negativeButtonText = "Change facility",
          positiveButtonText = "Yes, continue",
          onNegativeClick = {},
          onPositiveClick = {}
      )
    }
  }
}
