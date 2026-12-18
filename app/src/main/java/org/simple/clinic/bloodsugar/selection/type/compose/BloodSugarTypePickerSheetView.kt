package org.simple.clinic.bloodsugar.selection.type.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.BloodSugarMeasurementType
import org.simple.clinic.bloodsugar.Fasting
import org.simple.clinic.bloodsugar.HbA1c
import org.simple.clinic.bloodsugar.PostPrandial
import org.simple.clinic.bloodsugar.Random
import org.simple.clinic.common.ui.theme.SimpleTheme

const val BLOOD_SUGAR_TYPE_ITEM_TEST_TAG_PREFIX = "BLOOD_SUGAR_TYPE_ITEM_"

data class BloodSugarTypeListItem(
    @StringRes val nameRes: Int,
    val measurementType: BloodSugarMeasurementType
)

val bloodSugarTypes = listOf(
    BloodSugarTypeListItem(R.string.bloodsugartype_rbs, Random),
    BloodSugarTypeListItem(R.string.bloodsugartype_fbs, Fasting),
    BloodSugarTypeListItem(R.string.bloodsugartype_ppbs, PostPrandial),
    BloodSugarTypeListItem(R.string.bloodsugartype_hba1c, HbA1c)
)

fun bloodSugarTypeItemTestTag(index: Int) = "$BLOOD_SUGAR_TYPE_ITEM_TEST_TAG_PREFIX$index"

@Composable
fun BloodSugarTypePickerSheetView(
    types: List<BloodSugarTypeListItem>,
    onTypeSelected: (BloodSugarMeasurementType) -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_24)
            ),
        text = stringResource(R.string.bloodsugartype_picker_title),
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_8),
                end = dimensionResource(R.dimen.spacing_24)
            ),
        text = stringResource(R.string.bloodsugartype_picker_desc),
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )

    Column(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_16))) {
      types.forEachIndexed { index, type ->
        BloodSugarTypeItem(
            modifier = Modifier.testTag(bloodSugarTypeItemTestTag(index)),
            name = stringResource(type.nameRes),
            showDivider = index != types.lastIndex,
            onClick = { onTypeSelected(type.measurementType) }
        )
      }
    }
  }
}

@Composable
private fun BloodSugarTypeItem(
    name: String,
    showDivider: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .clickable(onClick = onClick)
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.spacing_24),
                vertical = dimensionResource(R.dimen.spacing_16)
            ),
        text = name,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )

    if (showDivider) {
      Divider(
          modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_16)),
          color = SimpleTheme.colors.onSurface11,
          thickness = 1.dp
      )
    }
  }
}

@Preview
@Composable
private fun BloodSugarTypePickerSheetViewPreview() {
  SimpleTheme {
    Surface {
      BloodSugarTypePickerSheetView(
          types = bloodSugarTypes,
          onTypeSelected = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun BloodSugarTypePickerSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      BloodSugarTypePickerSheetView(
          types = bloodSugarTypes,
          onTypeSelected = {}
      )
    }
  }
}
