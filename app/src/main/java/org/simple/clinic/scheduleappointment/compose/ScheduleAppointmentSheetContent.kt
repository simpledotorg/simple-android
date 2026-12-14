package org.simple.clinic.scheduleappointment.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.theme.SimpleTheme

const val SCHEDULE_APPOINTMENT_DECREMENT_TEST_TAG = "SCHEDULE_APPOINTMENT_DECREMENT"
const val SCHEDULE_APPOINTMENT_INCREMENT_TEST_TAG = "SCHEDULE_APPOINTMENT_INCREMENT"
const val SCHEDULE_APPOINTMENT_TIME_TO_APPOINTMENT_TEST_TAG = "SCHEDULE_APPOINTMENT_TIME_TO_APPOINTMENT"
const val SCHEDULE_APPOINTMENT_DATE_TEST_TAG = "SCHEDULE_APPOINTMENT_DATE"
const val SCHEDULE_APPOINTMENT_CHANGE_DATE_TEST_TAG = "SCHEDULE_APPOINTMENT_CHANGE_DATE"
const val SCHEDULE_APPOINTMENT_FACILITY_NAME_TEST_TAG = "SCHEDULE_APPOINTMENT_FACILITY_NAME"
const val SCHEDULE_APPOINTMENT_CHANGE_FACILITY_TEST_TAG = "SCHEDULE_APPOINTMENT_CHANGE_FACILITY"
const val SCHEDULE_APPOINTMENT_NOT_NOW_TEST_TAG = "SCHEDULE_APPOINTMENT_NOT_NOW"
const val SCHEDULE_APPOINTMENT_DONE_TEST_TAG = "SCHEDULE_APPOINTMENT_DONE"
const val SCHEDULE_APPOINTMENT_DONE_PROGRESS_TEST_TAG = "SCHEDULE_APPOINTMENT_DONE_PROGRESS"
const val SCHEDULE_APPOINTMENT_NEXT_TEST_TAG = "SCHEDULE_APPOINTMENT_NEXT"
const val SCHEDULE_APPOINTMENT_NEXT_PROGRESS_TEST_TAG = "SCHEDULE_APPOINTMENT_NEXT_PROGRESS"

@Composable
fun ScheduleAppointmentSheetContent(
    timeToAppointment: String,
    appointmentDate: String,
    facilityName: String,
    isIncrementEnabled: Boolean,
    isDecrementEnabled: Boolean,
    showDoneButton: Boolean,
    isDoneInProgress: Boolean,
    showNextButton: Boolean,
    isNextInProgress: Boolean,
    onDecrementClick: () -> Unit,
    onIncrementClick: () -> Unit,
    onChangeDateClick: () -> Unit,
    onChangeFacilityClick: () -> Unit,
    onNotNowClick: () -> Unit,
    onDoneClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_16)
            ),
        text = stringResource(R.string.scheduleappointment_next_visit_in),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 44.dp, top = dimensionResource(R.dimen.spacing_24), end = 44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
      DateStepper(
          modifier = Modifier.testTag(SCHEDULE_APPOINTMENT_DECREMENT_TEST_TAG),
          icon = R.drawable.ic_remove_circle_outline_32dp,
          enabled = isDecrementEnabled,
          onClick = onDecrementClick
      )

      Text(
          modifier = Modifier
              .weight(1f)
              .padding(horizontal = dimensionResource(R.dimen.spacing_8))
              .testTag(SCHEDULE_APPOINTMENT_TIME_TO_APPOINTMENT_TEST_TAG),
          text = timeToAppointment,
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.h4,
          color = SimpleTheme.colors.material.onSurface
      )

      DateStepper(
          modifier = Modifier.testTag(SCHEDULE_APPOINTMENT_INCREMENT_TEST_TAG),
          icon = R.drawable.ic_add_circle_outline_32dp,
          enabled = isIncrementEnabled,
          onClick = onIncrementClick
      )
    }

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                end = dimensionResource(R.dimen.spacing_16),
                bottom = dimensionResource(R.dimen.spacing_8)
            )
            .testTag(SCHEDULE_APPOINTMENT_DATE_TEST_TAG),
        text = appointmentDate,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.onSurface67
    )

    TextButton(
        modifier = Modifier
            .padding(bottom = dimensionResource(R.dimen.spacing_4))
            .testTag(SCHEDULE_APPOINTMENT_CHANGE_DATE_TEST_TAG),
        onClick = onChangeDateClick
    ) {
      Text(text = stringResource(R.string.scheduleappointment_change).uppercase())
    }

    Divider(
        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_16)),
        color = SimpleTheme.colors.onSurface11
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimensionResource(R.dimen.spacing_16)),
        text = stringResource(R.string.scheduleappointment_at),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = dimensionResource(R.dimen.spacing_16),
                bottom = dimensionResource(R.dimen.spacing_8)
            )
            .testTag(SCHEDULE_APPOINTMENT_FACILITY_NAME_TEST_TAG),
        text = facilityName,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    TextButton(
        modifier = Modifier.testTag(SCHEDULE_APPOINTMENT_CHANGE_FACILITY_TEST_TAG),
        onClick = onChangeFacilityClick
    ) {
      Text(text = stringResource(R.string.scheduleappointment_change).uppercase())
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_16),
                bottom = dimensionResource(R.dimen.spacing_12)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedButton(
          modifier = Modifier
              .weight(1f)
              .testTag(SCHEDULE_APPOINTMENT_NOT_NOW_TEST_TAG),
          onClick = onNotNowClick
      ) {
        Text(
            text = stringResource(R.string.scheduleappointment_not_now).uppercase(),
            textAlign = TextAlign.Center
        )
      }

      if (showDoneButton) {
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

        ProgressButton(
            modifier = Modifier
                .weight(1f)
                .testTag(SCHEDULE_APPOINTMENT_DONE_TEST_TAG),
            text = stringResource(R.string.scheduleappointment_done),
            isInProgress = isDoneInProgress,
            progressTestTag = SCHEDULE_APPOINTMENT_DONE_PROGRESS_TEST_TAG,
            onClick = onDoneClick
        )
      }

      if (showNextButton) {
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

        ProgressButton(
            modifier = Modifier
                .weight(1f)
                .testTag(SCHEDULE_APPOINTMENT_NEXT_TEST_TAG),
            text = stringResource(R.string.scheduleappointment_next),
            isInProgress = isNextInProgress,
            progressTestTag = SCHEDULE_APPOINTMENT_NEXT_PROGRESS_TEST_TAG,
            onClick = onNextClick
        )
      }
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

@Composable
private fun ProgressButton(
    text: String,
    isInProgress: Boolean,
    progressTestTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  FilledButton(
      modifier = modifier,
      onClick = {
        if (!isInProgress) onClick()
      }
  ) {
    if (isInProgress) {
      CircularProgressIndicator(
          modifier = Modifier
              .size(dimensionResource(R.dimen.spacing_24))
              .testTag(progressTestTag),
          color = SimpleTheme.colors.material.onPrimary
      )
    } else {
      Text(
          text = text.uppercase(),
          textAlign = TextAlign.Center
      )
    }
  }
}

@Preview
@Composable
private fun ScheduleAppointmentSheetContentPreview() {
  SimpleTheme {
    Surface {
      ScheduleAppointmentSheetContent(
          timeToAppointment = "4 weeks",
          appointmentDate = "11-Jan-2027",
          facilityName = "PHC Bhatinda",
          isIncrementEnabled = true,
          isDecrementEnabled = true,
          showDoneButton = true,
          isDoneInProgress = false,
          showNextButton = false,
          isNextInProgress = false,
          onDecrementClick = {},
          onIncrementClick = {},
          onChangeDateClick = {},
          onChangeFacilityClick = {},
          onNotNowClick = {},
          onDoneClick = {},
          onNextClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun ScheduleAppointmentSheetContentNextPreview() {
  SimpleTheme {
    Surface {
      ScheduleAppointmentSheetContent(
          timeToAppointment = "1 day",
          appointmentDate = "15-Dec-2026",
          facilityName = "PHC Bhatinda",
          isIncrementEnabled = true,
          isDecrementEnabled = false,
          showDoneButton = false,
          isDoneInProgress = false,
          showNextButton = true,
          isNextInProgress = true,
          onDecrementClick = {},
          onIncrementClick = {},
          onChangeDateClick = {},
          onChangeFacilityClick = {},
          onNotNowClick = {},
          onDoneClick = {},
          onNextClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun ScheduleAppointmentSheetContentLongTextPreview() {
  SimpleTheme {
    Surface {
      ScheduleAppointmentSheetContent(
          timeToAppointment = "12 months and a few more days",
          appointmentDate = "14-December-2027",
          facilityName = "Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe",
          isIncrementEnabled = false,
          isDecrementEnabled = true,
          showDoneButton = true,
          isDoneInProgress = false,
          showNextButton = false,
          isNextInProgress = false,
          onDecrementClick = {},
          onIncrementClick = {},
          onChangeDateClick = {},
          onChangeFacilityClick = {},
          onNotNowClick = {},
          onDoneClick = {},
          onNextClick = {}
      )
    }
  }
}
