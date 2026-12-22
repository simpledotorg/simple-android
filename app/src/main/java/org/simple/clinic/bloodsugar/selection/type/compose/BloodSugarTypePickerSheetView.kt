package org.simple.clinic.bloodsugar.selection.type.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.BloodSugarMeasurementType
import org.simple.clinic.bloodsugar.Fasting
import org.simple.clinic.bloodsugar.HbA1c
import org.simple.clinic.bloodsugar.PostPrandial
import org.simple.clinic.bloodsugar.Random
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.SheetHeader
import org.simple.clinic.common.ui.components.SheetOptionItem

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
    SheetHeader(
        title = stringResource(R.string.bloodsugartype_picker_title),
        description = stringResource(R.string.bloodsugartype_picker_desc)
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
  SheetOptionItem(
      modifier = modifier,
      text = name,
      onClick = onClick,
      showDivider = showDivider
  )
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
