package org.simple.clinic.confirmremoveid.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.theme.SimpleTheme

const val CONFIRM_REMOVE_ID_BACK_TEST_TAG = "CONFIRM_REMOVE_ID_BACK"
const val CONFIRM_REMOVE_ID_REMOVE_TEST_TAG = "CONFIRM_REMOVE_ID_REMOVE"

@Composable
fun ConfirmRemoveIdSheetContent(
    onBackClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.confirmremoveid_title),
    message: String = stringResource(R.string.confirmremoveid_message),
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_24)),
        text = title,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = dimensionResource(R.dimen.spacing_24),
                bottom = dimensionResource(R.dimen.spacing_8)
            ),
        text = message,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h5,
        color = SimpleTheme.colors.material.onSurface
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_16)),
        verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedButton(
          modifier = Modifier
              .weight(1f)
              .testTag(CONFIRM_REMOVE_ID_BACK_TEST_TAG),
          onClick = onBackClick
      ) {
        Text(
            text = stringResource(R.string.confirmremoveid_back).uppercase(),
            textAlign = TextAlign.Center
        )
      }

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

      FilledButton(
          modifier = Modifier
              .weight(1f)
              .testTag(CONFIRM_REMOVE_ID_REMOVE_TEST_TAG),
          onClick = onRemoveClick
      ) {
        Text(
            text = stringResource(R.string.confirmremoveid_remove).uppercase(),
            textAlign = TextAlign.Center
        )
      }
    }
  }
}

@Preview
@Composable
private fun ConfirmRemoveIdSheetContentPreview() {
  SimpleTheme {
    Surface {
      ConfirmRemoveIdSheetContent(
          onBackClick = {},
          onRemoveClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun ConfirmRemoveIdSheetContentLongTextPreview() {
  SimpleTheme {
    Surface {
      ConfirmRemoveIdSheetContent(
          onBackClick = {},
          onRemoveClick = {},
          title = "Are you sure you want to remove this identifier from the patient record?",
          message = "The scanned BP passport will no longer be linked to this patient and will have to be added again later"
      )
    }
  }
}
