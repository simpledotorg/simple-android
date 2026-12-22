package org.simple.clinic.patientattribute.entry.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.MeasurementSeparator
import org.simple.clinic.common.ui.components.onBackKeyBeforeSoftKeyboard
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.LabelledMeasurementTextField

const val BMI_ENTRY_BACK_TEST_TAG = "BMI_ENTRY_BACK"
const val BMI_ENTRY_HEIGHT_TEST_TAG = "BMI_ENTRY_HEIGHT"
const val BMI_ENTRY_WEIGHT_TEST_TAG = "BMI_ENTRY_WEIGHT"
const val BMI_ENTRY_BMI_TEST_TAG = "BMI_ENTRY_BMI"

enum class BMIEntryField {
  HEIGHT,
  WEIGHT
}

@Composable
fun BMIEntrySheetView(
    height: TextFieldValue,
    weight: TextFieldValue,
    bmi: String?,
    focusRequest: BMIEntryField?,
    onFocusRequestHandled: () -> Unit,
    onHeightChange: (TextFieldValue) -> Unit,
    onWeightChange: (TextFieldValue) -> Unit,
    onWeightBackspace: () -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    onHardwareBackPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val heightFocusRequester = remember { FocusRequester() }
  val weightFocusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  var focusedField by rememberSaveable { mutableStateOf(BMIEntryField.HEIGHT) }

  LaunchedEffect(Unit) {
    when (focusedField) {
      BMIEntryField.HEIGHT -> heightFocusRequester.requestFocus()
      BMIEntryField.WEIGHT -> weightFocusRequester.requestFocus()
    }
    keyboardController?.show()
  }

  LaunchedEffect(focusRequest) {
    when (focusRequest) {
      BMIEntryField.HEIGHT -> heightFocusRequester.requestFocus()
      BMIEntryField.WEIGHT -> weightFocusRequester.requestFocus()
      null -> return@LaunchedEffect
    }
    onFocusRequestHandled()
  }

  Column(
      modifier = modifier
          .fillMaxWidth()
          .onBackKeyBeforeSoftKeyboard(onBackPress = onHardwareBackPress)
          .padding(bottom = dimensionResource(R.dimen.spacing_12))
  ) {
    IconButton(
        modifier = Modifier
            .padding(
                start = dimensionResource(R.dimen.spacing_4),
                top = dimensionResource(R.dimen.spacing_20)
            )
            .testTag(BMI_ENTRY_BACK_TEST_TAG),
        onClick = onBackClick
    ) {
      Icon(
          painter = painterResource(R.drawable.ic_arrow_back_24dp),
          contentDescription = null,
          tint = SimpleTheme.colors.material.primary
      )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = dimensionResource(R.dimen.spacing_12),
                bottom = dimensionResource(R.dimen.spacing_12)
            ),
        horizontalArrangement = Arrangement.Center
    ) {
      LabelledMeasurementTextField(
          modifier = Modifier.alignByBaseline(),
          fieldModifier = Modifier
              .onFocusChanged { state ->
                if (state.isFocused) focusedField = BMIEntryField.HEIGHT
              }
              .focusRequester(heightFocusRequester)
              .testTag(BMI_ENTRY_HEIGHT_TEST_TAG),
          value = height,
          onValueChange = onHeightChange,
          label = stringResource(R.string.bmi_entry_height_in_cm),
          keyboardActions = KeyboardActions(onDone = { onSaveClick() })
      )

      MeasurementSeparator(modifier = Modifier.alignByBaseline())

      LabelledMeasurementTextField(
          modifier = Modifier.alignByBaseline(),
          fieldModifier = Modifier
              .onFocusChanged { state ->
                if (state.isFocused) focusedField = BMIEntryField.WEIGHT
              }
              .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace && weight.text.isEmpty()) {
                  onWeightBackspace()
                }
                false
              }
              .focusRequester(weightFocusRequester)
              .testTag(BMI_ENTRY_WEIGHT_TEST_TAG),
          value = weight,
          onValueChange = { newValue ->
            if (newValue.text.length == weight.text.length - 1) {
              onWeightBackspace()
            }
            onWeightChange(newValue)
          },
          label = stringResource(R.string.bmi_entry_weight_in_kg),
          labelTopPadding = dimensionResource(R.dimen.spacing_0),
          keyboardActions = KeyboardActions(onDone = { onSaveClick() })
      )
    }

    if (bmi != null) {
      Text(
          modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .background(
                  color = colorResource(R.color.simple_light_grey),
                  shape = RoundedCornerShape(dimensionResource(R.dimen.spacing_24))
              )
              .padding(horizontal = dimensionResource(R.dimen.spacing_72), vertical = dimensionResource(R.dimen.spacing_4))
              .testTag(BMI_ENTRY_BMI_TEST_TAG),
          text = stringResource(R.string.bmi_x, bmi),
          style = SimpleTheme.typography.material.body1.copy(
              lineHeight = TextUnit.Unspecified,
              platformStyle = PlatformTextStyle(includeFontPadding = true)
          ),
          color = SimpleTheme.colors.onSurface67
      )
    }
  }
}

@Preview
@Composable
private fun BMIEntrySheetViewPreview() {
  SimpleTheme {
    Surface {
      BMIEntrySheetView(
          height = TextFieldValue("170"),
          weight = TextFieldValue("70"),
          bmi = "24.2",
          focusRequest = null,
          onFocusRequestHandled = {},
          onHeightChange = {},
          onWeightChange = {},
          onWeightBackspace = {},
          onSaveClick = {},
          onBackClick = {},
          onHardwareBackPress = {}
      )
    }
  }
}

@Preview
@Composable
private fun BMIEntrySheetViewEmptyPreview() {
  SimpleTheme {
    Surface {
      BMIEntrySheetView(
          height = TextFieldValue(""),
          weight = TextFieldValue(""),
          bmi = null,
          focusRequest = null,
          onFocusRequestHandled = {},
          onHeightChange = {},
          onWeightChange = {},
          onWeightBackspace = {},
          onSaveClick = {},
          onBackClick = {},
          onHardwareBackPress = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun BMIEntrySheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      BMIEntrySheetView(
          height = TextFieldValue("999"),
          weight = TextFieldValue("999"),
          bmi = "1234567.89",
          focusRequest = null,
          onFocusRequestHandled = {},
          onHeightChange = {},
          onWeightChange = {},
          onWeightBackspace = {},
          onSaveClick = {},
          onBackClick = {},
          onHardwareBackPress = {}
      )
    }
  }
}
