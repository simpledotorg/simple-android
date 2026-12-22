package org.simple.clinic.summary.prescribeddrugs.compose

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
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.Subject
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.facility.Facility
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.patient.SyncStatus
import org.simple.clinic.storage.Timestamps
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryEffectHandler
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryEvent
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryInit
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryModel
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryUi
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryUiActions
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryUiRenderer
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryUpdate
import org.simple.clinic.summary.prescribeddrugs.PatientSummaryUpdateDrugsClicked
import org.simple.clinic.summary.prescribeddrugs.ui.DrugSummary
import org.simple.clinic.util.RealUserClock
import org.simple.clinic.util.UserClock
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID


class DrugSummaryState : DrugSummaryUi {

  var prescribedDrugs by mutableStateOf<List<PrescribedDrug>>(emptyList())
    private set

  override fun populatePrescribedDrugs(prescribedDrugs: List<PrescribedDrug>) {
    this.prescribedDrugs = prescribedDrugs.sortedBy { it.name }
  }
}

@Composable
fun DrugSummaryCard(
    patientUuid: UUID,
    drugDateFormatter: DateTimeFormatter,
    userClock: UserClock,
    effectHandlerFactory: DrugSummaryEffectHandler.Factory,
    events: Subject<DrugSummaryEvent>,
    uiActions: DrugSummaryUiActions,
    onModelUpdate: (DrugSummaryModel) -> Unit,
    modifier: Modifier = Modifier,
) {
  val state = remember { DrugSummaryState() }
  val uiRenderer = remember(state) { DrugSummaryUiRenderer(state) }
  val loopEvents = remember(events) {
    events
        .compose(ReportAnalyticsEvents())
        .share()
        .ofType<DrugSummaryEvent>()
  }
  val currentUiActions by rememberUpdatedState(uiActions)
  val currentOnModelUpdate by rememberUpdatedState(onModelUpdate)

  MobiusLoopEffect(
      defaultModel = DrugSummaryModel.create(patientUuid = patientUuid),
      init = DrugSummaryInit(),
      update = DrugSummaryUpdate(),
      createEffectHandler = {
        val actions = object : DrugSummaryUiActions {
          override fun showUpdatePrescribedDrugsScreen(patientUuid: UUID, currentFacility: Facility) {
            currentUiActions.showUpdatePrescribedDrugsScreen(patientUuid, currentFacility)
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

  DrugSummaryCardContent(
      modifier = modifier,
      prescribedDrugs = state.prescribedDrugs,
      drugDateFormatter = drugDateFormatter,
      userClock = userClock,
      onEditMedicinesClick = { events.onNext(PatientSummaryUpdateDrugsClicked()) }
  )
}

@Composable
fun DrugSummaryCardContent(
    prescribedDrugs: List<PrescribedDrug>,
    drugDateFormatter: DateTimeFormatter,
    userClock: UserClock,
    onEditMedicinesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Card(
      modifier = modifier.fillMaxWidth(),
      shape = SimpleTheme.shapes.small
  ) {
    DrugSummary(
        prescribedDrugs = prescribedDrugs,
        drugDateFormatter = drugDateFormatter,
        userClock = userClock,
        onEditMedicinesClick = onEditMedicinesClick
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun DrugSummaryCardContentLongTextPreview() {
  SimpleTheme {
    DrugSummaryCardContent(
        prescribedDrugs = listOf(
            PrescribedDrug(
                uuid = UUID.fromString("0a2a4c0a-4f5c-4c55-9b7e-0a6c8a4f2f11"),
                name = "Amlodipine besylate extended release with a very long name",
                dosage = "10 mg once a day after breakfast",
                rxNormCode = null,
                isDeleted = false,
                isProtocolDrug = true,
                patientUuid = UUID.fromString("7c0f6a52-2d5b-4b3c-8f7b-4b8a2b9a1d10"),
                facilityUuid = UUID.fromString("5b0c3e17-6b2a-4b8c-9d5c-0d4a1e9f8a22"),
                syncStatus = SyncStatus.DONE,
                timestamps = Timestamps(
                    createdAt = Instant.parse("2026-01-01T00:00:00Z"),
                    updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
                    deletedAt = null,
                ),
                frequency = null,
                durationInDays = null,
                teleconsultationId = null
            )
        ),
        drugDateFormatter = DateTimeFormatter.ISO_DATE,
        userClock = RealUserClock(ZoneId.systemDefault()),
        onEditMedicinesClick = {}
    )
  }
}

@Preview
@Composable
private fun DrugSummaryCardContentEmptyPreview() {
  SimpleTheme {
    DrugSummaryCardContent(
        prescribedDrugs = emptyList(),
        drugDateFormatter = DateTimeFormatter.ISO_DATE,
        userClock = RealUserClock(ZoneId.systemDefault()),
        onEditMedicinesClick = {}
    )
  }
}
