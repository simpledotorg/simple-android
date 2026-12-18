package org.simple.clinic.bloodsugar.unitselection.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.RadioButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.common.ui.theme.SimpleTheme

const val BLOOD_SUGAR_UNIT_MG_TEST_TAG = "BLOOD_SUGAR_UNIT_MG"
const val BLOOD_SUGAR_UNIT_MMOL_TEST_TAG = "BLOOD_SUGAR_UNIT_MMOL"

@Composable
fun BloodSugarUnitSelectionView(
    selectedUnit: BloodSugarUnitPreference?,
    onUnitSelected: (BloodSugarUnitPreference) -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(horizontal = dimensionResource(R.dimen.spacing_16))
          .selectableGroup()
  ) {
    BloodSugarUnitRadioButton(
        modifier = Modifier.testTag(BLOOD_SUGAR_UNIT_MG_TEST_TAG),
        text = stringResource(R.string.bloodsugarentry_mg_dl),
        selected = selectedUnit == BloodSugarUnitPreference.Mg,
        onClick = { onUnitSelected(BloodSugarUnitPreference.Mg) }
    )

    BloodSugarUnitRadioButton(
        modifier = Modifier.testTag(BLOOD_SUGAR_UNIT_MMOL_TEST_TAG),
        text = stringResource(R.string.bloodsugarentry_mmol_l),
        selected = selectedUnit == BloodSugarUnitPreference.Mmol,
        onClick = { onUnitSelected(BloodSugarUnitPreference.Mmol) }
    )
  }
}

@Composable
private fun BloodSugarUnitRadioButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .selectable(
              selected = selected,
              role = Role.RadioButton,
              onClick = onClick
          )
          .padding(vertical = dimensionResource(R.dimen.spacing_16)),
      verticalAlignment = Alignment.CenterVertically
  ) {
    RadioButton(
        selected = selected,
        onClick = null
    )

    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

    Text(
        text = text,
        style = SimpleTheme.typography.body0,
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

@Preview
@Composable
private fun BloodSugarUnitSelectionViewPreview() {
  SimpleTheme {
    Surface {
      BloodSugarUnitSelectionView(
          selectedUnit = BloodSugarUnitPreference.Mg,
          onUnitSelected = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun BloodSugarUnitSelectionViewLongTextPreview() {
  SimpleTheme {
    Surface {
      BloodSugarUnitSelectionView(
          selectedUnit = BloodSugarUnitPreference.Mmol,
          onUnitSelected = {}
      )
    }
  }
}
