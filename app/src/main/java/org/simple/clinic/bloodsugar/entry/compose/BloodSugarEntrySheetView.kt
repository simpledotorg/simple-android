package org.simple.clinic.bloodsugar.entry.compose

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.ripple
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet.ScreenType
import org.simple.clinic.common.ui.components.MeasurementSeparator
import org.simple.clinic.common.ui.components.onBackKeyBeforeSoftKeyboard
import org.simple.clinic.common.ui.components.MeasurementTextField
import org.simple.clinic.common.ui.components.MeasurementTextFieldDefaults
import org.simple.clinic.common.ui.theme.SimpleRedTheme
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.TextButton
import androidx.compose.material.ButtonDefaults
import org.simple.clinic.common.ui.components.LabelledMeasurementTextField
import org.simple.clinic.common.ui.components.ErrorText

const val BLOOD_SUGAR_ENTRY_TITLE_TEST_TAG = "BLOOD_SUGAR_ENTRY_TITLE"
const val BLOOD_SUGAR_READING_TEST_TAG = "BLOOD_SUGAR_READING"
const val BLOOD_SUGAR_UNIT_BUTTON_TEST_TAG = "BLOOD_SUGAR_UNIT_BUTTON"
const val BLOOD_SUGAR_UNIT_LABEL_TEST_TAG = "BLOOD_SUGAR_UNIT_LABEL"
const val BLOOD_SUGAR_ERROR_TEST_TAG = "BLOOD_SUGAR_ERROR"
const val BLOOD_SUGAR_PROGRESS_TEST_TAG = "BLOOD_SUGAR_PROGRESS"
const val BLOOD_SUGAR_DATE_TEST_TAG = "BLOOD_SUGAR_DATE"
const val BLOOD_SUGAR_CHANGE_DATE_TEST_TAG = "BLOOD_SUGAR_CHANGE_DATE"
const val BLOOD_SUGAR_REMOVE_TEST_TAG = "BLOOD_SUGAR_REMOVE"
const val BLOOD_SUGAR_DATE_BACK_TEST_TAG = "BLOOD_SUGAR_DATE_BACK"
const val BLOOD_SUGAR_DAY_TEST_TAG = "BLOOD_SUGAR_DAY"
const val BLOOD_SUGAR_MONTH_TEST_TAG = "BLOOD_SUGAR_MONTH"
const val BLOOD_SUGAR_YEAR_TEST_TAG = "BLOOD_SUGAR_YEAR"
const val BLOOD_SUGAR_DATE_ERROR_TEST_TAG = "BLOOD_SUGAR_DATE_ERROR"

private const val SCREEN_CHANGE_ANIMATION_DURATION_MILLIS = 250
private const val DIGITS = "0123456789"
private const val DECIMAL_SEPARATOR = '.'


@Composable
fun BloodSugarEntrySheetView(
    activeScreen: ScreenType,
    title: String,
    isEditing: Boolean,
    showRemoveButton: Boolean,
    bloodSugarReading: TextFieldValue,
    isDecimalInput: Boolean,
    @StringRes unitButtonText: Int?,
    @StringRes unitLabel: Int?,
    bloodSugarError: String?,
    bloodSugarDate: String,
    showProgress: Boolean,
    day: TextFieldValue,
    month: TextFieldValue,
    year: TextFieldValue,
    dateError: String?,
    onBloodSugarReadingChange: (TextFieldValue) -> Unit,
    onDayChange: (TextFieldValue) -> Unit,
    onMonthChange: (TextFieldValue) -> Unit,
    onYearChange: (TextFieldValue) -> Unit,
    onSaveClick: () -> Unit,
    onUnitButtonClick: () -> Unit,
    onChangeDateClick: () -> Unit,
    onDateBackClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onHardwareBackPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
  AnimatedContent(
      modifier = modifier
          .fillMaxWidth()
          .onBackKeyBeforeSoftKeyboard(onBackPress = onHardwareBackPress)
          .padding(
              top = dimensionResource(R.dimen.spacing_12),
              bottom = dimensionResource(R.dimen.spacing_8)
          ),
      targetState = activeScreen,
      transitionSpec = {
        val animationSpec = tween<IntOffset>(
            durationMillis = SCREEN_CHANGE_ANIMATION_DURATION_MILLIS,
            easing = FastOutSlowInEasing
        )

        if (targetState == ScreenType.DATE_ENTRY) {
          slideInHorizontally(animationSpec) { it } togetherWith slideOutHorizontally(animationSpec) { -it }
        } else {
          slideInHorizontally(animationSpec) { -it } togetherWith slideOutHorizontally(animationSpec) { it }
        }
      },
      label = "BloodSugarEntryScreenChange"
  ) { screen ->
    when (screen) {
      ScreenType.BLOOD_SUGAR_ENTRY -> BloodSugarReadingEntry(
          title = title,
          isEditing = isEditing,
          showRemoveButton = showRemoveButton,
          bloodSugarReading = bloodSugarReading,
          isDecimalInput = isDecimalInput,
          unitButtonText = unitButtonText,
          unitLabel = unitLabel,
          bloodSugarError = bloodSugarError,
          bloodSugarDate = bloodSugarDate,
          showProgress = showProgress,
          onBloodSugarReadingChange = onBloodSugarReadingChange,
          onSaveClick = onSaveClick,
          onUnitButtonClick = onUnitButtonClick,
          onChangeDateClick = onChangeDateClick,
          onRemoveClick = onRemoveClick
      )

      ScreenType.DATE_ENTRY -> BloodSugarDateEntry(
          day = day,
          month = month,
          year = year,
          dateError = dateError,
          onDayChange = onDayChange,
          onMonthChange = onMonthChange,
          onYearChange = onYearChange,
          onSaveClick = onSaveClick,
          onBackClick = onDateBackClick
      )
    }
  }
}

@Composable
private fun BloodSugarReadingEntry(
    title: String,
    isEditing: Boolean,
    showRemoveButton: Boolean,
    bloodSugarReading: TextFieldValue,
    isDecimalInput: Boolean,
    @StringRes unitButtonText: Int?,
    @StringRes unitLabel: Int?,
    bloodSugarError: String?,
    bloodSugarDate: String,
    showProgress: Boolean,
    onBloodSugarReadingChange: (TextFieldValue) -> Unit,
    onSaveClick: () -> Unit,
    onUnitButtonClick: () -> Unit,
    onChangeDateClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current

  LaunchedEffect(showProgress) {
    if (!showProgress) {
      focusRequester.requestFocus()
      keyboardController?.show()
    }
  }

  Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    BloodSugarEntryHeader(
        title = title,
        isEditing = isEditing,
        showRemoveButton = showRemoveButton,
        onRemoveClick = onRemoveClick
    )

    if (showProgress) {
      CircularProgressIndicator(
          modifier = Modifier
              .padding(vertical = dimensionResource(R.dimen.spacing_40))
              .testTag(BLOOD_SUGAR_PROGRESS_TEST_TAG)
      )
    } else {
      Column(
          modifier = Modifier.padding(
              top = dimensionResource(R.dimen.spacing_16),
              bottom = if (unitButtonText != null) dimensionResource(R.dimen.spacing_0) else dimensionResource(R.dimen.spacing_8)
          ),
          horizontalAlignment = Alignment.CenterHorizontally
      ) {
        val readingLabel = stringResource(unitLabel ?: unitButtonText ?: R.string.bloodsugarentry_mg_dl)

        MeasurementTextField(
            modifier = Modifier
                .focusRequester(focusRequester)
                .testTag(BLOOD_SUGAR_READING_TEST_TAG)
                .semantics { contentDescription = readingLabel },
            value = bloodSugarReading,
            onValueChange = { newValue ->
              onBloodSugarReadingChange(filterReading(newValue, isDecimalInput))
            },
            minWidth = MeasurementTextFieldDefaults.MinWidth,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isDecimalInput) KeyboardType.Decimal else KeyboardType.Number,
                imeAction = ImeAction.Done,
                autoCorrectEnabled = false
            ),
            keyboardActions = KeyboardActions(onDone = { onSaveClick() })
        )

        if (unitLabel != null) {
          Text(
              modifier = Modifier
                  .padding(top = dimensionResource(R.dimen.spacing_10))
                  .testTag(BLOOD_SUGAR_UNIT_LABEL_TEST_TAG),
              text = stringResource(unitLabel),
              style = SimpleTheme.typography.material.body2,
              color = SimpleTheme.colors.onSurface67
          )
        }

        if (unitButtonText != null) {
          UnitPreferenceButton(
              modifier = Modifier
                  .padding(top = dimensionResource(R.dimen.spacing_8))
                  .testTag(BLOOD_SUGAR_UNIT_BUTTON_TEST_TAG),
              text = stringResource(unitButtonText),
              onClick = onUnitButtonClick
          )
        }
      }
    }

    if (bloodSugarError != null) {
      ErrorText(
          modifier = Modifier
              .fillMaxWidth()
              .testTag(BLOOD_SUGAR_ERROR_TEST_TAG),
          text = bloodSugarError,
          textAlign = TextAlign.Center
      )
    }

    Text(
        modifier = Modifier
            .padding(top = dimensionResource(R.dimen.spacing_24))
            .testTag(BLOOD_SUGAR_DATE_TEST_TAG),
        text = bloodSugarDate,
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.onSurface67
    )

    if (!showProgress) {
      TextButton(
          modifier = Modifier.testTag(BLOOD_SUGAR_CHANGE_DATE_TEST_TAG),
          onClick = onChangeDateClick
      ) {
        Text(text = stringResource(R.string.bloodsugarentry_date_change).uppercase())
      }
    }
  }
}

@Composable
private fun BloodSugarEntryHeader(
    title: String,
    isEditing: Boolean,
    showRemoveButton: Boolean,
    onRemoveClick: () -> Unit,
) {
  Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
  ) {
    if (isEditing) {
      Text(
          modifier = Modifier
              .weight(1f)
              .padding(start = dimensionResource(R.dimen.spacing_24))
              .testTag(BLOOD_SUGAR_ENTRY_TITLE_TEST_TAG),
          text = title,
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.material.onSurface
      )
    } else {
      Text(
          modifier = Modifier
              .weight(1f)
              .padding(
                  top = dimensionResource(R.dimen.spacing_12),
                  bottom = dimensionResource(R.dimen.spacing_4)
              )
              .testTag(BLOOD_SUGAR_ENTRY_TITLE_TEST_TAG),
          text = title,
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.material.onSurface
      )
    }

    if (showRemoveButton) {
      SimpleRedTheme {
        TextButton(
            modifier = Modifier
                .defaultMinSize(minHeight = ButtonDefaults.MinHeight)
                .padding(end = dimensionResource(R.dimen.spacing_10))
                .testTag(BLOOD_SUGAR_REMOVE_TEST_TAG),
            contentPadding = PaddingValues(
                start = dimensionResource(R.dimen.spacing_8),
                top = dimensionResource(R.dimen.spacing_14),
                end = dimensionResource(R.dimen.spacing_8),
                bottom = dimensionResource(R.dimen.spacing_4)
            ),
            onClick = onRemoveClick
        ) {
          Text(text = stringResource(R.string.bloodsugarentry_remove).uppercase())
        }
      }
    }
  }
}

@Composable
private fun UnitPreferenceButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }

  Box(
      modifier = modifier
          .heightIn(min = dimensionResource(R.dimen.spacing_48))
          .clickable(
              interactionSource = interactionSource,
              indication = null,
              role = Role.Button,
              onClick = onClick
          ),
      contentAlignment = Alignment.Center
  ) {
    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = SimpleTheme.colors.material.primary,
        contentColor = SimpleTheme.colors.material.onPrimary,
        elevation = dimensionResource(R.dimen.spacing_2)
    ) {
      Row(
          modifier = Modifier
              .indication(interactionSource, ripple())
              .defaultMinSize(minWidth = dimensionResource(R.dimen.spacing_64), minHeight = dimensionResource(R.dimen.spacing_32))
              .padding(
                  horizontal = dimensionResource(R.dimen.spacing_16),
                  vertical = dimensionResource(R.dimen.spacing_4)
              ),
          verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
            text = text,
            style = SimpleTheme.typography.material.body2
        )

        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_4)))

        Icon(
            modifier = Modifier.size(dimensionResource(R.dimen.spacing_16)),
            painter = painterResource(R.drawable.ic_keyboard_arrow_down_24dp),
            contentDescription = null
        )
      }
    }
  }
}

@Composable
private fun BloodSugarDateEntry(
    day: TextFieldValue,
    month: TextFieldValue,
    year: TextFieldValue,
    dateError: String?,
    onDayChange: (TextFieldValue) -> Unit,
    onMonthChange: (TextFieldValue) -> Unit,
    onYearChange: (TextFieldValue) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
) {
  val yearFocusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    yearFocusRequester.requestFocus()
  }

  Box(modifier = Modifier.fillMaxWidth()) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = dimensionResource(R.dimen.spacing_12),
                bottom = dimensionResource(R.dimen.spacing_16)
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
          modifier = Modifier.fillMaxWidth(),
          text = stringResource(R.string.bloodsugarentry_sheet_title_enter_date),
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.material.onSurface
      )

      Row(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_16))) {
        LabelledMeasurementTextField(
            fieldModifier = Modifier.testTag(BLOOD_SUGAR_DAY_TEST_TAG),
            value = day,
            onValueChange = onDayChange,
            label = stringResource(R.string.bloodsugarentry_day),
            minWidth = MeasurementTextFieldDefaults.DateMinWidth,
            keyboardOptions = MeasurementTextFieldDefaults.KeyboardOptions.copy(imeAction = ImeAction.Next)
        )

        MeasurementSeparator(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)))

        LabelledMeasurementTextField(
            fieldModifier = Modifier.testTag(BLOOD_SUGAR_MONTH_TEST_TAG),
            value = month,
            onValueChange = onMonthChange,
            label = stringResource(R.string.bloodsugarentry_month),
            minWidth = MeasurementTextFieldDefaults.DateMinWidth,
            keyboardOptions = MeasurementTextFieldDefaults.KeyboardOptions.copy(imeAction = ImeAction.Next)
        )

        MeasurementSeparator(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)))

        LabelledMeasurementTextField(
            fieldModifier = Modifier
                .focusRequester(yearFocusRequester)
                .testTag(BLOOD_SUGAR_YEAR_TEST_TAG),
            value = year,
            onValueChange = onYearChange,
            label = stringResource(R.string.bloodsugarentry_year),
            minWidth = MeasurementTextFieldDefaults.DateMinWidth,
            keyboardActions = KeyboardActions(onDone = { onSaveClick() })
        )
      }

      if (dateError != null) {
        ErrorText(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.spacing_8))
                .testTag(BLOOD_SUGAR_DATE_ERROR_TEST_TAG),
            text = dateError,
            textAlign = TextAlign.Center
        )
      }
    }

    IconButton(
        modifier = Modifier
            .padding(
                start = dimensionResource(R.dimen.spacing_8),
                top = dimensionResource(R.dimen.spacing_4)
            )
            .size(dimensionResource(R.dimen.spacing_40))
            .testTag(BLOOD_SUGAR_DATE_BACK_TEST_TAG),
        onClick = onBackClick
    ) {
      Icon(
          painter = painterResource(R.drawable.ic_arrow_back_24dp),
          contentDescription = null,
          tint = SimpleTheme.colors.material.primary
      )
    }
  }
}

private fun filterReading(value: TextFieldValue, isDecimalInput: Boolean): TextFieldValue {
  var hasDecimalSeparator = false
  val filteredText = value.text.filter { char ->
    when {
      char in DIGITS -> true
      isDecimalInput && char == DECIMAL_SEPARATOR && !hasDecimalSeparator -> {
        hasDecimalSeparator = true
        true
      }

      else -> false
    }
  }

  return if (filteredText == value.text) {
    value
  } else {
    TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
  }
}

@Preview
@Composable
private fun BloodSugarEntrySheetViewPreview() {
  SimpleTheme {
    Surface {
      BloodSugarEntrySheetViewForPreview(
          activeScreen = ScreenType.BLOOD_SUGAR_ENTRY,
          title = stringResource(R.string.bloodsugarentry_random_title),
          isEditing = false,
          bloodSugarError = null
      )
    }
  }
}

@Preview
@Composable
private fun BloodSugarEntrySheetViewEditPreview() {
  SimpleTheme {
    Surface {
      BloodSugarEntrySheetViewForPreview(
          activeScreen = ScreenType.BLOOD_SUGAR_ENTRY,
          title = stringResource(R.string.bloodsugarentry_edit_random_title),
          isEditing = true,
          bloodSugarError = null
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun BloodSugarEntrySheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      BloodSugarEntrySheetViewForPreview(
          activeScreen = ScreenType.BLOOD_SUGAR_ENTRY,
          title = stringResource(R.string.bloodsugarentry_edit_post_prandial_title),
          isEditing = true,
          bloodSugarError = stringResource(R.string.bloodsugarentry_error_higher_limit)
      )
    }
  }
}

@Preview
@Composable
private fun BloodSugarEntrySheetViewHbA1cPreview() {
  SimpleTheme {
    Surface {
      BloodSugarEntrySheetViewForPreview(
          activeScreen = ScreenType.BLOOD_SUGAR_ENTRY,
          title = stringResource(R.string.bloodsugarentry_hba1c_title),
          isEditing = false,
          bloodSugarError = null,
          bloodSugarReading = "6.5",
          isDecimalInput = true,
          unitButtonText = null,
          unitLabel = R.string.bloodsugarentry_percentage
      )
    }
  }
}

@Preview
@Composable
private fun BloodSugarEntrySheetViewProgressPreview() {
  SimpleTheme {
    Surface {
      BloodSugarEntrySheetViewForPreview(
          activeScreen = ScreenType.BLOOD_SUGAR_ENTRY,
          title = stringResource(R.string.bloodsugarentry_edit_random_title),
          isEditing = true,
          bloodSugarError = null,
          showProgress = true
      )
    }
  }
}

@Preview
@Composable
private fun BloodSugarEntrySheetViewDatePreview() {
  SimpleTheme {
    Surface {
      BloodSugarEntrySheetViewForPreview(
          activeScreen = ScreenType.DATE_ENTRY,
          title = stringResource(R.string.bloodsugarentry_random_title),
          isEditing = false,
          bloodSugarError = null
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun BloodSugarEntrySheetViewDateErrorPreview() {
  SimpleTheme {
    Surface {
      BloodSugarEntrySheetViewForPreview(
          activeScreen = ScreenType.DATE_ENTRY,
          title = stringResource(R.string.bloodsugarentry_random_title),
          isEditing = false,
          bloodSugarError = null,
          dateError = stringResource(R.string.bloodsugarentry_error_date_invalid_pattern)
      )
    }
  }
}

@Composable
private fun BloodSugarEntrySheetViewForPreview(
    activeScreen: ScreenType,
    title: String,
    isEditing: Boolean,
    bloodSugarError: String?,
    bloodSugarReading: String = "120",
    isDecimalInput: Boolean = false,
    @StringRes unitButtonText: Int? = R.string.bloodsugarentry_mg_dl,
    @StringRes unitLabel: Int? = null,
    showProgress: Boolean = false,
    dateError: String? = null,
) {
  BloodSugarEntrySheetView(
      activeScreen = activeScreen,
      title = title,
      isEditing = isEditing,
      showRemoveButton = isEditing,
      bloodSugarReading = TextFieldValue(bloodSugarReading),
      isDecimalInput = isDecimalInput,
      unitButtonText = unitButtonText,
      unitLabel = unitLabel,
      bloodSugarError = bloodSugarError,
      bloodSugarDate = "13-Jul-2021",
      showProgress = showProgress,
      day = TextFieldValue("13"),
      month = TextFieldValue("07"),
      year = TextFieldValue("2021"),
      dateError = dateError,
      onBloodSugarReadingChange = {},
      onDayChange = {},
      onMonthChange = {},
      onYearChange = {},
      onSaveClick = {},
      onUnitButtonClick = {},
      onChangeDateClick = {},
      onDateBackClick = {},
      onRemoveClick = {},
      onHardwareBackPress = {}
  )
}
