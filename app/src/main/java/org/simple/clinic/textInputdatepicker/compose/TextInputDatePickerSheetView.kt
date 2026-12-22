package org.simple.clinic.textInputdatepicker.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.DateInputRow
import org.simple.clinic.common.ui.components.ErrorText

const val TEXT_INPUT_DATE_PICKER_CLOSE_TEST_TAG = "TEXT_INPUT_DATE_PICKER_CLOSE"
const val TEXT_INPUT_DATE_PICKER_DAY_TEST_TAG = "TEXT_INPUT_DATE_PICKER_DAY"
const val TEXT_INPUT_DATE_PICKER_MONTH_TEST_TAG = "TEXT_INPUT_DATE_PICKER_MONTH"
const val TEXT_INPUT_DATE_PICKER_YEAR_TEST_TAG = "TEXT_INPUT_DATE_PICKER_YEAR"
const val TEXT_INPUT_DATE_PICKER_ERROR_TEST_TAG = "TEXT_INPUT_DATE_PICKER_ERROR"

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

    DateInputRow(
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_8),
                end = dimensionResource(R.dimen.spacing_24),
                bottom = if (dateError == null) dimensionResource(R.dimen.spacing_24) else dimensionResource(R.dimen.spacing_0)
            ),
        dayFieldModifier = Modifier
            .focusRequester(dayFocusRequester)
            .testTag(TEXT_INPUT_DATE_PICKER_DAY_TEST_TAG),
        monthFieldModifier = Modifier.testTag(TEXT_INPUT_DATE_PICKER_MONTH_TEST_TAG),
        yearFieldModifier = Modifier.testTag(TEXT_INPUT_DATE_PICKER_YEAR_TEST_TAG),
        day = day,
        month = month,
        year = year,
        dayLabel = stringResource(R.string.sheet_text_input_date_picker_day),
        monthLabel = stringResource(R.string.sheet_text_input_date_picker_month),
        yearLabel = stringResource(R.string.sheet_text_input_date_picker_year),
        onDayChange = onDayChange,
        onMonthChange = onMonthChange,
        onYearChange = onYearChange,
        onDone = onDoneClick,
        yearLabelTopPadding = dimensionResource(R.dimen.spacing_0)
    )

    if (dateError != null) {
      ErrorText(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  top = dimensionResource(R.dimen.spacing_8),
                  bottom = dimensionResource(R.dimen.spacing_16)
              )
              .testTag(TEXT_INPUT_DATE_PICKER_ERROR_TEST_TAG),
          text = dateError,
          textAlign = TextAlign.Center
      )
    }
  }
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

@Preview(locale = "bn")
@Composable
private fun TextInputDatePickerSheetViewBanglaPreview() {
  SimpleTheme {
    Surface {
      TextInputDatePickerSheetView(
          day = TextFieldValue("14"),
          month = TextFieldValue("12"),
          year = TextFieldValue("2026"),
          dateError = stringResource(R.string.sheet_text_input_date_picker_date_cannot_be_after_one_year),
          onDayChange = {},
          onMonthChange = {},
          onYearChange = {},
          onDoneClick = {},
          onCloseClick = {}
      )
    }
  }
}
