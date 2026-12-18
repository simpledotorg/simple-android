package org.simple.clinic.drugs.selection.dosage.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.drugs.selection.dosage.DosageListItem
import org.simple.clinic.drugs.selection.dosage.DosageListItem.WithDosage
import org.simple.clinic.drugs.selection.dosage.DosageListItem.WithoutDosage
import org.simple.clinic.protocol.ProtocolDrug
import java.time.Instant
import java.util.UUID

const val DOSAGE_PICKER_TITLE_TEST_TAG = "DOSAGE_PICKER_TITLE"
const val DOSAGE_PICKER_NONE_TEST_TAG = "DOSAGE_PICKER_NONE"

fun dosageItemTestTag(protocolDrugUuid: UUID) = "DOSAGE_PICKER_DOSAGE_$protocolDrugUuid"

@Composable
fun DosagePickerSheetView(
    drugName: String,
    dosages: List<DosageListItem>,
    onDosageClick: (ProtocolDrug) -> Unit,
    onNoneClick: () -> Unit,
) {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = dimensionResource(R.dimen.spacing_8))
  ) {
    Text(
        modifier = Modifier
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_24),
                bottom = dimensionResource(R.dimen.spacing_12)
            )
            .testTag(DOSAGE_PICKER_TITLE_TEST_TAG),
        text = stringResource(R.string.prescribed_drug_with_dosages_sheet_drug_name, drugName),
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Column(
        modifier = Modifier
            .weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
    ) {
      dosages.forEachIndexed { index, item ->
        key(item.key()) {
          when (item) {
            is WithDosage -> DosageItem(
                modifier = Modifier.testTag(dosageItemTestTag(item.protocolDrug.uuid)),
                text = item.protocolDrug.dosage,
                color = SimpleTheme.colors.onSurface67,
                onClick = { onDosageClick(item.protocolDrug) }
            )

            is WithoutDosage -> DosageItem(
                modifier = Modifier.testTag(DOSAGE_PICKER_NONE_TEST_TAG),
                text = if (item.hasExistingPrescription) {
                  stringResource(R.string.prescribed_drugs_dosage_remove)
                } else {
                  stringResource(R.string.prescribed_drugs_dosage_none)
                },
                color = if (item.hasExistingPrescription) {
                  SimpleTheme.colors.material.error
                } else {
                  SimpleTheme.colors.onSurface67
                },
                onClick = onNoneClick
            )
          }

          if (index != dosages.lastIndex) {
            Divider(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_24)),
                color = SimpleTheme.colors.onSurface11
            )
          }
        }
      }
    }
  }
}

private fun DosageListItem.key(): Any {
  return when (this) {
    is WithDosage -> protocolDrug.uuid
    is WithoutDosage -> WithoutDosage::class
  }
}

@Composable
private fun DosageItem(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Text(
      modifier = modifier
          .fillMaxWidth()
          .clickable(onClick = onClick)
          .padding(
              horizontal = dimensionResource(R.dimen.spacing_24),
              vertical = dimensionResource(R.dimen.spacing_16)
          ),
      text = text,
      style = SimpleTheme.typography.material.body1,
      color = color
  )
}

private fun previewProtocolDrug(uuid: String, name: String, dosage: String) = ProtocolDrug(
    uuid = UUID.fromString(uuid),
    protocolUuid = UUID.fromString("e9b2d8e4-6f5c-4b0a-9e3d-2a1b7c4d5e6f"),
    name = name,
    rxNormCode = null,
    dosage = dosage,
    createdAt = Instant.EPOCH,
    updatedAt = Instant.EPOCH,
    deletedAt = null,
    order = 0
)

@Preview
@Composable
private fun DosagePickerSheetViewPreview() {
  SimpleTheme {
    Surface {
      DosagePickerSheetView(
          drugName = "Amlodipine",
          dosages = DosageListItem.from(
              protocolDrugs = listOf(
                  previewProtocolDrug("1b0d3f8e-3c9a-4d1e-8f2b-6a7c5e4d3b21", "Amlodipine", "5 mg"),
                  previewProtocolDrug("2c1e4a9f-4d0b-4e2f-9a3c-7b8d6f5e4c32", "Amlodipine", "10 mg")
              ),
              hasExistingPrescription = false
          ),
          onDosageClick = {},
          onNoneClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun DosagePickerSheetViewWithExistingPrescriptionPreview() {
  SimpleTheme {
    Surface {
      DosagePickerSheetView(
          drugName = "Telmisartan",
          dosages = DosageListItem.from(
              protocolDrugs = listOf(
                  previewProtocolDrug("3d2f5b0a-5e1c-4f3a-8b4d-8c9e7a6f5d43", "Telmisartan", "40 mg"),
                  previewProtocolDrug("4e3a6c1b-6f2d-4a4b-9c5e-9daf8b7a6e54", "Telmisartan", "80 mg")
              ),
              hasExistingPrescription = true
          ),
          onDosageClick = {},
          onNoneClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun DosagePickerSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      DosagePickerSheetView(
          drugName = "Losartan Potassium and Hydrochlorothiazide combination tablet",
          dosages = DosageListItem.from(
              protocolDrugs = listOf(
                  previewProtocolDrug("5f4b7d2c-7a3e-4b5c-8d6f-aeb09c8b7f65", "Losartan", "50 mg Losartan Potassium with 12.5 mg Hydrochlorothiazide, once a day after food")
              ),
              hasExistingPrescription = true
          ),
          onDosageClick = {},
          onNoneClick = {}
      )
    }
  }
}
