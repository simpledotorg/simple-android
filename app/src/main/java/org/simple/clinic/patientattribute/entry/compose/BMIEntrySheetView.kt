package org.simple.clinic.patientattribute.entry.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreInterceptKeyBeforeSoftKeyboard
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val BMI_ENTRY_BACK_TEST_TAG = "BMI_ENTRY_BACK"
const val BMI_ENTRY_HEIGHT_TEST_TAG = "BMI_ENTRY_HEIGHT"
const val BMI_ENTRY_WEIGHT_TEST_TAG = "BMI_ENTRY_WEIGHT"
const val BMI_ENTRY_BMI_TEST_TAG = "BMI_ENTRY_BMI"

private val MEASUREMENT_INPUT_MIN_WIDTH = 84.dp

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

  LaunchedEffect(Unit) {
    heightFocusRequester.requestFocus()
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
          .onPreInterceptKeyBeforeSoftKeyboard { event ->
            if (event.type == KeyEventType.KeyUp && event.key == Key.Back) {
              onHardwareBackPress()
              true
            } else {
              false
            }
          }
          .padding(bottom = dimensionResource(R.dimen.spacing_12))
  ) {
    IconButton(
        modifier = Modifier
            .padding(
                start = dimensionResource(R.dimen.spacing_4),
                top = 20.dp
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
      LabelledMeasurementField(
          modifier = Modifier.alignByBaseline(),
          value = height,
          onValueChange = onHeightChange,
          label = stringResource(R.string.bmi_entry_height_in_cm),
          labelTopPadding = dimensionResource(R.dimen.spacing_4),
          onDone = onSaveClick,
          focusRequester = heightFocusRequester,
          testTag = BMI_ENTRY_HEIGHT_TEST_TAG
      )

      Text(
          modifier = Modifier
              .alignByBaseline()
              .padding(horizontal = dimensionResource(R.dimen.spacing_8)),
          text = "/",
          style = SimpleTheme.typography.material.h3,
          color = SimpleTheme.colors.material.onSurface.copy(alpha = 0.34f)
      )

      LabelledMeasurementField(
          modifier = Modifier.alignByBaseline(),
          fieldModifier = Modifier.onPreviewKeyEvent { event ->
            if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace && weight.text.isEmpty()) {
              onWeightBackspace()
            }
            false
          },
          value = weight,
          onValueChange = { newValue ->
            if (newValue.text.length == weight.text.length - 1) {
              onWeightBackspace()
            }
            onWeightChange(newValue)
          },
          label = stringResource(R.string.bmi_entry_weight_in_kg),
          labelTopPadding = 0.dp,
          onDone = onSaveClick,
          focusRequester = weightFocusRequester,
          testTag = BMI_ENTRY_WEIGHT_TEST_TAG
      )
    }

    if (bmi != null) {
      Text(
          modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .background(
                  color = colorResource(R.color.simple_light_grey),
                  shape = RoundedCornerShape(24.dp)
              )
              .padding(horizontal = 72.dp, vertical = dimensionResource(R.dimen.spacing_4))
              .testTag(BMI_ENTRY_BMI_TEST_TAG),
          text = stringResource(R.string.bmi_x, bmi),
          style = SimpleTheme.typography.material.body1,
          color = SimpleTheme.colors.onSurface67
      )
    }
  }
}

@Composable
private fun LabelledMeasurementField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    labelTopPadding: Dp,
    onDone: () -> Unit,
    focusRequester: FocusRequester,
    testTag: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier,
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    MeasurementTextField(
        modifier = fieldModifier
            .focusRequester(focusRequester)
            .semantics { contentDescription = label }
            .testTag(testTag),
        value = value,
        onValueChange = onValueChange,
        onDone = onDone
    )

    Text(
        modifier = Modifier.padding(top = labelTopPadding),
        text = label,
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.onSurface67,
        textAlign = TextAlign.Center
    )
  }
}

@Composable
private fun MeasurementTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isFocused by interactionSource.collectIsFocusedAsState()
  val primaryColor = SimpleTheme.colors.material.primary
  val indicatorColor = if (isFocused) primaryColor else SimpleTheme.colors.material.onSurface.copy(alpha = 0.42f)
  val indicatorWidth = if (isFocused) 2.dp else 1.dp

  BasicTextField(
      modifier = modifier.widthIn(min = MEASUREMENT_INPUT_MIN_WIDTH),
      value = value,
      onValueChange = { newValue ->
        val digits = newValue.text.filter { it in '0'..'9' }
        if (digits == newValue.text) {
          onValueChange(newValue)
        } else {
          onValueChange(TextFieldValue(text = digits, selection = TextRange(digits.length)))
        }
      },
      singleLine = true,
      textStyle = SimpleTheme.typography.material.h3.copy(
          color = SimpleTheme.colors.material.onSurface,
          textAlign = TextAlign.Center
      ),
      cursorBrush = SolidColor(primaryColor),
      keyboardOptions = KeyboardOptions(
          keyboardType = KeyboardType.Number,
          imeAction = ImeAction.Done,
          autoCorrectEnabled = false
      ),
      keyboardActions = KeyboardActions(onDone = { onDone() }),
      interactionSource = interactionSource,
      decorationBox = { innerTextField ->
        Box(
            modifier = Modifier
                .drawBehind {
                  val strokeWidth = indicatorWidth.toPx()
                  val y = size.height - strokeWidth / 2
                  drawLine(
                      color = indicatorColor,
                      start = Offset(0f, y),
                      end = Offset(size.width, y),
                      strokeWidth = strokeWidth
                  )
                }
                .padding(
                    horizontal = dimensionResource(R.dimen.spacing_4),
                    vertical = dimensionResource(R.dimen.spacing_8)
                ),
            contentAlignment = Alignment.Center
        ) {
          innerTextField()
        }
      }
  )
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

@Preview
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
