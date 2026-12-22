package org.simple.clinic.drugs.selection.compose

import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleInverseTheme
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.common.ui.components.clipGroupedCardItemShadow
import org.simple.clinic.drugs.selection.AddNewPrescriptionListItem
import org.simple.clinic.drugs.selection.CustomPrescribedDrugListItem
import org.simple.clinic.drugs.selection.DrugListItem
import org.simple.clinic.drugs.selection.ProtocolDrugListItem
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import org.simple.clinic.patient.SyncStatus
import org.simple.clinic.storage.Timestamps
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency
import java.time.Instant
import java.util.UUID
import org.simple.clinic.common.ui.components.ButtonFrame
import org.simple.clinic.common.ui.components.GroupedCardShapes

const val EDIT_MEDICINES_BACK_TEST_TAG = "EDIT_MEDICINES_BACK"
const val EDIT_MEDICINES_LIST_TEST_TAG = "EDIT_MEDICINES_LIST"
const val EDIT_MEDICINES_ADD_NEW_PRESCRIPTION_TEST_TAG = "EDIT_MEDICINES_ADD_NEW_PRESCRIPTION"
const val EDIT_MEDICINES_DONE_TEST_TAG = "EDIT_MEDICINES_DONE"
const val EDIT_MEDICINES_REFILL_TEST_TAG = "EDIT_MEDICINES_REFILL"

fun protocolDrugItemTestTag(drugName: String) = "EDIT_MEDICINES_PROTOCOL_DRUG_$drugName"

fun customDrugItemTestTag(prescribedDrugUuid: UUID) = "EDIT_MEDICINES_CUSTOM_DRUG_$prescribedDrugUuid"

@Composable
fun EditMedicinesScreenView(
    drugs: List<DrugListItem>,
    showDoneButton: Boolean,
    showRefillMedicineButton: Boolean,
    onBackClick: () -> Unit,
    onProtocolDrugClick: (drugName: String, prescribedDrug: PrescribedDrug?) -> Unit,
    onCustomDrugClick: (PrescribedDrug) -> Unit,
    onAddNewPrescriptionClick: () -> Unit,
    onDoneClick: () -> Unit,
    onRefillMedicineClick: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(EDIT_MEDICINES_BACK_TEST_TAG),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null
            )
          }
        },
        title = {
          Text(
              text = stringResource(R.string.patient_prescribeddrugs_screen_title),
              maxLines = 1
          )
        }
    )

    DrugsList(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        drugs = drugs,
        onProtocolDrugClick = onProtocolDrugClick,
        onCustomDrugClick = onCustomDrugClick,
        onAddNewPrescriptionClick = onAddNewPrescriptionClick
    )

    ButtonFrame {
      if (showDoneButton) {
        FilledButton(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(EDIT_MEDICINES_DONE_TEST_TAG),
            onClick = onDoneClick
        ) {
          Text(text = stringResource(R.string.patientsummary_finish_saving_patient).uppercase())
        }
      }

      if (showRefillMedicineButton) {
        FilledButton(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.spacing_8))
                .fillMaxWidth()
                .testTag(EDIT_MEDICINES_REFILL_TEST_TAG),
            onClick = onRefillMedicineClick
        ) {
          Text(text = stringResource(R.string.patientsummary_finish_refill_medicine).uppercase())
        }
      }
    }
  }
}

@Composable
private fun DrugsList(
    drugs: List<DrugListItem>,
    onProtocolDrugClick: (drugName: String, prescribedDrug: PrescribedDrug?) -> Unit,
    onCustomDrugClick: (PrescribedDrug) -> Unit,
    onAddNewPrescriptionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val previousKeys = remember { mutableListOf<Any>() }

  LaunchedEffect(drugs) {
    val keys = drugs.map(::itemKey)
    val isSingleItemInsertedAtTop = previousKeys.isNotEmpty() &&
        keys.firstOrNull() !in previousKeys &&
        keys.getOrNull(1)?.let { it in previousKeys } != false
    previousKeys.clear()
    previousKeys.addAll(keys)

    if (isSingleItemInsertedAtTop) {
      listState.animateScrollToItem(0)
    }
  }

  LazyColumn(
      modifier = modifier
          .padding(dimensionResource(R.dimen.spacing_8))
          .testTag(EDIT_MEDICINES_LIST_TEST_TAG),
      state = listState,
      contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.spacing_16))
  ) {
    items(
        items = drugs,
        key = ::itemKey,
        contentType = { it::class.simpleName }
    ) { item ->
      val itemModifier = Modifier.animateItem()
      when (item) {
        is ProtocolDrugListItem -> PrescribedDrugItem(
            modifier = itemModifier.testTag(protocolDrugItemTestTag(item.drugName)),
            name = item.drugName,
            dosageAndFrequency = item.dosageAndFrequency.takeIf { item.prescribedDrug != null },
            isChecked = item.prescribedDrug != null,
            hasTopCorners = item.hasTopCorners,
            onClick = { onProtocolDrugClick(item.drugName, item.prescribedDrug) }
        )

        is CustomPrescribedDrugListItem -> PrescribedDrugItem(
            modifier = itemModifier.testTag(customDrugItemTestTag(item.prescribedDrug.uuid)),
            name = item.prescribedDrug.name,
            dosageAndFrequency = item.dosageAndFrequency,
            isChecked = true,
            hasTopCorners = item.hasTopCorners,
            onClick = { onCustomDrugClick(item.prescribedDrug) }
        )

        AddNewPrescriptionListItem -> AddNewPrescriptionItem(
            modifier = itemModifier,
            onClick = onAddNewPrescriptionClick
        )
      }
    }
  }
}

private fun itemKey(item: DrugListItem): Any = when (item) {
  is ProtocolDrugListItem -> item.prescribedDrug?.uuid ?: "protocol_drug_${item.id}"
  is CustomPrescribedDrugListItem -> item.prescribedDrug.uuid
  AddNewPrescriptionListItem -> "add_new_prescription"
}

@Composable
private fun PrescribedDrugItem(
    name: String,
    dosageAndFrequency: String?,
    isChecked: Boolean,
    hasTopCorners: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val primaryColor = SimpleTheme.colors.material.primary

  Surface(
      modifier = modifier
          .fillMaxWidth()
          .clipGroupedCardItemShadow(
              shadowExtent = dimensionResource(R.dimen.spacing_8),
              showTopShadow = hasTopCorners
          ),
      shape = if (hasTopCorners) GroupedCardShapes.top else RectangleShape,
      elevation = dimensionResource(R.dimen.spacing_1)
  ) {
    Column(
        modifier = Modifier.toggleable(
            value = isChecked,
            role = Role.Checkbox,
            onValueChange = { onClick() }
        )
    ) {
      Row(
          modifier = Modifier.heightIn(min = dimensionResource(R.dimen.spacing_48)),
          verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
          Checkbox(
              modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_4)),
              checked = isChecked,
              onCheckedChange = null,
              colors = CheckboxDefaults.colors(
                  checkedColor = colorResource(org.simple.clinic.common.R.color.simple_light_blue_500),
                  uncheckedColor = SimpleTheme.colors.onSurface67
              )
          )
          Text(
              modifier = Modifier.padding(
                  start = dimensionResource(R.dimen.spacing_12),
                  end = dimensionResource(R.dimen.spacing_8)
              ),
              text = name,
              style = SimpleTheme.typography.material.body1,
              color = SimpleTheme.colors.material.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
        }

        if (dosageAndFrequency != null) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = dosageAndFrequency,
                style = SimpleTheme.typography.material.body1,
                color = primaryColor
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_4)))
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right_blue1_24dp),
                contentDescription = null,
                tint = primaryColor
            )
          }
        }
      }

      Divider(
          modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_8)),
          color = SimpleTheme.colors.onSurface11
      )
    }
  }
}

@Composable
private fun AddNewPrescriptionItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Surface(
      modifier = modifier
          .fillMaxWidth()
          .clipGroupedCardItemShadow(
              shadowExtent = dimensionResource(R.dimen.spacing_8),
              showBottomShadow = true
          ),
      shape = GroupedCardShapes.bottom,
      elevation = dimensionResource(R.dimen.spacing_1)
  ) {
    SimpleInverseTheme {
      FilledButton(
          modifier = Modifier
              .padding(dimensionResource(R.dimen.spacing_8))
              .fillMaxWidth()
              .testTag(EDIT_MEDICINES_ADD_NEW_PRESCRIPTION_TEST_TAG),
          icon = {
            Icon(
                painter = painterResource(R.drawable.ic_add_medicines),
                contentDescription = null
            )
          },
          onClick = onClick
      ) {
        Text(text = stringResource(R.string.patient_prescribeddrugs_add_custom_prescription).uppercase())
      }
    }
  }
}

private val previewMedicineFrequencyToLabelMap = mapOf<MedicineFrequency?, DrugFrequencyLabel>(
    null to DrugFrequencyLabel(label = "None"),
    MedicineFrequency.OD to DrugFrequencyLabel(label = "OD"),
    MedicineFrequency.BD to DrugFrequencyLabel(label = "BD"),
    MedicineFrequency.TDS to DrugFrequencyLabel(label = "TDS"),
    MedicineFrequency.QDS to DrugFrequencyLabel(label = "QDS")
)

private fun previewPrescribedDrug(
    uuid: String,
    name: String,
    dosage: String?,
    frequency: MedicineFrequency?,
    isProtocolDrug: Boolean,
) = PrescribedDrug(
    uuid = UUID.fromString(uuid),
    name = name,
    dosage = dosage,
    rxNormCode = null,
    isDeleted = false,
    isProtocolDrug = isProtocolDrug,
    patientUuid = UUID.fromString("0b4d9a39-5d6c-4f7e-8a2b-1c3d5e7f9a0b"),
    facilityUuid = UUID.fromString("1c5eab4a-6e7d-4a8f-9b3c-2d4e6f8a0b1c"),
    syncStatus = SyncStatus.DONE,
    timestamps = Timestamps(createdAt = Instant.EPOCH, updatedAt = Instant.EPOCH, deletedAt = null),
    frequency = frequency,
    durationInDays = null,
    teleconsultationId = null
)

@Composable
private fun EditMedicinesScreenPreview(
    drugs: List<DrugListItem>,
    showDoneButton: Boolean,
) {
  SimpleTheme {
    EditMedicinesScreenView(
        drugs = drugs + AddNewPrescriptionListItem,
        showDoneButton = showDoneButton,
        showRefillMedicineButton = !showDoneButton,
        onBackClick = {},
        onProtocolDrugClick = { _, _ -> },
        onCustomDrugClick = {},
        onAddNewPrescriptionClick = {},
        onDoneClick = {},
        onRefillMedicineClick = {}
    )
  }
}

@Preview
@Composable
private fun EditMedicinesScreenViewPreview() {
  EditMedicinesScreenPreview(
      drugs = listOf(
          CustomPrescribedDrugListItem(
              prescribedDrug = previewPrescribedDrug("2d6fbc5b-7f8e-4b9a-8c4d-3e5f7a9b1c2d", "Atenolol", "25 mg", MedicineFrequency.BD, false),
              hasTopCorners = true,
              medicineFrequencyToLabelMap = previewMedicineFrequencyToLabelMap
          ),
          ProtocolDrugListItem(
              id = 0,
              drugName = "Amlodipine",
              prescribedDrug = previewPrescribedDrug("3e7acd6c-8a9f-4cab-9d5e-4f6a8b0c2d3e", "Amlodipine", "5 mg", MedicineFrequency.OD, true),
              hasTopCorners = false,
              medicineFrequencyToLabelMap = previewMedicineFrequencyToLabelMap
          ),
          ProtocolDrugListItem(
              id = 1,
              drugName = "Telmisartan",
              prescribedDrug = null,
              hasTopCorners = false,
              medicineFrequencyToLabelMap = previewMedicineFrequencyToLabelMap
          )
      ),
      showDoneButton = true
  )
}

@Preview(locale = "bn-rBD")
@Composable
private fun EditMedicinesScreenViewLongTextPreview() {
  EditMedicinesScreenPreview(
      drugs = listOf(
          CustomPrescribedDrugListItem(
              prescribedDrug = previewPrescribedDrug("4f8bde7d-9bad-4dbc-8e6f-5a7b9c1d3e4f", "Losartan Potassium and Hydrochlorothiazide combination tablet", "50 mg / 12.5 mg", MedicineFrequency.TDS, false),
              hasTopCorners = true,
              medicineFrequencyToLabelMap = previewMedicineFrequencyToLabelMap
          ),
          ProtocolDrugListItem(
              id = 0,
              drugName = "Hydrochlorothiazide",
              prescribedDrug = null,
              hasTopCorners = false,
              medicineFrequencyToLabelMap = previewMedicineFrequencyToLabelMap
          )
      ),
      showDoneButton = false
  )
}
