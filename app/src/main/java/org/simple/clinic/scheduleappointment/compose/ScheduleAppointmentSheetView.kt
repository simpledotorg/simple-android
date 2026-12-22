package org.simple.clinic.scheduleappointment.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Divider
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
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.components.ProgressFilledButton
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.DateStepperRow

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
fun ScheduleAppointmentSheetView(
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

    DateStepperRow(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_24)),
        label = timeToAppointment,
        decrementPainter = painterResource(R.drawable.ic_remove_circle_outline_32dp),
        incrementPainter = painterResource(R.drawable.ic_add_circle_outline_32dp),
        decrementEnabled = isDecrementEnabled,
        incrementEnabled = isIncrementEnabled,
        onDecrementClick = onDecrementClick,
        onIncrementClick = onIncrementClick,
        decrementTestTag = SCHEDULE_APPOINTMENT_DECREMENT_TEST_TAG,
        incrementTestTag = SCHEDULE_APPOINTMENT_INCREMENT_TEST_TAG,
        labelTestTag = SCHEDULE_APPOINTMENT_TIME_TO_APPOINTMENT_TEST_TAG
    )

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

        ProgressFilledButton(
            modifier = Modifier
                .weight(1f)
                .testTag(SCHEDULE_APPOINTMENT_DONE_TEST_TAG),
            progressModifier = Modifier.testTag(SCHEDULE_APPOINTMENT_DONE_PROGRESS_TEST_TAG),
            isInProgress = isDoneInProgress,
            onClick = onDoneClick
        ) {
          Text(
              text = stringResource(R.string.scheduleappointment_done).uppercase(),
              textAlign = TextAlign.Center
          )
        }
      }

      if (showNextButton) {
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

        ProgressFilledButton(
            modifier = Modifier
                .weight(1f)
                .testTag(SCHEDULE_APPOINTMENT_NEXT_TEST_TAG),
            progressModifier = Modifier.testTag(SCHEDULE_APPOINTMENT_NEXT_PROGRESS_TEST_TAG),
            isInProgress = isNextInProgress,
            onClick = onNextClick
        ) {
          Text(
              text = stringResource(R.string.scheduleappointment_next).uppercase(),
              textAlign = TextAlign.Center
          )
        }
      }
    }
  }
}

@Preview
@Composable
private fun ScheduleAppointmentSheetViewPreview() {
  SimpleTheme {
    Surface {
      ScheduleAppointmentSheetView(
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
private fun ScheduleAppointmentSheetViewNextPreview() {
  SimpleTheme {
    Surface {
      ScheduleAppointmentSheetView(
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
private fun ScheduleAppointmentSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      ScheduleAppointmentSheetView(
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

@Preview(locale = "bn")
@Composable
private fun ScheduleAppointmentSheetViewBanglaPreview() {
  SimpleTheme {
    Surface {
      ScheduleAppointmentSheetView(
          timeToAppointment = "১২ মাস",
          appointmentDate = "১৪-ডিসেম্বর-২০২৭",
          facilityName = "কমিউনিটি হেলথ সেন্টার কল্যাণ সুখা ধনৌলা বার্নালা জেলা হাসপাতাল",
          isIncrementEnabled = false,
          isDecrementEnabled = true,
          showDoneButton = false,
          isDoneInProgress = false,
          showNextButton = true,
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
