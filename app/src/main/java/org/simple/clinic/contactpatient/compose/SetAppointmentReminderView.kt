package org.simple.clinic.contactpatient.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.theme.SimpleTheme

const val SET_APPOINTMENT_REMINDER_PREVIOUS_DATE_TEST_TAG = "SET_APPOINTMENT_REMINDER_PREVIOUS_DATE"
const val SET_APPOINTMENT_REMINDER_NEXT_DATE_TEST_TAG = "SET_APPOINTMENT_REMINDER_NEXT_DATE"
const val SET_APPOINTMENT_REMINDER_CHANGE_TEST_TAG = "SET_APPOINTMENT_REMINDER_CHANGE"
const val SET_APPOINTMENT_REMINDER_DONE_TEST_TAG = "SET_APPOINTMENT_REMINDER_DONE"

data class SetAppointmentReminderViewState(
    val selectedAppointmentRelativeDate: String = "",
    val selectedAppointmentActualDate: String = "",
    val previousDateStepperEnabled: Boolean = true,
    val nextDateStepperEnabled: Boolean = true
)

@Composable
fun SetAppointmentReminderView(
    state: SetAppointmentReminderViewState,
    onPreviousDateClick: () -> Unit,
    onNextDateClick: () -> Unit,
    onChangeClick: () -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_24)),
        text = stringResource(R.string.contactpatient_call_later_in),
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 44.dp, end = 44.dp, top = dimensionResource(R.dimen.spacing_24))
    ) {
      DateStepper(
          modifier = Modifier.testTag(SET_APPOINTMENT_REMINDER_PREVIOUS_DATE_TEST_TAG),
          icon = R.drawable.ic_remove_circle_outline_32dp,
          enabled = state.previousDateStepperEnabled,
          onClick = onPreviousDateClick
      )

      Spacer(modifier = Modifier.width(9.dp))

      Column(
          modifier = Modifier
              .weight(1f)
              .padding(top = 5.dp)
      ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = state.selectedAppointmentRelativeDate,
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.h4,
            color = SimpleTheme.colors.material.onSurface
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = state.selectedAppointmentActualDate,
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.body1,
            color = SimpleTheme.colors.onSurface67
        )
      }

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))

      DateStepper(
          modifier = Modifier.testTag(SET_APPOINTMENT_REMINDER_NEXT_DATE_TEST_TAG),
          icon = R.drawable.ic_add_circle_outline_32dp,
          enabled = state.nextDateStepperEnabled,
          onClick = onNextDateClick
      )
    }

    TextButton(
        modifier = Modifier
            .padding(top = dimensionResource(R.dimen.spacing_8))
            .testTag(SET_APPOINTMENT_REMINDER_CHANGE_TEST_TAG),
        onClick = onChangeClick
    ) {
      Text(text = stringResource(R.string.contactpatient_change).uppercase())
    }

    FilledButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                end = dimensionResource(R.dimen.spacing_16),
                top = dimensionResource(R.dimen.spacing_24),
                bottom = dimensionResource(R.dimen.spacing_16)
            )
            .testTag(SET_APPOINTMENT_REMINDER_DONE_TEST_TAG),
        onClick = onDoneClick
    ) {
      Text(text = stringResource(R.string.contactpatient_done).uppercase())
    }
  }
}

@Composable
private fun DateStepper(
    @DrawableRes icon: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  IconButton(
      modifier = modifier.size(56.dp),
      enabled = enabled,
      onClick = onClick
  ) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        tint = if (enabled) {
          SimpleTheme.colors.material.primary
        } else {
          colorResource(R.color.color_on_surface_34)
        }
    )
  }
}

@Preview
@Composable
private fun SetAppointmentReminderViewPreview() {
  SimpleTheme {
    Surface {
      SetAppointmentReminderView(
          state = SetAppointmentReminderViewState(
              selectedAppointmentRelativeDate = "4 weeks",
              selectedAppointmentActualDate = "11-Nov-2019",
              previousDateStepperEnabled = true,
              nextDateStepperEnabled = false
          ),
          onPreviousDateClick = {},
          onNextDateClick = {},
          onChangeClick = {},
          onDoneClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun SetAppointmentReminderViewLongTextPreview() {
  SimpleTheme {
    Surface {
      SetAppointmentReminderView(
          state = SetAppointmentReminderViewState(
              selectedAppointmentRelativeDate = "১২ সপ্তাহ পরে আবার যোগাযোগ",
              selectedAppointmentActualDate = "১১-নভেম্বর-২০১৯"
          ),
          onPreviousDateClick = {},
          onNextDateClick = {},
          onChangeClick = {},
          onDoneClick = {}
      )
    }
  }
}
