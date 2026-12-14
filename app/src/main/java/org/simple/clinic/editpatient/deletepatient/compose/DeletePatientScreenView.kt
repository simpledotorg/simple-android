package org.simple.clinic.editpatient.deletepatient.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.editpatient.deletepatient.DeleteReasonItem
import org.simple.clinic.editpatient.deletepatient.PatientDeleteReason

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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = item.isSelected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .testTag(deleteReasonTestTag(item.reason))
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                end = dimensionResource(R.dimen.spacing_16)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
          modifier = Modifier.width(32.dp),
          contentAlignment = Alignment.Center
      ) {
        RadioButton(
            selected = item.isSelected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = colorResource(R.color.simple_light_blue_500))
        )
      }
      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))
      Text(
          modifier = Modifier
              .weight(1f)
              .padding(vertical = dimensionResource(R.dimen.spacing_16)),
          text = stringResource(item.reason.displayText),
          style = SimpleTheme.typography.material.body1,
          color = if (item.isSelected) {
            SimpleTheme.colors.material.onSurface
          } else {
            SimpleTheme.colors.onSurface67
          }
      )
    }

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
