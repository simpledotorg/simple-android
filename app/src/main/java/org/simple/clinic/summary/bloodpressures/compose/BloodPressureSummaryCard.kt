package org.simple.clinic.summary.bloodpressures.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.Subject
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.appconfig.Country
import org.simple.clinic.bp.BloodPressureLevel
import org.simple.clinic.bp.BloodPressureMeasurement
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.facility.Facility
import org.simple.clinic.medicalhistory.Answer
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.summary.bloodpressures.AddNewBloodPressureClicked
import org.simple.clinic.summary.bloodpressures.BloodPressureClicked
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewConfig
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewEffectHandler
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewEvent
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewInit
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewModel
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewUi
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewUiActions
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewUiRenderer
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewUpdate
import org.simple.clinic.summary.bloodpressures.SeeAllClicked
import org.simple.clinic.summary.bloodpressures.ui.BloodPressureSummary
import org.simple.clinic.summary.bloodpressures.ui.BloodPressureSummaryItem
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.toLocalDateAtZone
import java.time.Duration
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID


class BloodPressureSummaryState(
    private val bpEditableDuration: Duration,
    private val utcClock: UtcClock,
    private val userClock: UserClock,
    private val dateFormatter: DateTimeFormatter,
    private val timeFormatter: DateTimeFormatter,
    private val country: Country,
) : BloodPressureSummaryViewUi {

  var summaryItems by mutableStateOf(emptyList<BloodPressureSummaryItem>())
    private set

  var canShowSeeAllButton by mutableStateOf(false)
    private set

  override fun showBloodPressures(
      bloodPressures: List<BloodPressureMeasurement>,
      diagnosedWithDiabetes: Answer?,
  ) {
    summaryItems = generateBPSummaryItems(
        measurements = bloodPressures,
        diagnosedWithDiabetes = diagnosedWithDiabetes
    )
  }

  override fun showNoBloodPressuresView() {
    summaryItems = emptyList()
  }

  override fun showSeeAllButton() {
    canShowSeeAllButton = true
  }

  override fun hideSeeAllButton() {
    canShowSeeAllButton = false
  }

  private fun generateBPSummaryItems(
      measurements: List<BloodPressureMeasurement>,
      diagnosedWithDiabetes: Answer?,
  ): List<BloodPressureSummaryItem> {
    val measurementByDate = measurements.groupBy { it.recordedAt.toLocalDateAtZone(userClock.zone) }

    return measurementByDate.mapValues { (_, measurementsList) ->
      val hasMultipleMeasurementsInSameDate = measurementsList.size > 1
      measurementsList.map { measurement ->
        val recordedAt = measurement.recordedAt.toLocalDateAtZone(userClock.zone)
        val bpTime = if (hasMultipleMeasurementsInSameDate) {
          timeFormatter.format(measurement.recordedAt.atZone(userClock.zone))
        } else {
          null
        }

        val isHighBp = BloodPressureLevel.isHigh(
            measurement = measurement,
            country = country,
            hasDiabetes = diagnosedWithDiabetes == Answer.Yes
        )

        BloodPressureSummaryItem(
            id = measurement.uuid,
            systolic = measurement.reading.systolic,
            diastolic = measurement.reading.diastolic,
            date = dateFormatter.format(recordedAt),
            time = bpTime,
            isHigh = isHighBp,
            canEdit = isBpEditable(measurement)
        )
      }
    }.values.flatten()
  }

  private fun isBpEditable(bloodPressureMeasurement: BloodPressureMeasurement): Boolean {
    val now = Instant.now(utcClock)
    val createdAt = bloodPressureMeasurement.createdAt

    val durationSinceBpCreated = Duration.between(createdAt, now)

    return durationSinceBpCreated <= bpEditableDuration
  }
}

@Composable
fun BloodPressureSummaryCard(
    patientUuid: UUID,
    state: BloodPressureSummaryState,
    config: BloodPressureSummaryViewConfig,
    effectHandlerFactory: BloodPressureSummaryViewEffectHandler.Factory,
    events: Subject<BloodPressureSummaryViewEvent>,
    uiActions: BloodPressureSummaryViewUiActions,
    onModelUpdate: (BloodPressureSummaryViewModel) -> Unit,
    modifier: Modifier = Modifier,
) {
  val uiRenderer = remember(state, config) { BloodPressureSummaryViewUiRenderer(state, config) }
  val loopEvents = remember(events) {
    events
        .compose(ReportAnalyticsEvents())
        .cast<BloodPressureSummaryViewEvent>()
  }
  val currentUiActions by rememberUpdatedState(uiActions)
  val currentOnModelUpdate by rememberUpdatedState(onModelUpdate)

  MobiusLoopEffect(
      defaultModel = BloodPressureSummaryViewModel.create(patientUuid),
      init = BloodPressureSummaryViewInit(config),
      update = BloodPressureSummaryViewUpdate(config),
      createEffectHandler = {
        val actions = object : BloodPressureSummaryViewUiActions {
          override fun openBloodPressureEntrySheet(patientUuid: UUID, currentFacility: Facility) {
            currentUiActions.openBloodPressureEntrySheet(patientUuid, currentFacility)
          }

          override fun openBloodPressureUpdateSheet(bpUuid: UUID) {
            currentUiActions.openBloodPressureUpdateSheet(bpUuid)
          }

          override fun showBloodPressureHistoryScreen(patientUuid: UUID) {
            currentUiActions.showBloodPressureHistoryScreen(patientUuid)
          }
        }
        effectHandlerFactory.create(actions).build()
      },
      events = loopEvents,
      onModelUpdate = { model ->
        currentOnModelUpdate(model)
        uiRenderer.render(model)
      },
      patientUuid, config, effectHandlerFactory, loopEvents
  )

  BloodPressureSummaryCardContent(
      modifier = modifier,
      summaryItems = state.summaryItems,
      canShowSeeAllButton = state.canShowSeeAllButton,
      onSeeAllClick = { events.onNext(SeeAllClicked) },
      onAddBPClick = { events.onNext(AddNewBloodPressureClicked) },
      onEditBPClick = { id -> events.onNext(BloodPressureClicked(id)) }
  )
}

@Composable
fun BloodPressureSummaryCardContent(
    summaryItems: List<BloodPressureSummaryItem>,
    canShowSeeAllButton: Boolean,
    onSeeAllClick: () -> Unit,
    onAddBPClick: () -> Unit,
    onEditBPClick: (UUID) -> Unit,
    modifier: Modifier = Modifier,
) {
  Card(
      modifier = modifier.fillMaxWidth(),
      shape = SimpleTheme.shapes.small
  ) {
    BloodPressureSummary(
        summaryItems = summaryItems,
        canShowSeeAllButton = canShowSeeAllButton,
        onSeeAllClick = onSeeAllClick,
        onAddBPClick = onAddBPClick,
        onEditBPClick = onEditBPClick
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun BloodPressureSummaryCardContentLongTextPreview() {
  SimpleTheme {
    BloodPressureSummaryCardContent(
        summaryItems = listOf(
            BloodPressureSummaryItem(
                id = UUID.fromString("0b6f6c3e-2d0b-4d43-8c55-9f1d2a3b4c5d"),
                systolic = 180,
                diastolic = 110,
                date = "12-September-2026",
                time = "11:45 pm",
                isHigh = true,
                canEdit = true,
            ),
        ),
        canShowSeeAllButton = true,
        onSeeAllClick = {},
        onAddBPClick = {},
        onEditBPClick = {}
    )
  }
}

@Preview
@Composable
private fun BloodPressureSummaryCardContentEmptyPreview() {
  SimpleTheme {
    BloodPressureSummaryCardContent(
        summaryItems = emptyList(),
        canShowSeeAllButton = false,
        onSeeAllClick = {},
        onAddBPClick = {},
        onEditBPClick = {}
    )
  }
}
