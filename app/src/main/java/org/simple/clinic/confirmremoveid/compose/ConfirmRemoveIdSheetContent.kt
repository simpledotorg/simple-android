package org.simple.clinic.confirmremoveid.compose

import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import androidx.compose.foundation.layout.PaddingValues
import org.simple.clinic.common.ui.components.ConfirmationSheetContent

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
  ConfirmationSheetContent(
      modifier = modifier,
      title = title,
      message = message,
      negativeButtonText = stringResource(R.string.confirmremoveid_back),
      positiveButtonText = stringResource(R.string.confirmremoveid_remove),
      onNegativeClick = onBackClick,
      onPositiveClick = onRemoveClick,
      messagePadding = PaddingValues(
          top = dimensionResource(R.dimen.spacing_24),
          bottom = dimensionResource(R.dimen.spacing_8)
      ),
      negativeButtonTestTag = CONFIRM_REMOVE_ID_BACK_TEST_TAG,
      positiveButtonTestTag = CONFIRM_REMOVE_ID_REMOVE_TEST_TAG
  )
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
