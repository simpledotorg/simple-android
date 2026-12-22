package org.simple.clinic.summary.nextappointment.compose

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.summary.nextappointment.NextAppointmentEffectHandler
import org.simple.clinic.summary.nextappointment.NextAppointmentEvent
import org.simple.clinic.summary.nextappointment.NextAppointmentInit
import org.simple.clinic.summary.nextappointment.NextAppointmentModel
import org.simple.clinic.summary.nextappointment.NextAppointmentState
import org.simple.clinic.summary.nextappointment.NextAppointmentUi
import org.simple.clinic.summary.nextappointment.NextAppointmentUiActions
import org.simple.clinic.summary.nextappointment.NextAppointmentUiRenderer
import org.simple.clinic.summary.nextappointment.NextAppointmentUpdate
import org.simple.clinic.summary.nextappointment.ui.NextAppointment
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

class NextAppointmentCardState : NextAppointmentUi {

  var appointmentState by mutableStateOf<NextAppointmentState>(NextAppointmentState.NoAppointment)
    private set

  @get:StringRes
  var actionButtonTextRes by mutableStateOf<Int?>(null)
    private set

  var appointmentFacilityName by mutableStateOf<String?>(null)
    private set

  override fun showNoAppointment() {
    appointmentState = NextAppointmentState.NoAppointment
  }

  override fun showAddAppointmentButton() {
    actionButtonTextRes = R.string.next_appointment_view_add
  }

  override fun showChangeAppointmentButton() {
    actionButtonTextRes = R.string.next_appointment_view_change
  }

  override fun showAppointmentDate(date: LocalDate) {
    appointmentState = NextAppointmentState.Today(date)
  }

  override fun showAppointmentDateWithRemainingDays(date: LocalDate, daysRemaining: Int) {
    appointmentState = NextAppointmentState.Scheduled(date, daysRemaining)
  }

  override fun showAppointmentDateWithOverdueDays(date: LocalDate, overdueDays: Int) {
    appointmentState = NextAppointmentState.Overdue(date, overdueDays)
  }

  override fun showAppointmentFacility(name: String) {
    appointmentFacilityName = name
  }

  override fun hideAppointmentFacility() {
    appointmentFacilityName = null
  }
}

@Composable
fun NextAppointmentCard(
    patientUuid: UUID,
    currentDate: LocalDate,
    dateTimeFormatter: DateTimeFormatter,
    effectHandlerFactory: NextAppointmentEffectHandler.Factory,
    events: Observable<NextAppointmentEvent>,
    uiActions: NextAppointmentUiActions,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
  val state = remember { NextAppointmentCardState() }
  val uiRenderer = remember(state) { NextAppointmentUiRenderer(state) }
  val currentUiActions by rememberUpdatedState(uiActions)
  val loopEvents = remember(events) {
    events
        .compose(ReportAnalyticsEvents())
        .cast<NextAppointmentEvent>()
  }

  MobiusLoopEffect(
      defaultModel = NextAppointmentModel.default(patientUuid, currentDate),
      init = NextAppointmentInit(),
      update = NextAppointmentUpdate(),
      createEffectHandler = {
        val actions = object : NextAppointmentUiActions {
          override fun openScheduleAppointmentSheet(patientUUID: UUID) {
            currentUiActions.openScheduleAppointmentSheet(patientUUID)
          }
        }
        effectHandlerFactory.create(actions).build()
      },
      events = loopEvents,
      onModelUpdate = uiRenderer::render,
      patientUuid, effectHandlerFactory, loopEvents
  )

  if (visible) {
    val facilityName = state.appointmentFacilityName
    val actionButtonTextRes = state.actionButtonTextRes

    NextAppointment(
        modifier = modifier,
        state = state.appointmentState,
        dateTimeFormatter = dateTimeFormatter,
        facilityName = facilityName?.let { stringResource(R.string.next_appointment_appointment_at_facility, it) },
        actionButtonText = actionButtonTextRes?.let { stringResource(it) }.orEmpty(),
        onAction = onActionClick
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun NextAppointmentCardLongTextPreview() {
  SimpleTheme {
    NextAppointment(
        state = NextAppointmentState.Scheduled(LocalDate.parse("2026-12-25"), 10),
        dateTimeFormatter = DateTimeFormatter.ofPattern("d-MMM-yyyy", Locale.ENGLISH),
        facilityName = stringResource(
            R.string.next_appointment_appointment_at_facility,
            "Community Health Centre Khardi, Shahapur Taluka, Thane District"
        ),
        actionButtonText = stringResource(R.string.next_appointment_view_change),
        onAction = {}
    )
  }
}

@Preview
@Composable
private fun NextAppointmentCardNoAppointmentPreview() {
  SimpleTheme {
    NextAppointment(
        state = NextAppointmentState.NoAppointment,
        dateTimeFormatter = DateTimeFormatter.ofPattern("d-MMM-yyyy", Locale.ENGLISH),
        facilityName = null,
        actionButtonText = stringResource(R.string.next_appointment_view_add),
        onAction = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun NextAppointmentCardOverduePreview() {
  SimpleTheme {
    NextAppointment(
        state = NextAppointmentState.Overdue(LocalDate.parse("2026-12-01"), 21),
        dateTimeFormatter = DateTimeFormatter.ofPattern("d-MMM-yyyy", Locale.ENGLISH),
        facilityName = null,
        actionButtonText = stringResource(R.string.next_appointment_view_change),
        onAction = {}
    )
  }
}
