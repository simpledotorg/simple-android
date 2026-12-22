package org.simple.clinic.contactpatient.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.DateStepperRow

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

    DateStepperRow(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_24)),
        label = state.selectedAppointmentRelativeDate,
        subLabel = state.selectedAppointmentActualDate,
        decrementPainter = painterResource(R.drawable.ic_remove_circle_outline_32dp),
        incrementPainter = painterResource(R.drawable.ic_add_circle_outline_32dp),
        decrementEnabled = state.previousDateStepperEnabled,
        incrementEnabled = state.nextDateStepperEnabled,
        onDecrementClick = onPreviousDateClick,
        onIncrementClick = onNextDateClick,
        decrementTestTag = SET_APPOINTMENT_REMINDER_PREVIOUS_DATE_TEST_TAG,
        incrementTestTag = SET_APPOINTMENT_REMINDER_NEXT_DATE_TEST_TAG
    )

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

@Preview(locale = "bn")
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
