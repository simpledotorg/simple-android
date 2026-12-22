package org.simple.clinic.bp.entry.compose

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.CircularProgressIndicator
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import org.simple.clinic.R
import org.simple.clinic.bp.entry.BloodPressureEntrySheet.ScreenType
import org.simple.clinic.bp.entry.BloodPressureEntrySheet.ScreenType.BP_ENTRY
import org.simple.clinic.bp.entry.BloodPressureEntrySheet.ScreenType.DATE_ENTRY
import org.simple.clinic.common.ui.components.MeasurementSeparator
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.components.onBackKeyBeforeSoftKeyboard
import org.simple.clinic.common.ui.theme.SimpleRedTheme
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.LabelledMeasurementTextField
import org.simple.clinic.common.ui.components.DateInputRow
import org.simple.clinic.common.ui.components.ErrorText

const val BP_ENTRY_SYSTOLIC_TEST_TAG = "BP_ENTRY_SYSTOLIC"
const val BP_ENTRY_DIASTOLIC_TEST_TAG = "BP_ENTRY_DIASTOLIC"
const val BP_ENTRY_DAY_TEST_TAG = "BP_ENTRY_DAY"
const val BP_ENTRY_MONTH_TEST_TAG = "BP_ENTRY_MONTH"
const val BP_ENTRY_YEAR_TEST_TAG = "BP_ENTRY_YEAR"
const val BP_ENTRY_REMOVE_TEST_TAG = "BP_ENTRY_REMOVE"
const val BP_ENTRY_CHANGE_DATE_TEST_TAG = "BP_ENTRY_CHANGE_DATE"
const val BP_ENTRY_BACK_TEST_TAG = "BP_ENTRY_BACK"
const val BP_ENTRY_PROGRESS_TEST_TAG = "BP_ENTRY_PROGRESS"
const val BP_ENTRY_BP_ERROR_TEST_TAG = "BP_ENTRY_BP_ERROR"
const val BP_ENTRY_DATE_ERROR_TEST_TAG = "BP_ENTRY_DATE_ERROR"
const val BP_ENTRY_BP_DATE_TEST_TAG = "BP_ENTRY_BP_DATE"

enum class BloodPressureEntryField {
  SYSTOLIC,
  DIASTOLIC,
  DAY,
  MONTH,
  YEAR
}

data class BloodPressureEntryFocusRequest(
    val field: BloodPressureEntryField,
    val id: Long
)

private const val SCREEN_CHANGE_ANIMATION_DURATION_MILLIS = 250

@Composable
fun BloodPressureEntrySheetView(
    screenType: ScreenType,
    systolic: TextFieldValue,
    diastolic: TextFieldValue,
    day: TextFieldValue,
    month: TextFieldValue,
    year: TextFieldValue,
    showEnterBloodPressureTitle: Boolean,
    showEditBloodPressureTitle: Boolean,
    showRemoveButton: Boolean,
    isRemoveButtonEnabled: Boolean,
    showProgress: Boolean,
    bpError: String?,
    bpDate: String,
    dateError: String?,
    focusRequest: BloodPressureEntryFocusRequest?,
    onFocusRequestHandled: () -> Unit,
    onSystolicChange: (TextFieldValue) -> Unit,
    onDiastolicChange: (TextFieldValue) -> Unit,
    onDiastolicBackspace: () -> Unit,
    onDayChange: (TextFieldValue) -> Unit,
    onMonthChange: (TextFieldValue) -> Unit,
    onYearChange: (TextFieldValue) -> Unit,
    onDoneClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onChangeDateClick: () -> Unit,
    onBackClick: () -> Unit,
    onHardwareBackPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val requesters = remember { BloodPressureEntryField.entries.associateWith { FocusRequester() } }

  Column(
      modifier = modifier
          .fillMaxWidth()
          .onBackKeyBeforeSoftKeyboard(onBackPress = onHardwareBackPress)
  ) {
    AnimatedContent(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = dimensionResource(R.dimen.spacing_12),
                bottom = dimensionResource(R.dimen.spacing_8)
            ),
        targetState = screenType,
        transitionSpec = {
          val animationSpec = tween<IntOffset>(
              durationMillis = SCREEN_CHANGE_ANIMATION_DURATION_MILLIS,
              easing = FastOutSlowInEasing
          )
          if (targetState == DATE_ENTRY) {
            slideInHorizontally(animationSpec) { it } togetherWith slideOutHorizontally(animationSpec) { -it }
          } else {
            slideInHorizontally(animationSpec) { -it } togetherWith slideOutHorizontally(animationSpec) { it }
          }
        },
        label = "BloodPressureEntryScreenType"
    ) { targetScreenType ->
      when (targetScreenType) {
        BP_ENTRY -> BloodPressureReadingEntry(
            systolic = systolic,
            diastolic = diastolic,
            showEnterBloodPressureTitle = showEnterBloodPressureTitle,
            showEditBloodPressureTitle = showEditBloodPressureTitle,
            showRemoveButton = showRemoveButton,
            isRemoveButtonEnabled = isRemoveButtonEnabled,
            showProgress = showProgress,
            bpError = bpError,
            bpDate = bpDate,
            requesters = requesters,
            onSystolicChange = onSystolicChange,
            onDiastolicChange = onDiastolicChange,
            onDiastolicBackspace = onDiastolicBackspace,
            onDoneClick = onDoneClick,
            onRemoveClick = onRemoveClick,
            onChangeDateClick = onChangeDateClick
        )

        DATE_ENTRY -> BloodPressureDateEntry(
            day = day,
            month = month,
            year = year,
            dateError = dateError,
            requesters = requesters,
            onDayChange = onDayChange,
            onMonthChange = onMonthChange,
            onYearChange = onYearChange,
            onDoneClick = onDoneClick,
            onBackClick = onBackClick
        )
      }

      LaunchedEffect(focusRequest, targetScreenType, showProgress) {
        if (focusRequest != null && focusRequest.field.isShownOn(targetScreenType, showProgress)) {
          requesters.getValue(focusRequest.field).requestFocus()
          onFocusRequestHandled()
        }
      }
    }
  }
}

private fun BloodPressureEntryField.isShownOn(screenType: ScreenType, showProgress: Boolean): Boolean {
  return when (this) {
    BloodPressureEntryField.SYSTOLIC, BloodPressureEntryField.DIASTOLIC -> screenType == BP_ENTRY && !showProgress
    BloodPressureEntryField.DAY, BloodPressureEntryField.MONTH, BloodPressureEntryField.YEAR -> screenType == DATE_ENTRY
  }
}

@Composable
private fun BloodPressureReadingEntry(
    systolic: TextFieldValue,
    diastolic: TextFieldValue,
    showEnterBloodPressureTitle: Boolean,
    showEditBloodPressureTitle: Boolean,
    showRemoveButton: Boolean,
    isRemoveButtonEnabled: Boolean,
    showProgress: Boolean,
    bpError: String?,
    bpDate: String,
    requesters: Map<BloodPressureEntryField, FocusRequester>,
    onSystolicChange: (TextFieldValue) -> Unit,
    onDiastolicChange: (TextFieldValue) -> Unit,
    onDiastolicBackspace: () -> Unit,
    onDoneClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onChangeDateClick: () -> Unit,
) {
  Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      if (showEditBloodPressureTitle || showRemoveButton) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
          Box(modifier = Modifier.weight(1f)) {
            if (showEditBloodPressureTitle) {
              Text(
                  modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_24)),
                  text = stringResource(R.string.bloodpressureentry_sheet_title_edit_blood_pressure),
                  style = SimpleTheme.typography.material.h6,
                  color = SimpleTheme.colors.material.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
              )
            }
          }

          if (showRemoveButton) {
            SimpleRedTheme {
              TextButton(
                  modifier = Modifier
                      .padding(end = dimensionResource(R.dimen.spacing_10))
                      .testTag(BP_ENTRY_REMOVE_TEST_TAG),
                  enabled = isRemoveButtonEnabled,
                  onClick = onRemoveClick
              ) {
                Text(text = stringResource(R.string.bloodpressureentry_remove).uppercase())
              }
            }
          }
        }
      }

      if (showEnterBloodPressureTitle) {
        Text(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = dimensionResource(R.dimen.spacing_20)),
            text = stringResource(R.string.bloodpressureentry_sheet_title_enter_blood_pressure),
            style = SimpleTheme.typography.material.h6,
            color = SimpleTheme.colors.material.onSurface,
            maxLines = 1
        )
      }
    }

    if (!showProgress) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = dimensionResource(R.dimen.spacing_8)),
          horizontalArrangement = Arrangement.Center
      ) {
        LabelledMeasurementTextField(
            modifier = Modifier.alignByBaseline(),
            fieldModifier = Modifier
                .focusRequester(requesters.getValue(BloodPressureEntryField.SYSTOLIC))
                .testTag(BP_ENTRY_SYSTOLIC_TEST_TAG),
            value = systolic,
            onValueChange = onSystolicChange,
            label = stringResource(R.string.bloodpressureentry_systolic),
            keyboardActions = KeyboardActions(onDone = { onDoneClick() })
        )

        MeasurementSeparator(modifier = Modifier.alignByBaseline())

        LabelledMeasurementTextField(
            modifier = Modifier.alignByBaseline(),
            fieldModifier = Modifier
                .onPreviewKeyEvent { event ->
                  if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace && diastolic.text.isEmpty()) {
                    onDiastolicBackspace()
                  }
                  false
                }
                .focusRequester(requesters.getValue(BloodPressureEntryField.DIASTOLIC))
                .testTag(BP_ENTRY_DIASTOLIC_TEST_TAG),
            value = diastolic,
            onValueChange = { newValue ->
              if (newValue.text.length == diastolic.text.length - 1) {
                onDiastolicBackspace()
              }
              onDiastolicChange(newValue)
            },
            label = stringResource(R.string.bloodpressureentry_diastolic),
            labelTopPadding = dimensionResource(R.dimen.spacing_0),
            keyboardActions = KeyboardActions(onDone = { onDoneClick() })
        )
      }
    }

    if (showProgress) {
      CircularProgressIndicator(
          modifier = Modifier
              .padding(vertical = dimensionResource(R.dimen.spacing_40))
              .testTag(BP_ENTRY_PROGRESS_TEST_TAG)
      )
    }

    if (bpError != null) {
      ErrorText(
          modifier = Modifier
              .fillMaxWidth()
              .testTag(BP_ENTRY_BP_ERROR_TEST_TAG),
          text = bpError,
          textAlign = TextAlign.Center
      )
    }

    Text(
        modifier = Modifier
            .padding(top = dimensionResource(R.dimen.spacing_24))
            .testTag(BP_ENTRY_BP_DATE_TEST_TAG),
        text = bpDate,
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.onSurface67
    )

    if (!showProgress) {
      TextButton(
          modifier = Modifier.testTag(BP_ENTRY_CHANGE_DATE_TEST_TAG),
          onClick = onChangeDateClick
      ) {
        Text(text = stringResource(R.string.bloodpressureentry_date_change).uppercase())
      }
    }
  }
}

@Composable
private fun BloodPressureDateEntry(
    day: TextFieldValue,
    month: TextFieldValue,
    year: TextFieldValue,
    dateError: String?,
    requesters: Map<BloodPressureEntryField, FocusRequester>,
    onDayChange: (TextFieldValue) -> Unit,
    onMonthChange: (TextFieldValue) -> Unit,
    onYearChange: (TextFieldValue) -> Unit,
    onDoneClick: () -> Unit,
    onBackClick: () -> Unit,
) {
  Box(modifier = Modifier.fillMaxWidth()) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = dimensionResource(R.dimen.spacing_12),
                bottom = dimensionResource(R.dimen.spacing_16)
            )
    ) {
      Text(
          modifier = Modifier.fillMaxWidth(),
          text = stringResource(R.string.bloodpressureentry_sheet_title_enter_date),
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.material.onSurface,
          textAlign = TextAlign.Center
      )

      DateInputRow(
          modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .padding(top = dimensionResource(R.dimen.spacing_16)),
          dayFieldModifier = Modifier
              .focusRequester(requesters.getValue(BloodPressureEntryField.DAY))
              .testTag(BP_ENTRY_DAY_TEST_TAG),
          monthFieldModifier = Modifier
              .focusRequester(requesters.getValue(BloodPressureEntryField.MONTH))
              .testTag(BP_ENTRY_MONTH_TEST_TAG),
          yearFieldModifier = Modifier
              .focusRequester(requesters.getValue(BloodPressureEntryField.YEAR))
              .testTag(BP_ENTRY_YEAR_TEST_TAG),
          day = day,
          month = month,
          year = year,
          dayLabel = stringResource(R.string.bloodpressureentry_day),
          monthLabel = stringResource(R.string.bloodpressureentry_month),
          yearLabel = stringResource(R.string.bloodpressureentry_year),
          onDayChange = onDayChange,
          onMonthChange = onMonthChange,
          onYearChange = onYearChange,
          onDone = onDoneClick,
          dayAndMonthImeAction = ImeAction.Next
      )

      if (dateError != null) {
        ErrorText(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.spacing_8))
                .testTag(BP_ENTRY_DATE_ERROR_TEST_TAG),
            text = dateError,
            textAlign = TextAlign.Center
        )
      }
    }

    IconButton(
        modifier = Modifier
            .padding(
                start = dimensionResource(R.dimen.spacing_4),
                top = dimensionResource(R.dimen.spacing_4)
            )
            .testTag(BP_ENTRY_BACK_TEST_TAG),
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

@Composable
private fun BloodPressureEntrySheetPreviewContent(
    screenType: ScreenType,
    showEditBloodPressureTitle: Boolean,
    bpError: String?,
    dateError: String?,
    systolic: String = "120",
    diastolic: String = "80",
    showProgress: Boolean = false,
) {
  SimpleTheme {
    Surface {
      BloodPressureEntrySheetView(
          screenType = screenType,
          systolic = TextFieldValue(systolic),
          diastolic = TextFieldValue(diastolic),
          day = TextFieldValue("14"),
          month = TextFieldValue("12"),
          year = TextFieldValue("2026"),
          showEnterBloodPressureTitle = !showEditBloodPressureTitle,
          showEditBloodPressureTitle = showEditBloodPressureTitle,
          showRemoveButton = showEditBloodPressureTitle,
          isRemoveButtonEnabled = showEditBloodPressureTitle,
          showProgress = showProgress,
          bpError = bpError,
          bpDate = "14-Dec-2026",
          dateError = dateError,
          focusRequest = null,
          onFocusRequestHandled = {},
          onSystolicChange = {},
          onDiastolicChange = {},
          onDiastolicBackspace = {},
          onDayChange = {},
          onMonthChange = {},
          onYearChange = {},
          onDoneClick = {},
          onRemoveClick = {},
          onChangeDateClick = {},
          onBackClick = {},
          onHardwareBackPress = {}
      )
    }
  }
}

@Preview
@Composable
private fun BloodPressureEntrySheetNewPreview() {
  BloodPressureEntrySheetPreviewContent(
      screenType = BP_ENTRY,
      showEditBloodPressureTitle = false,
      bpError = null,
      dateError = null
  )
}

@Preview
@Composable
private fun BloodPressureEntrySheetEditPreview() {
  BloodPressureEntrySheetPreviewContent(
      screenType = BP_ENTRY,
      showEditBloodPressureTitle = true,
      bpError = "Systolic should be more than diastolic",
      dateError = null
  )
}

@Preview
@Composable
private fun BloodPressureEntrySheetDatePreview() {
  BloodPressureEntrySheetPreviewContent(
      screenType = DATE_ENTRY,
      showEditBloodPressureTitle = false,
      bpError = null,
      dateError = "Date cannot be in the future"
  )
}

@Preview(locale = "bn-rBD")
@Composable
private fun BloodPressureEntrySheetLongTextPreview() {
  BloodPressureEntrySheetPreviewContent(
      screenType = BP_ENTRY,
      showEditBloodPressureTitle = true,
      bpError = "Enter systolic and diastolic pressures before changing the date of this blood pressure reading",
      dateError = null,
      systolic = "1200",
      diastolic = "1800"
  )
}

@Preview
@Composable
private fun BloodPressureEntrySheetProgressPreview() {
  BloodPressureEntrySheetPreviewContent(
      screenType = BP_ENTRY,
      showEditBloodPressureTitle = true,
      bpError = null,
      dateError = null,
      showProgress = true
  )
}
