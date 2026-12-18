package org.simple.clinic.removeoverdueappointment.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.contactpatient.RemoveAppointmentReason
import org.simple.clinic.contactpatient.views.RemoveAppointmentReasonItem

const val REMOVE_OVERDUE_APPOINTMENT_BACK_TEST_TAG = "REMOVE_OVERDUE_APPOINTMENT_BACK"
const val REMOVE_OVERDUE_APPOINTMENT_DONE_TEST_TAG = "REMOVE_OVERDUE_APPOINTMENT_DONE"

fun removeAppointmentReasonTestTag(reason: RemoveAppointmentReason) = "REMOVE_OVERDUE_APPOINTMENT_REASON_${reason.name}"

@Composable
fun RemoveOverdueAppointmentScreenView(
    reasons: List<RemoveAppointmentReasonItem>,
    isDoneButtonEnabled: Boolean,
    onBackClick: () -> Unit,
    onReasonClick: (RemoveAppointmentReason) -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Surface(
      modifier = modifier.fillMaxSize(),
      color = SimpleTheme.colors.material.surface
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      TopAppBar(
          windowInsets = WindowInsets.statusBars,
          backgroundColor = SimpleTheme.colors.material.surface,
          contentColor = SimpleTheme.colors.material.onSurface
      ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
              modifier = Modifier.testTag(REMOVE_OVERDUE_APPOINTMENT_BACK_TEST_TAG),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_close_24dp),
                contentDescription = null,
                tint = SimpleTheme.colors.material.onSurface
            )
          }
          Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_4)))
          Text(
              modifier = Modifier.weight(1f),
              text = stringResource(R.string.contactpatient_select_a_reason),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = SimpleTheme.typography.material.h6,
              color = SimpleTheme.colors.material.onSurface
          )
        }
      }

      Box(modifier = Modifier.weight(1f)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = dimensionResource(R.dimen.spacing_48))
        ) {
          items(
              items = reasons,
              key = { it.reason.name }
          ) { item ->
            RemoveAppointmentReasonRow(
                item = item,
                onClick = { onReasonClick(item.reason) }
            )
          }
        }

        FilledButton(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(dimensionResource(R.dimen.spacing_16))
                .fillMaxWidth()
                .testTag(REMOVE_OVERDUE_APPOINTMENT_DONE_TEST_TAG),
            enabled = isDoneButtonEnabled,
            icon = {
              Icon(
                  painter = painterResource(R.drawable.ic_done_24dp),
                  contentDescription = null
              )
            },
            onClick = onDoneClick
        ) {
          Text(text = stringResource(R.string.contactpatient_done).uppercase())
        }
      }
    }
  }
}

@Composable
private fun RemoveAppointmentReasonRow(
    item: RemoveAppointmentReasonItem,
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
            .testTag(removeAppointmentReasonTestTag(item.reason))
            .padding(start = dimensionResource(R.dimen.spacing_10)),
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
      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_10)))
      Text(
          modifier = Modifier
              .weight(1f)
              .padding(vertical = dimensionResource(R.dimen.spacing_16)),
          text = stringResource(item.reason.displayText),
          style = SimpleTheme.typography.material.body1.copy(
              lineHeight = TextUnit.Unspecified,
              platformStyle = PlatformTextStyle(includeFontPadding = true)
          ),
          color = if (item.isSelected) {
            SimpleTheme.colors.material.onSurface
          } else {
            SimpleTheme.colors.onSurface67
          }
      )
    }

    if (item.showDivider) {
      Divider(
          modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_52)),
          color = SimpleTheme.colors.onSurface11
      )
    }
  }
}

@Preview
@Composable
private fun RemoveOverdueAppointmentScreenViewPreview() {
  SimpleTheme {
    RemoveOverdueAppointmentScreenView(
        reasons = RemoveAppointmentReasonItem.from(
            reasons = RemoveAppointmentReason.entries,
            selected = RemoveAppointmentReason.MovedToPrivatePractitioner
        ),
        isDoneButtonEnabled = true,
        onBackClick = {},
        onReasonClick = {},
        onDoneClick = {}
    )
  }
}

@Preview
@Composable
private fun RemoveOverdueAppointmentScreenViewNoSelectionPreview() {
  SimpleTheme {
    RemoveOverdueAppointmentScreenView(
        reasons = RemoveAppointmentReasonItem.from(
            reasons = RemoveAppointmentReason.entries,
            selected = null
        ),
        isDoneButtonEnabled = false,
        onBackClick = {},
        onReasonClick = {},
        onDoneClick = {}
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun RemoveOverdueAppointmentScreenViewLongTextPreview() {
  SimpleTheme {
    RemoveOverdueAppointmentScreenView(
        reasons = RemoveAppointmentReasonItem.from(
            reasons = RemoveAppointmentReason.entries,
            selected = RemoveAppointmentReason.TransferredToAnotherFacility
        ),
        isDoneButtonEnabled = true,
        onBackClick = {},
        onReasonClick = {},
        onDoneClick = {}
    )
  }
}
