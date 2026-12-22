package org.simple.clinic.editpatient.deletepatient.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.editpatient.deletepatient.DeleteReasonItem
import org.simple.clinic.editpatient.deletepatient.PatientDeleteReason
import org.simple.clinic.common.ui.components.RadioButtonRow
import androidx.compose.foundation.layout.PaddingValues

const val DELETE_PATIENT_BACK_TEST_TAG = "DELETE_PATIENT_BACK"
const val DELETE_PATIENT_REASONS_TEST_TAG = "DELETE_PATIENT_REASONS"

fun deleteReasonTestTag(reason: PatientDeleteReason) = "DELETE_PATIENT_REASON_${reason.name}"

@Composable
fun DeletePatientScreenView(
    reasons: List<DeleteReasonItem>,
    onBackClick: () -> Unit,
    onReasonClick: (PatientDeleteReason) -> Unit,
    modifier: Modifier = Modifier,
) {
  Surface(
      modifier = modifier.fillMaxSize(),
      color = Color.White
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      TopAppBar(
          navigationIcon = {
            IconButton(
                modifier = Modifier.testTag(DELETE_PATIENT_BACK_TEST_TAG),
                onClick = onBackClick
            ) {
              Icon(
                  painter = painterResource(R.drawable.ic_arrow_back_24dp),
                  contentDescription = null
              )
            }
          },
          title = {
            Text(
                text = stringResource(R.string.deletepatient_select_a_reason),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
          }
      )

      LazyColumn(
          modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .testTag(DELETE_PATIENT_REASONS_TEST_TAG)
      ) {
        itemsIndexed(
            items = reasons,
            key = { _, item -> item.reason.name }
        ) { index, item ->
          DeleteReasonRow(
              item = item,
              showDivider = index < reasons.lastIndex,
              onClick = { onReasonClick(item.reason) }
          )
        }
      }
    }
  }
}

@Composable
private fun DeleteReasonRow(
    item: DeleteReasonItem,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    RadioButtonRow(
        modifier = Modifier.testTag(deleteReasonTestTag(item.reason)),
        text = stringResource(item.reason.displayText),
        selected = item.isSelected,
        onClick = onClick,
        textColor = if (item.isSelected) {
          SimpleTheme.colors.material.onSurface
        } else {
          SimpleTheme.colors.onSurface67
        },
        textPadding = PaddingValues(
            start = dimensionResource(R.dimen.spacing_16),
            top = dimensionResource(R.dimen.spacing_16),
            bottom = dimensionResource(R.dimen.spacing_16)
        ),
        contentPadding = PaddingValues(
            start = dimensionResource(R.dimen.spacing_16),
            end = dimensionResource(R.dimen.spacing_16)
        )
    )

    if (showDivider) {
      Divider(
          modifier = Modifier.padding(
              start = dimensionResource(R.dimen.spacing_56),
              end = dimensionResource(R.dimen.spacing_16)
          ),
          color = SimpleTheme.colors.onSurface11
      )
    }
  }
}

@Preview
@Composable
private fun DeletePatientScreenViewPreview() {
  SimpleTheme {
    DeletePatientScreenView(
        reasons = DeleteReasonItem.from(
            deleteReasons = PatientDeleteReason.entries,
            selectedReason = PatientDeleteReason.AccidentalRegistration
        ),
        onBackClick = {},
        onReasonClick = {}
    )
  }
}

@Preview
@Composable
private fun DeletePatientScreenViewNoSelectionPreview() {
  SimpleTheme {
    DeletePatientScreenView(
        reasons = DeleteReasonItem.from(
            deleteReasons = PatientDeleteReason.entries,
            selectedReason = null
        ),
        onBackClick = {},
        onReasonClick = {}
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun DeletePatientScreenViewLongTextPreview() {
  SimpleTheme {
    DeletePatientScreenView(
        reasons = DeleteReasonItem.from(
            deleteReasons = PatientDeleteReason.entries,
            selectedReason = PatientDeleteReason.Died
        ),
        onBackClick = {},
        onReasonClick = {}
    )
  }
}
