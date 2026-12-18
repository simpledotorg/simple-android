package org.simple.clinic.teleconsultlog.medicinefrequency.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.Divider
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency

const val MEDICINE_FREQUENCY_TITLE_TEST_TAG = "MEDICINE_FREQUENCY_TITLE"
const val MEDICINE_FREQUENCY_SAVE_TEST_TAG = "MEDICINE_FREQUENCY_SAVE"

fun medicineFrequencyTestTag(medicineFrequency: MedicineFrequency) = "MEDICINE_FREQUENCY_$medicineFrequency"

data class MedicineFrequencyOption(
    val medicineFrequency: MedicineFrequency,
    val label: String
)

@Composable
fun MedicineFrequencySheetView(
    title: String,
    options: List<MedicineFrequencyOption>,
    selectedFrequency: MedicineFrequency?,
    onFrequencySelected: (MedicineFrequency) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(
              start = dimensionResource(R.dimen.spacing_16),
              end = dimensionResource(R.dimen.spacing_16),
              bottom = dimensionResource(R.dimen.spacing_16)
          )
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_16))
            .testTag(MEDICINE_FREQUENCY_TITLE_TEST_TAG),
        text = title,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_16))
            .selectableGroup()
    ) {
      options.forEachIndexed { index, option ->
        if (index > 0) {
          Divider(
              modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)),
              color = SimpleTheme.colors.onSurface11
          )
        }

        FrequencyRadioButton(
            modifier = Modifier
                .padding(top = if (index > 0) dimensionResource(R.dimen.spacing_8) else dimensionResource(R.dimen.spacing_0))
                .testTag(medicineFrequencyTestTag(option.medicineFrequency)),
            text = option.label,
            selected = option.medicineFrequency == selectedFrequency,
            onClick = { onFrequencySelected(option.medicineFrequency) }
        )
      }
    }

    FilledButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_16))
            .testTag(MEDICINE_FREQUENCY_SAVE_TEST_TAG),
        onClick = onSaveClick
    ) {
      Text(text = stringResource(R.string.sheet_medicine_frequency_save).uppercase())
    }
  }
}

@Composable
private fun FrequencyRadioButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
          .padding(
              top = dimensionResource(R.dimen.spacing_16),
              bottom = dimensionResource(R.dimen.spacing_16),
              end = dimensionResource(R.dimen.spacing_16)
          ),
      verticalAlignment = Alignment.CenterVertically
  ) {
    RadioButton(
        selected = selected,
        onClick = null,
        colors = RadioButtonDefaults.colors(selectedColor = colorResource(R.color.simple_light_blue_500))
    )
    Text(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_16)),
        text = text,
        style = SimpleTheme.typography.material.body1,
        color = if (selected) SimpleTheme.colors.material.primary else SimpleTheme.colors.material.onSurface
    )
  }
}

private val previewOptions = listOf(
    MedicineFrequencyOption(MedicineFrequency.OD, "OD"),
    MedicineFrequencyOption(MedicineFrequency.BD, "BD"),
    MedicineFrequencyOption(MedicineFrequency.TDS, "TDS"),
    MedicineFrequencyOption(MedicineFrequency.QDS, "QDS")
)

@Preview
@Composable
private fun MedicineFrequencySheetViewPreview() {
  SimpleTheme {
    Surface {
      MedicineFrequencySheetView(
          title = "Amlodipine 10 mg",
          options = previewOptions,
          selectedFrequency = MedicineFrequency.BD,
          onFrequencySelected = {},
          onSaveClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun MedicineFrequencySheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      MedicineFrequencySheetView(
          title = "Hydrochlorothiazide with Telmisartan and Amlodipine 12.5 mg + 40 mg + 5 mg",
          options = listOf(
              MedicineFrequencyOption(MedicineFrequency.OD, "Once a day, in the morning after breakfast with water"),
              MedicineFrequencyOption(MedicineFrequency.BD, "Twice a day, in the morning and in the evening after food")
          ),
          selectedFrequency = null,
          onFrequencySelected = {},
          onSaveClick = {}
      )
    }
  }
}
