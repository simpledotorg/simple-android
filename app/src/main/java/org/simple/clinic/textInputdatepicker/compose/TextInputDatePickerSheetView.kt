package org.simple.clinic.textInputdatepicker.compose

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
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

const val TEXT_INPUT_DATE_PICKER_CLOSE_TEST_TAG = "TEXT_INPUT_DATE_PICKER_CLOSE"
const val TEXT_INPUT_DATE_PICKER_DAY_TEST_TAG = "TEXT_INPUT_DATE_PICKER_DAY"
const val TEXT_INPUT_DATE_PICKER_MONTH_TEST_TAG = "TEXT_INPUT_DATE_PICKER_MONTH"
const val TEXT_INPUT_DATE_PICKER_YEAR_TEST_TAG = "TEXT_INPUT_DATE_PICKER_YEAR"
const val TEXT_INPUT_DATE_PICKER_ERROR_TEST_TAG = "TEXT_INPUT_DATE_PICKER_ERROR"

private val DATE_INPUT_MIN_WIDTH = 64.dp

@Composable
fun TextInputDatePickerSheetView(
    day: TextFieldValue,
    month: TextFieldValue,
    year: TextFieldValue,
    dateError: String?,
    onDayChange: (TextFieldValue) -> Unit,
    onMonthChange: (TextFieldValue) -> Unit,
    onYearChange: (TextFieldValue) -> Unit,
    onDoneClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val dayFocusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current

  LaunchedEffect(Unit) {
    dayFocusRequester.requestFocus()
    keyboardController?.show()
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_16))
    ) {
      IconButton(
          modifier = Modifier
              .align(Alignment.CenterStart)
              .padding(start = dimensionResource(R.dimen.spacing_4))
              .testTag(TEXT_INPUT_DATE_PICKER_CLOSE_TEST_TAG),
          onClick = onCloseClick
      ) {
        Icon(
            painter = painterResource(R.drawable.ic_close_24dp),
            contentDescription = null,
            tint = SimpleTheme.colors.material.primary
        )
      }

      Text(
          modifier = Modifier.align(Alignment.Center),
          text = stringResource(R.string.sheet_text_input_date_picker_enter_a_date),
          maxLines = 1,
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.material.onSurface
      )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_8),
                end = dimensionResource(R.dimen.spacing_24),
                bottom = if (dateError == null) dimensionResource(R.dimen.spacing_24) else 0.dp
            ),
        horizontalArrangement = Arrangement.Center
    ) {
      LabelledDateField(
          modifier = Modifier.alignByBaseline(),
          fieldModifier = Modifier.focusRequester(dayFocusRequester),
          value = day,
          onValueChange = onDayChange,
          label = stringResource(R.string.sheet_text_input_date_picker_day),
          labelTopPadding = dimensionResource(R.dimen.spacing_4),
          onDone = onDoneClick,
          testTag = TEXT_INPUT_DATE_PICKER_DAY_TEST_TAG
      )

      DateSeparator(modifier = Modifier.alignByBaseline())

      LabelledDateField(
          modifier = Modifier.alignByBaseline(),
          value = month,
          onValueChange = onMonthChange,
          label = stringResource(R.string.sheet_text_input_date_picker_month),
          labelTopPadding = dimensionResource(R.dimen.spacing_4),
          onDone = onDoneClick,
          testTag = TEXT_INPUT_DATE_PICKER_MONTH_TEST_TAG
      )

      DateSeparator(modifier = Modifier.alignByBaseline())

      LabelledDateField(
          modifier = Modifier.alignByBaseline(),
          value = year,
          onValueChange = onYearChange,
          label = stringResource(R.string.sheet_text_input_date_picker_year),
          labelTopPadding = 0.dp,
          onDone = onDoneClick,
          testTag = TEXT_INPUT_DATE_PICKER_YEAR_TEST_TAG
      )
    }

    if (dateError != null) {
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  top = dimensionResource(R.dimen.spacing_8),
                  bottom = dimensionResource(R.dimen.spacing_16)
              )
              .testTag(TEXT_INPUT_DATE_PICKER_ERROR_TEST_TAG),
          text = dateError,
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.material.error
      )
    }
  }
}

@Composable
private fun LabelledDateField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    labelTopPadding: Dp,
    onDone: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier,
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    DateTextField(
        modifier = fieldModifier
            .semantics { contentDescription = label }
            .testTag(testTag),
        value = value,
        onValueChange = onValueChange,
        onDone = onDone
    )

    Text(
        modifier = Modifier.padding(top = labelTopPadding),
        text = label,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.onSurface67
    )
  }
}

@Composable
private fun DateTextField(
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
      modifier = modifier.widthIn(min = DATE_INPUT_MIN_WIDTH),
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

@Composable
private fun DateSeparator(modifier: Modifier = Modifier) {
  Text(
      modifier = modifier.padding(horizontal = dimensionResource(R.dimen.spacing_8)),
      text = "/",
      style = SimpleTheme.typography.material.h3,
      color = SimpleTheme.colors.material.onSurface.copy(alpha = 0.34f)
  )
}

@Preview
@Composable
private fun TextInputDatePickerSheetViewPreview() {
  SimpleTheme {
    Surface {
      TextInputDatePickerSheetView(
          day = TextFieldValue("14"),
          month = TextFieldValue("12"),
          year = TextFieldValue("2026"),
          dateError = null,
          onDayChange = {},
          onMonthChange = {},
          onYearChange = {},
          onDoneClick = {},
          onCloseClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun TextInputDatePickerSheetViewErrorPreview() {
  SimpleTheme {
    Surface {
      TextInputDatePickerSheetView(
          day = TextFieldValue("31"),
          month = TextFieldValue("02"),
          year = TextFieldValue("2026"),
          dateError = stringResource(R.string.sheet_text_input_date_picker_enter_valid_date),
          onDayChange = {},
          onMonthChange = {},
          onYearChange = {},
          onDoneClick = {},
          onCloseClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun TextInputDatePickerSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      TextInputDatePickerSheetView(
          day = TextFieldValue("14"),
          month = TextFieldValue("12"),
          year = TextFieldValue("2026"),
          dateError = "A really long error message to check that the text wraps when the translated text does not fit on a single line.",
          onDayChange = {},
          onMonthChange = {},
          onYearChange = {},
          onDoneClick = {},
          onCloseClick = {}
      )
    }
  }
}
