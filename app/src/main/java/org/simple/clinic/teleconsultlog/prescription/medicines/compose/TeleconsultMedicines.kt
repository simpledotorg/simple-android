package org.simple.clinic.teleconsultlog.prescription.medicines.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.patient.SyncStatus
import org.simple.clinic.storage.Timestamps
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency
import org.simple.clinic.teleconsultlog.prescription.medicines.DrugDurationClicked
import org.simple.clinic.teleconsultlog.prescription.medicines.DrugFrequencyClicked
import org.simple.clinic.teleconsultlog.prescription.medicines.EditMedicinesClicked
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicineItem
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesConfig
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesEffectHandler
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesEvent
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesInit
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesModel
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesUi
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesUiActions
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesUiRenderer
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesUpdate
import org.simple.clinic.widgets.UiEvent
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.simple.clinic.common.ui.components.TextButton
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import org.simple.clinic.common.ui.components.ErrorText

const val TELECONSULT_MEDICINES_EDIT_TEST_TAG = "TELECONSULT_MEDICINES_EDIT"
const val TELECONSULT_MEDICINES_EMPTY_TEST_TAG = "TELECONSULT_MEDICINES_EMPTY"
const val TELECONSULT_MEDICINES_REQUIRED_ERROR_TEST_TAG = "TELECONSULT_MEDICINES_REQUIRED_ERROR"

fun teleconsultMedicineNameTestTag(prescribedDrugUuid: UUID) = "TELECONSULT_MEDICINE_NAME_$prescribedDrugUuid"

fun teleconsultMedicineFrequencyTestTag(prescribedDrugUuid: UUID) = "TELECONSULT_MEDICINE_FREQUENCY_$prescribedDrugUuid"

fun teleconsultMedicineDurationTestTag(prescribedDrugUuid: UUID) = "TELECONSULT_MEDICINE_DURATION_$prescribedDrugUuid"

class TeleconsultMedicinesState : TeleconsultMedicinesUi {

  var medicines by mutableStateOf<List<PrescribedDrug>?>(null)
    private set

  var showNoMedicines by mutableStateOf(false)
    private set

  @get:StringRes
  var editButtonTextRes by mutableIntStateOf(R.string.view_teleconsult_medicines_edit)
    private set

  var showMedicinesRequiredError by mutableStateOf(false)
    private set

  fun showMedicinesRequiredError() {
    showMedicinesRequiredError = true
  }

  override fun renderMedicines(medicines: List<PrescribedDrug>) {
    this.medicines = medicines
    showNoMedicines = false
  }

  override fun showNoMedicines() {
    medicines = null
    showNoMedicines = true
  }

  override fun showAddButton() {
    editButtonTextRes = R.string.view_teleconsult_medicines_add
  }

  override fun showEditButton() {
    editButtonTextRes = R.string.view_teleconsult_medicines_edit
  }

  override fun hideMedicinesRequiredError() {
    showMedicinesRequiredError = false
  }
}

@Composable
fun TeleconsultMedicines(
    patientUuid: UUID,
    state: TeleconsultMedicinesState,
    effectHandlerFactory: TeleconsultMedicinesEffectHandler.Factory,
    config: TeleconsultMedicinesConfig,
    medicineFrequencyToLabelMap: Map<MedicineFrequency?, DrugFrequencyLabel>,
    sheetResults: Observable<UiEvent>,
    uiActions: TeleconsultMedicinesUiActions,
    modifier: Modifier = Modifier,
) {
  val viewEvents = remember { PublishSubject.create<UiEvent>() }
  val uiRenderer = remember(state) { TeleconsultMedicinesUiRenderer(state) }
  val currentUiActions by rememberUpdatedState(uiActions)
  val events = remember(sheetResults) {
    Observable
        .merge(viewEvents, sheetResults)
        .compose(ReportAnalyticsEvents())
        .cast<TeleconsultMedicinesEvent>()
  }

  MobiusLoopEffect(
      defaultModel = TeleconsultMedicinesModel.create(patientUuid = patientUuid),
      init = TeleconsultMedicinesInit(),
      update = TeleconsultMedicinesUpdate(),
      createEffectHandler = {
        val actions = object : TeleconsultMedicinesUiActions {
          override fun openEditMedicines(patientUuid: UUID) {
            currentUiActions.openEditMedicines(patientUuid)
          }

          override fun openDrugDurationSheet(prescription: PrescribedDrug) {
            currentUiActions.openDrugDurationSheet(prescription)
          }

          override fun openDrugFrequencySheet(prescription: PrescribedDrug) {
            currentUiActions.openDrugFrequencySheet(prescription)
          }
        }
        effectHandlerFactory.create(actions).build()
      },
      events = events,
      onModelUpdate = uiRenderer::render,
      patientUuid, effectHandlerFactory, events
  )

  val medicines = state.medicines
  val items = remember(medicines, config, medicineFrequencyToLabelMap) {
    medicines?.let {
      TeleconsultMedicineItem.from(
          medicines = it,
          defaultDuration = config.defaultDuration,
          defaultFrequency = config.defaultFrequency,
          medicineFrequencyToLabelMap = medicineFrequencyToLabelMap
      )
    }
  }

  TeleconsultMedicinesContent(
      modifier = modifier,
      medicines = items,
      showNoMedicines = state.showNoMedicines,
      editButtonTextRes = state.editButtonTextRes,
      showMedicinesRequiredError = state.showMedicinesRequiredError,
      onEditClick = { viewEvents.onNext(EditMedicinesClicked) },
      onDrugDurationClick = { viewEvents.onNext(DrugDurationClicked(it)) },
      onDrugFrequencyClick = { viewEvents.onNext(DrugFrequencyClicked(it)) }
  )
}

@Composable
fun TeleconsultMedicinesContent(
    medicines: List<TeleconsultMedicineItem>?,
    showNoMedicines: Boolean,
    @StringRes editButtonTextRes: Int,
    showMedicinesRequiredError: Boolean,
    onEditClick: () -> Unit,
    onDrugDurationClick: (PrescribedDrug) -> Unit,
    onDrugFrequencyClick: (PrescribedDrug) -> Unit,
    modifier: Modifier = Modifier,
) {
  Card(modifier = modifier.fillMaxWidth()) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_8)
              ),
          verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(R.string.view_teleconsult_medicines),
            style = SimpleTheme.typography.body0Medium,
            color = SimpleTheme.colors.material.onSurface
        )

        TextButton(
            modifier = Modifier
                .centeredWithoutHeight()
                .testTag(TELECONSULT_MEDICINES_EDIT_TEST_TAG),
            onClick = onEditClick
        ) {
          Text(text = stringResource(editButtonTextRes).uppercase())
        }
      }

      if (medicines != null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimensionResource(R.dimen.spacing_16),
                    top = dimensionResource(R.dimen.spacing_8),
                    end = dimensionResource(R.dimen.spacing_16),
                    bottom = dimensionResource(R.dimen.spacing_8)
                )
        ) {
          medicines.forEachIndexed { index, item ->
            key(item.prescribedDrug.uuid) {
              TeleconsultMedicineRow(
                  item = item,
                  onDrugDurationClick = { onDrugDurationClick(item.prescribedDrug) },
                  onDrugFrequencyClick = { onDrugFrequencyClick(item.prescribedDrug) }
              )
            }

            if (index < medicines.lastIndex) {
              Divider(color = SimpleTheme.colors.onSurface11)
            }
          }
        }
      }

      if (showNoMedicines) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = dimensionResource(R.dimen.spacing_16),
                    bottom = if (showMedicinesRequiredError) dimensionResource(R.dimen.spacing_0) else dimensionResource(R.dimen.spacing_16)
                )
                .testTag(TELECONSULT_MEDICINES_EMPTY_TEST_TAG),
            text = stringResource(R.string.drugsummaryview_no_medicines),
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.body1,
            color = SimpleTheme.colors.onSurface67
        )
      }

      if (showMedicinesRequiredError) {
        ErrorText(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = dimensionResource(R.dimen.spacing_8),
                    bottom = dimensionResource(R.dimen.spacing_16)
                )
                .testTag(TELECONSULT_MEDICINES_REQUIRED_ERROR_TEST_TAG),
            text = stringResource(R.string.view_teleconsult_medicines_required_error),
            textAlign = TextAlign.Center
        )
      }
    }
  }
}

private fun Modifier.centeredWithoutHeight() = layout { measurable, constraints ->
  val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
  layout(placeable.width, 0) {
    placeable.place(0, -placeable.height / 2)
  }
}

@Composable
private fun TeleconsultMedicineRow(
    item: TeleconsultMedicineItem,
    onDrugDurationClick: () -> Unit,
    onDrugFrequencyClick: () -> Unit,
) {
  val prescribedDrug = item.prescribedDrug
  val frequencyLabel = item.medicineFrequencyToLabelMap[prescribedDrug.frequency ?: item.defaultFrequency]!!.label
  val durationInDays = prescribedDrug.durationInDays ?: item.defaultDuration.toDays().toInt()

  Column(
      modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = dimensionResource(R.dimen.spacing_8))
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(teleconsultMedicineNameTestTag(prescribedDrug.uuid)),
        text = stringResource(R.string.list_item_teleconsult_medicines_name, prescribedDrug.name, prescribedDrug.dosage.toString()),
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )

    Row(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_4))) {
      DropDownTextButton(
          modifier = Modifier.testTag(teleconsultMedicineFrequencyTestTag(prescribedDrug.uuid)),
          text = frequencyLabel.uppercase(),
          onClick = onDrugFrequencyClick
      )

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_24)))

      DropDownTextButton(
          modifier = Modifier.testTag(teleconsultMedicineDurationTestTag(prescribedDrug.uuid)),
          text = pluralStringResource(R.plurals.list_item_teleconsult_medicine_duration, durationInDays, durationInDays.toString()),
          onClick = onDrugDurationClick
      )
    }
  }
}

@Composable
private fun DropDownTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier.clickable(onClick = onClick),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
        text = text,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.primary
    )
    Icon(
        painter = painterResource(R.drawable.ic_keyboard_arrow_down_24dp),
        contentDescription = null,
        tint = SimpleTheme.colors.material.primary
    )
  }
}

private fun previewDrug(uuid: String, name: String, dosage: String, durationInDays: Int?) = PrescribedDrug(
    uuid = UUID.fromString(uuid),
    name = name,
    dosage = dosage,
    rxNormCode = null,
    isDeleted = false,
    isProtocolDrug = true,
    patientUuid = UUID.fromString("7b4a5f1f-3a4f-4b7e-9d2c-1f1d6c8f6a01"),
    facilityUuid = UUID.fromString("0f2a1e5b-8c3d-4e6f-9a1b-2c3d4e5f6a02"),
    syncStatus = SyncStatus.DONE,
    timestamps = Timestamps(
        createdAt = Instant.parse("2020-09-15T00:00:00Z"),
        updatedAt = Instant.parse("2020-09-15T00:00:00Z"),
        deletedAt = null
    ),
    frequency = null,
    durationInDays = durationInDays,
    teleconsultationId = null
)

private val previewLabels = mapOf<MedicineFrequency?, DrugFrequencyLabel>(
    MedicineFrequency.OD to DrugFrequencyLabel(label = "OD"),
    MedicineFrequency.BD to DrugFrequencyLabel(label = "BD"),
    MedicineFrequency.TDS to DrugFrequencyLabel(label = "TDS"),
    MedicineFrequency.QDS to DrugFrequencyLabel(label = "QDS")
)

@Preview
@Composable
private fun TeleconsultMedicinesContentPreview() {
  SimpleTheme {
    TeleconsultMedicinesContent(
        medicines = TeleconsultMedicineItem.from(
            medicines = listOf(
                previewDrug("3f6b2c1a-4d5e-4f6a-8b7c-9d0e1f2a3b01", "Amlodipine", "5 mg", null),
                previewDrug("3f6b2c1a-4d5e-4f6a-8b7c-9d0e1f2a3b02", "Telmisartan", "40 mg", 1)
            ),
            defaultDuration = Duration.ofDays(30),
            defaultFrequency = MedicineFrequency.OD,
            medicineFrequencyToLabelMap = previewLabels
        ),
        showNoMedicines = false,
        editButtonTextRes = R.string.view_teleconsult_medicines_edit,
        showMedicinesRequiredError = false,
        onEditClick = {},
        onDrugDurationClick = {},
        onDrugFrequencyClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun TeleconsultMedicinesContentLongTextPreview() {
  SimpleTheme {
    TeleconsultMedicinesContent(
        medicines = TeleconsultMedicineItem.from(
            medicines = listOf(
                previewDrug("3f6b2c1a-4d5e-4f6a-8b7c-9d0e1f2a3b03", "Hydrochlorothiazide with Telmisartan and Amlodipine", "12.5 mg + 40 mg + 5 mg", 1000)
            ),
            defaultDuration = Duration.ofDays(30),
            defaultFrequency = MedicineFrequency.OD,
            medicineFrequencyToLabelMap = previewLabels
        ),
        showNoMedicines = false,
        editButtonTextRes = R.string.view_teleconsult_medicines_edit,
        showMedicinesRequiredError = false,
        onEditClick = {},
        onDrugDurationClick = {},
        onDrugFrequencyClick = {}
    )
  }
}

@Preview
@Composable
private fun TeleconsultMedicinesContentEmptyPreview() {
  SimpleTheme {
    TeleconsultMedicinesContent(
        medicines = null,
        showNoMedicines = true,
        editButtonTextRes = R.string.view_teleconsult_medicines_add,
        showMedicinesRequiredError = true,
        onEditClick = {},
        onDrugDurationClick = {},
        onDrugFrequencyClick = {}
    )
  }
}
