package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun LabelledMeasurementTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
    minWidth: Dp = MeasurementTextFieldDefaults.MinWidth,
    labelTopPadding: Dp = dimensionResource(R.dimen.spacing_4),
    keyboardOptions: KeyboardOptions = MeasurementTextFieldDefaults.KeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
  Column(
      modifier = modifier,
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    MeasurementTextField(
        modifier = fieldModifier.semantics { contentDescription = label },
        value = value,
        onValueChange = { newValue -> onValueChange(digitsOnly(newValue)) },
        minWidth = minWidth,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions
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
fun DateInputRow(
    day: TextFieldValue,
    month: TextFieldValue,
    year: TextFieldValue,
    dayLabel: String,
    monthLabel: String,
    yearLabel: String,
    onDayChange: (TextFieldValue) -> Unit,
    onMonthChange: (TextFieldValue) -> Unit,
    onYearChange: (TextFieldValue) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    dayFieldModifier: Modifier = Modifier,
    monthFieldModifier: Modifier = Modifier,
    yearFieldModifier: Modifier = Modifier,
    dayAndMonthImeAction: ImeAction = ImeAction.Done,
    yearLabelTopPadding: Dp = dimensionResource(R.dimen.spacing_4),
) {
  val keyboardActions = KeyboardActions(onDone = { onDone() })
  val dayAndMonthKeyboardOptions = MeasurementTextFieldDefaults.KeyboardOptions.copy(imeAction = dayAndMonthImeAction)

  Row(modifier = modifier) {
    LabelledMeasurementTextField(
        modifier = Modifier.alignByBaseline(),
        fieldModifier = dayFieldModifier,
        value = day,
        onValueChange = onDayChange,
        label = dayLabel,
        minWidth = MeasurementTextFieldDefaults.DateMinWidth,
        keyboardOptions = dayAndMonthKeyboardOptions,
        keyboardActions = keyboardActions
    )

    MeasurementSeparator(modifier = Modifier.alignByBaseline())

    LabelledMeasurementTextField(
        modifier = Modifier.alignByBaseline(),
        fieldModifier = monthFieldModifier,
        value = month,
        onValueChange = onMonthChange,
        label = monthLabel,
        minWidth = MeasurementTextFieldDefaults.DateMinWidth,
        keyboardOptions = dayAndMonthKeyboardOptions,
        keyboardActions = keyboardActions
    )

    MeasurementSeparator(modifier = Modifier.alignByBaseline())

    LabelledMeasurementTextField(
        modifier = Modifier.alignByBaseline(),
        fieldModifier = yearFieldModifier,
        value = year,
        onValueChange = onYearChange,
        label = yearLabel,
        minWidth = MeasurementTextFieldDefaults.DateMinWidth,
        labelTopPadding = yearLabelTopPadding,
        keyboardOptions = MeasurementTextFieldDefaults.KeyboardOptions,
        keyboardActions = keyboardActions
    )
  }
}

private fun digitsOnly(value: TextFieldValue): TextFieldValue {
  val digits = value.text.filter { it in '0'..'9' }
  return if (digits == value.text) {
    value
  } else {
    TextFieldValue(text = digits, selection = TextRange(digits.length))
  }
}

@Preview
@Composable
private fun LabelledMeasurementTextFieldPreview() {
  SimpleTheme {
    Surface {
      LabelledMeasurementTextField(
          value = TextFieldValue("170"),
          onValueChange = {},
          label = "Height (cm)"
      )
    }
  }
}

@Preview
@Composable
private fun DateInputRowPreview() {
  SimpleTheme {
    Surface {
      DateInputRow(
          day = TextFieldValue("14"),
          month = TextFieldValue("12"),
          year = TextFieldValue("2026"),
          dayLabel = "Day",
          monthLabel = "Month",
          yearLabel = "Year",
          onDayChange = {},
          onMonthChange = {},
          onYearChange = {},
          onDone = {}
      )
    }
  }
}
