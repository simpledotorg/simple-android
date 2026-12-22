package org.simple.clinic.removeoverdueappointment.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import org.simple.clinic.common.ui.components.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.contactpatient.RemoveAppointmentReason
import org.simple.clinic.removeoverdueappointment.RemoveAppointmentReasonItem
import org.simple.clinic.common.ui.components.RadioButtonRow
import androidx.compose.foundation.layout.PaddingValues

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
          backgroundColor = SimpleTheme.colors.material.surface,
          contentColor = SimpleTheme.colors.material.onSurface,
          titleStartInset = dimensionResource(R.dimen.spacing_56),
          navigationIcon = {
            IconButton(
                modifier = Modifier.testTag(REMOVE_OVERDUE_APPOINTMENT_BACK_TEST_TAG),
                onClick = onBackClick
            ) {
              Icon(
                  painter = painterResource(R.drawable.ic_close_24dp),
                  contentDescription = null
              )
            }
          },
          title = {
            Text(
                text = stringResource(R.string.contactpatient_select_a_reason),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
          }
      )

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
    RadioButtonRow(
        modifier = Modifier.testTag(removeAppointmentReasonTestTag(item.reason)),
        text = stringResource(item.reason.displayText),
        selected = item.isSelected,
        onClick = onClick,
        textColor = if (item.isSelected) {
          SimpleTheme.colors.material.onSurface
        } else {
          SimpleTheme.colors.onSurface67
        },
        textPadding = PaddingValues(
            start = dimensionResource(R.dimen.spacing_10),
            top = dimensionResource(R.dimen.spacing_16),
            bottom = dimensionResource(R.dimen.spacing_16)
        ),
        contentPadding = PaddingValues(start = dimensionResource(R.dimen.spacing_10))
    )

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
