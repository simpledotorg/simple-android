package org.simple.clinic.summary.teleconsultation.status.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.Divider
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultStatus

const val TELECONSULT_STATUS_TITLE_TEST_TAG = "TELECONSULT_STATUS_TITLE"
const val TELECONSULT_STATUS_YES_TEST_TAG = "TELECONSULT_STATUS_YES"
const val TELECONSULT_STATUS_NO_TEST_TAG = "TELECONSULT_STATUS_NO"
const val TELECONSULT_STATUS_WAITING_TEST_TAG = "TELECONSULT_STATUS_WAITING"
const val TELECONSULT_STATUS_DONE_TEST_TAG = "TELECONSULT_STATUS_DONE"

@Composable
fun TeleconsultStatusSheetView(
    selectedStatus: TeleconsultStatus?,
    doneButtonEnabled: Boolean,
    onStatusSelected: (TeleconsultStatus) -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier
            .padding(top = dimensionResource(R.dimen.spacing_24))
            .testTag(TELECONSULT_STATUS_TITLE_TEST_TAG),
        text = stringResource(R.string.sheet_teleconsult_status_title),
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_12),
                top = dimensionResource(R.dimen.spacing_12),
                end = dimensionResource(R.dimen.spacing_12)
            )
            .selectableGroup()
    ) {
      StatusRadioButton(
          modifier = Modifier.testTag(TELECONSULT_STATUS_YES_TEST_TAG),
          text = stringResource(R.string.sheet_teleconsult_status_yes),
          selected = selectedStatus == TeleconsultStatus.Yes,
          onClick = { onStatusSelected(TeleconsultStatus.Yes) }
      )
      StatusDivider()
      StatusRadioButton(
          modifier = Modifier.testTag(TELECONSULT_STATUS_NO_TEST_TAG),
          text = stringResource(R.string.sheet_teleconsult_status_no),
          selected = selectedStatus == TeleconsultStatus.No,
          onClick = { onStatusSelected(TeleconsultStatus.No) }
      )
      StatusDivider()
      StatusRadioButton(
          modifier = Modifier.testTag(TELECONSULT_STATUS_WAITING_TEST_TAG),
          text = stringResource(R.string.sheet_teleconsult_status_waiting),
          selected = selectedStatus == TeleconsultStatus.StillWaiting,
          onClick = { onStatusSelected(TeleconsultStatus.StillWaiting) }
      )
      StatusDivider()
    }

    FilledButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_16))
            .testTag(TELECONSULT_STATUS_DONE_TEST_TAG),
        enabled = doneButtonEnabled,
        onClick = onDoneClick
    ) {
      Text(text = stringResource(R.string.sheet_teleconsult_status_done).uppercase())
    }
  }
}

@Composable
private fun StatusDivider() {
  Divider(color = SimpleTheme.colors.onSurface11)
}

@Composable
private fun StatusRadioButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
      verticalAlignment = Alignment.CenterVertically
  ) {
    RadioButton(
        selected = selected,
        onClick = null,
        colors = RadioButtonDefaults.colors(selectedColor = colorResource(R.color.simple_light_blue_500))
    )
    Text(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_16)),
        text = text,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

@Preview
@Composable
private fun TeleconsultStatusSheetViewPreview() {
  SimpleTheme {
    Surface {
      TeleconsultStatusSheetView(
          selectedStatus = null,
          doneButtonEnabled = false,
          onStatusSelected = {},
          onDoneClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun TeleconsultStatusSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      TeleconsultStatusSheetView(
          selectedStatus = TeleconsultStatus.StillWaiting,
          doneButtonEnabled = true,
          onStatusSelected = {},
          onDoneClick = {}
      )
    }
  }
}
