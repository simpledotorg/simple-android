package org.simple.clinic.summary.bloodsugar.compose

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
import com.f2prateek.rx.preferences2.Preference
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.Subject
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.bloodsugar.BloodSugarMeasurement
import org.simple.clinic.bloodsugar.BloodSugarMeasurementType
import org.simple.clinic.bloodsugar.BloodSugarReading
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.PostPrandial
import org.simple.clinic.bloodsugar.Unknown
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.facility.Facility
import org.simple.clinic.feature.Feature.EditBloodSugar
import org.simple.clinic.feature.Features
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.summary.bloodsugar.BloodSugarClicked
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryConfig
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryViewEffectHandler
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryViewEvent
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryViewInit
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryViewModel
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryViewUi
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryViewUiRenderer
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryViewUpdate
import org.simple.clinic.summary.bloodsugar.NewBloodSugarClicked
import org.simple.clinic.summary.bloodsugar.SeeAllClicked
import org.simple.clinic.summary.bloodsugar.UiActions
import org.simple.clinic.summary.bloodsugar.ui.BloodSugarSummary
import org.simple.clinic.summary.bloodsugar.ui.BloodSugarSummaryItem
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.toLocalDateAtZone
import java.time.Duration
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID


class BloodSugarSummaryState(
    private val bloodSugarSummaryConfig: BloodSugarSummaryConfig,
    private val utcClock: UtcClock,
    private val userClock: UserClock,
    private val dateFormatter: DateTimeFormatter,
    private val timeFormatter: DateTimeFormatter,
    private val features: Features,
    private val bloodSugarUnitPreference: Preference<BloodSugarUnitPreference>,
) : BloodSugarSummaryViewUi {

  var summaryItems by mutableStateOf(emptyList<BloodSugarSummaryItem>())
    private set

  var canShowSeeAllButton by mutableStateOf(false)
    private set

  override fun showBloodSugarSummary(bloodSugars: List<BloodSugarMeasurement>) {
    summaryItems = generateBloodSugarSummaryItems(bloodSugars)
  }

  override fun showNoBloodSugarsView() {
    summaryItems = emptyList()
  }

  override fun showSeeAllButton() {
    canShowSeeAllButton = true
  }

  override fun hideSeeAllButton() {
    canShowSeeAllButton = false
  }

  private fun generateBloodSugarSummaryItems(bloodSugarMeasurements: List<BloodSugarMeasurement>): List<BloodSugarSummaryItem> {
    val measurementsByDate = bloodSugarMeasurements.groupBy { item -> item.recordedAt.atZone(utcClock.zone).toLocalDate() }

    return measurementsByDate.mapValues { (_, measurementList) ->
      val hasMultipleMeasurementsInSameDate = measurementList.size > 1
      measurementList.map { measurement ->
        val recordedAt = measurement.recordedAt.toLocalDateAtZone(userClock.zone)
        val bloodSugarTime = if (hasMultipleMeasurementsInSameDate) {
          timeFormatter.format(measurement.recordedAt.atZone(userClock.zone))
        } else {
          null
        }

        BloodSugarSummaryItem(
            id = measurement.uuid,
            reading = measurement.reading,
            measurementUnit = bloodSugarUnitPreference.get(),
            date = dateFormatter.format(recordedAt),
            time = bloodSugarTime,
            canEdit = isBloodSugarEditable(measurement)
        )
      }
    }.values.flatten()
  }

  private fun isBloodSugarEditable(measurement: BloodSugarMeasurement): Boolean {
    if (features.isDisabled(EditBloodSugar) || measurement.reading.type is Unknown) {
      return false
    }
    val now = Instant.now(utcClock)
    val createdAt = measurement.timestamps.createdAt

    val durationSinceBloodSugarCreated = Duration.between(createdAt, now)
    return durationSinceBloodSugarCreated <= bloodSugarSummaryConfig.bloodSugarEditableDuration
  }
}

@Composable
fun BloodSugarSummaryCard(
    patientUuid: UUID,
    state: BloodSugarSummaryState,
    config: BloodSugarSummaryConfig,
    effectHandlerFactory: BloodSugarSummaryViewEffectHandler.Factory,
    events: Subject<BloodSugarSummaryViewEvent>,
    uiActions: UiActions,
    onModelUpdate: (BloodSugarSummaryViewModel) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
  val uiRenderer = remember(state, config) { BloodSugarSummaryViewUiRenderer(state, config) }
  val loopEvents = remember(events) {
    events
        .compose(ReportAnalyticsEvents())
        .cast<BloodSugarSummaryViewEvent>()
  }
  val currentUiActions by rememberUpdatedState(uiActions)
  val currentOnModelUpdate by rememberUpdatedState(onModelUpdate)

  MobiusLoopEffect(
      defaultModel = BloodSugarSummaryViewModel.create(patientUuid),
      init = BloodSugarSummaryViewInit(),
      update = BloodSugarSummaryViewUpdate(),
      createEffectHandler = {
        val actions = object : UiActions {
          override fun showBloodSugarTypeSelector(currentFacility: Facility) {
            currentUiActions.showBloodSugarTypeSelector(currentFacility)
          }

          override fun showBloodSugarHistoryScreen(patientUuid: UUID) {
            currentUiActions.showBloodSugarHistoryScreen(patientUuid)
          }

          override fun openBloodSugarUpdateSheet(
              bloodSugarMeasurementUuid: UUID,
              measurementType: BloodSugarMeasurementType
          ) {
            currentUiActions.openBloodSugarUpdateSheet(bloodSugarMeasurementUuid, measurementType)
          }
        }
        effectHandlerFactory.create(actions).build()
      },
      events = loopEvents,
      onModelUpdate = { model ->
        currentOnModelUpdate(model)
        uiRenderer.render(model)
      },
      patientUuid, effectHandlerFactory, loopEvents
  )

  if (visible) {
    BloodSugarSummaryCardContent(
        modifier = modifier,
        summaryItems = state.summaryItems,
        canShowSeeAllButton = state.canShowSeeAllButton,
        onSeeAllClick = { events.onNext(SeeAllClicked) },
        onAddBloodSugarClick = { events.onNext(NewBloodSugarClicked) },
        onEditBloodSugarClick = { id, type -> events.onNext(BloodSugarClicked(id = id, measurementType = type)) }
    )
  }
}

@Composable
fun BloodSugarSummaryCardContent(
    summaryItems: List<BloodSugarSummaryItem>,
    canShowSeeAllButton: Boolean,
    onSeeAllClick: () -> Unit,
    onAddBloodSugarClick: () -> Unit,
    onEditBloodSugarClick: (UUID, BloodSugarMeasurementType) -> Unit,
    modifier: Modifier = Modifier,
) {
  Card(
      modifier = modifier.fillMaxWidth(),
      shape = SimpleTheme.shapes.small
  ) {
    BloodSugarSummary(
        summaryItems = summaryItems,
        canShowSeeAllButton = canShowSeeAllButton,
        onSeeAllClick = onSeeAllClick,
        onAddBPClick = onAddBloodSugarClick,
        onEditBPClick = onEditBloodSugarClick
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun BloodSugarSummaryCardContentLongTextPreview() {
  SimpleTheme {
    BloodSugarSummaryCardContent(
        summaryItems = listOf(
            BloodSugarSummaryItem(
                id = UUID.fromString("6f3c2b1a-9d8e-4f7a-8b6c-5d4e3f2a1b0c"),
                reading = BloodSugarReading(
                    value = "320",
                    type = PostPrandial
                ),
                measurementUnit = BloodSugarUnitPreference.Mg,
                date = "12-September-2026",
                time = "11:45 pm",
                canEdit = true,
            ),
        ),
        canShowSeeAllButton = true,
        onSeeAllClick = {},
        onAddBloodSugarClick = {},
        onEditBloodSugarClick = { _, _ -> }
    )
  }
}

@Preview
@Composable
private fun BloodSugarSummaryCardContentEmptyPreview() {
  SimpleTheme {
    BloodSugarSummaryCardContent(
        summaryItems = emptyList(),
        canShowSeeAllButton = false,
        onSeeAllClick = {},
        onAddBloodSugarClick = {},
        onEditBloodSugarClick = { _, _ -> }
    )
  }
}
