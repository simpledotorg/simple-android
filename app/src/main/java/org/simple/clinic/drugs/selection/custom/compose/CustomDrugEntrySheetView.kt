package org.simple.clinic.drugs.selection.custom.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.theme.SimpleRedTheme
import org.simple.clinic.common.ui.theme.SimpleTheme

const val CUSTOM_DRUG_ENTRY_PROGRESS_TEST_TAG = "CUSTOM_DRUG_ENTRY_PROGRESS"
const val CUSTOM_DRUG_ENTRY_TITLE_TEST_TAG = "CUSTOM_DRUG_ENTRY_TITLE"
const val CUSTOM_DRUG_ENTRY_REMOVE_TEST_TAG = "CUSTOM_DRUG_ENTRY_REMOVE"
const val CUSTOM_DRUG_ENTRY_DOSAGE_TEST_TAG = "CUSTOM_DRUG_ENTRY_DOSAGE"
const val CUSTOM_DRUG_ENTRY_FREQUENCY_TEST_TAG = "CUSTOM_DRUG_ENTRY_FREQUENCY"
const val CUSTOM_DRUG_ENTRY_SAVE_TEST_TAG = "CUSTOM_DRUG_ENTRY_SAVE"
const val CUSTOM_DRUG_ENTRY_SAVE_PROGRESS_TEST_TAG = "CUSTOM_DRUG_ENTRY_SAVE_PROGRESS"

@Composable
fun CustomDrugEntrySheetView(
    showProgress: Boolean,
    showCustomDrugEntryUi: Boolean,
    title: String,
    showRemoveButton: Boolean,
    dosage: TextFieldValue,
    frequencyLabel: String,
    saveButtonText: String,
    isSaveInProgress: Boolean,
    requestDosageFocus: Boolean,
    clearDosageFocus: Boolean,
    onDosageFocusRequestHandled: () -> Unit,
    onDosageFocusClearHandled: () -> Unit,
    onDosageChange: (TextFieldValue) -> Unit,
    onDosageFocusChange: (Boolean) -> Unit,
    onDosageImeDone: () -> Unit,
    onFrequencyClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onSaveClick: () -> Unit,
) {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .background(SimpleTheme.colors.material.surface)
  ) {
    if (showProgress) {
      CircularProgressIndicator(
          modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .padding(vertical = dimensionResource(R.dimen.spacing_52))
              .testTag(CUSTOM_DRUG_ENTRY_PROGRESS_TEST_TAG)
      )
    }

    if (showCustomDrugEntryUi) {
      TitleRow(
          title = title,
          showRemoveButton = showRemoveButton,
          onRemoveClick = onRemoveClick
      )

      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_24)
              )
      ) {
        DosageField(
            modifier = Modifier.weight(1f),
            dosage = dosage,
            requestFocus = requestDosageFocus,
            clearFocus = clearDosageFocus,
            onFocusRequestHandled = onDosageFocusRequestHandled,
            onFocusClearHandled = onDosageFocusClearHandled,
            onDosageChange = onDosageChange,
            onFocusChange = onDosageFocusChange,
            onImeDone = onDosageImeDone
        )

        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))

        FrequencyField(
            modifier = Modifier.weight(1f),
            frequencyLabel = frequencyLabel,
            onClick = onFrequencyClick
        )
      }

      Box(
          modifier = Modifier
              .padding(top = dimensionResource(R.dimen.spacing_24))
              .fillMaxWidth()
              .background(SimpleTheme.colors.material.primaryVariant)
              .padding(dimensionResource(R.dimen.spacing_12))
      ) {
        FilledButton(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(CUSTOM_DRUG_ENTRY_SAVE_TEST_TAG),
            onClick = {
              if (!isSaveInProgress) onSaveClick()
            }
        ) {
          if (isSaveInProgress) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.spacing_24))
                    .testTag(CUSTOM_DRUG_ENTRY_SAVE_PROGRESS_TEST_TAG),
                color = SimpleTheme.colors.material.onPrimary
            )
          } else {
            Text(text = saveButtonText.uppercase())
          }
        }
      }
    }
  }
}

@Composable
private fun TitleRow(
    title: String,
    showRemoveButton: Boolean,
    onRemoveClick: () -> Unit,
) {
  Row(
      modifier = Modifier
          .fillMaxWidth()
          .padding(
              start = dimensionResource(R.dimen.spacing_24),
              top = dimensionResource(R.dimen.spacing_24),
              end = if (showRemoveButton) dimensionResource(R.dimen.spacing_8) else dimensionResource(R.dimen.spacing_24)
          ),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
        modifier = Modifier
            .weight(1f)
            .testTag(CUSTOM_DRUG_ENTRY_TITLE_TEST_TAG),
        text = title,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )

    if (showRemoveButton) {
      SimpleRedTheme {
        TextButton(
            modifier = Modifier.testTag(CUSTOM_DRUG_ENTRY_REMOVE_TEST_TAG),
            onClick = onRemoveClick
        ) {
          Text(text = stringResource(R.string.custom_drug_entry_sheet_remove).uppercase())
        }
      }
    }
  }
}

@Composable
private fun DosageField(
    dosage: TextFieldValue,
    requestFocus: Boolean,
    clearFocus: Boolean,
    onFocusRequestHandled: () -> Unit,
    onFocusClearHandled: () -> Unit,
    onDosageChange: (TextFieldValue) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onImeDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val focusRequester = remember { FocusRequester() }
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val hint = stringResource(R.string.custom_drug_entry_sheet_dosage)

  LaunchedEffect(requestFocus) {
    if (requestFocus) {
      focusRequester.requestFocus()
      keyboardController?.show()
      onFocusRequestHandled()
    }
  }

  LaunchedEffect(clearFocus) {
    if (clearFocus) {
      focusManager.clearFocus()
      onFocusClearHandled()
    }
  }

  TextField(
      modifier = modifier
          .focusRequester(focusRequester)
          .onFocusChanged { onFocusChange(it.isFocused) }
          .semantics { contentDescription = hint }
          .testTag(CUSTOM_DRUG_ENTRY_DOSAGE_TEST_TAG),
      value = dosage,
      onValueChange = onDosageChange,
      label = { Text(text = hint, style = SimpleTheme.typography.material.body2) },
      singleLine = true,
      textStyle = SimpleTheme.typography.material.body1,
      colors = textFieldColors(),
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
      keyboardActions = KeyboardActions(onDone = { onImeDone() })
  )
}

@Composable
private fun FrequencyField(
    frequencyLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val hint = stringResource(R.string.custom_drug_entry_sheet_frequency)

  Box(modifier = modifier) {
    TextField(
        modifier = Modifier
            .fillMaxWidth()
            .focusProperties { canFocus = false }
            .semantics { contentDescription = hint },
        value = frequencyLabel,
        onValueChange = {},
        readOnly = true,
        label = { Text(text = hint, style = SimpleTheme.typography.material.body2) },
        singleLine = true,
        textStyle = SimpleTheme.typography.material.body1,
        colors = textFieldColors(),
        trailingIcon = {
          Icon(
              painter = painterResource(R.drawable.ic_keyboard_arrow_down_24px),
              contentDescription = null,
              tint = Color.Unspecified
          )
        }
    )

    Box(
        modifier = Modifier
            .matchParentSize()
            .clickable(onClick = onClick)
            .testTag(CUSTOM_DRUG_ENTRY_FREQUENCY_TEST_TAG)
    )
  }
}

@Composable
private fun textFieldColors() = TextFieldDefaults.textFieldColors(
    backgroundColor = Color.Transparent,
    textColor = SimpleTheme.colors.material.onSurface
)

@Preview
@Composable
private fun CustomDrugEntrySheetViewPreview() {
  SimpleTheme {
    Surface {
      CustomDrugEntrySheetView(
          showProgress = false,
          showCustomDrugEntryUi = true,
          title = "Amlodipine, 10 mg, OD",
          showRemoveButton = false,
          dosage = TextFieldValue("10 mg", selection = TextRange(2)),
          frequencyLabel = "OD",
          saveButtonText = stringResource(R.string.custom_drug_entry_sheet_add_button_text),
          isSaveInProgress = false,
          requestDosageFocus = false,
          clearDosageFocus = false,
          onDosageFocusRequestHandled = {},
          onDosageFocusClearHandled = {},
          onDosageChange = {},
          onDosageFocusChange = {},
          onDosageImeDone = {},
          onFrequencyClick = {},
          onRemoveClick = {},
          onSaveClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun CustomDrugEntrySheetViewUpdatingPreview() {
  SimpleTheme {
    Surface {
      CustomDrugEntrySheetView(
          showProgress = false,
          showCustomDrugEntryUi = true,
          title = "Procardia XL",
          showRemoveButton = true,
          dosage = TextFieldValue(""),
          frequencyLabel = "None",
          saveButtonText = stringResource(R.string.custom_drug_entry_sheet_save_button_text),
          isSaveInProgress = true,
          requestDosageFocus = false,
          clearDosageFocus = false,
          onDosageFocusRequestHandled = {},
          onDosageFocusClearHandled = {},
          onDosageChange = {},
          onDosageFocusChange = {},
          onDosageImeDone = {},
          onFrequencyClick = {},
          onRemoveClick = {},
          onSaveClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun CustomDrugEntrySheetViewLoadingPreview() {
  SimpleTheme {
    Surface {
      CustomDrugEntrySheetView(
          showProgress = true,
          showCustomDrugEntryUi = false,
          title = "",
          showRemoveButton = false,
          dosage = TextFieldValue(""),
          frequencyLabel = "None",
          saveButtonText = stringResource(R.string.custom_drug_entry_sheet_save_button_text),
          isSaveInProgress = false,
          requestDosageFocus = false,
          clearDosageFocus = false,
          onDosageFocusRequestHandled = {},
          onDosageFocusClearHandled = {},
          onDosageChange = {},
          onDosageFocusChange = {},
          onDosageImeDone = {},
          onFrequencyClick = {},
          onRemoveClick = {},
          onSaveClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun CustomDrugEntrySheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      CustomDrugEntrySheetView(
          showProgress = false,
          showCustomDrugEntryUi = true,
          title = "Losartan Potassium and Hydrochlorothiazide combination tablet, 50 mg / 12.5 mg, BD",
          showRemoveButton = true,
          dosage = TextFieldValue("50 mg / 12.5 mg Losartan Potassium"),
          frequencyLabel = "BD",
          saveButtonText = stringResource(R.string.custom_drug_entry_sheet_save_button_text),
          isSaveInProgress = false,
          requestDosageFocus = false,
          clearDosageFocus = false,
          onDosageFocusRequestHandled = {},
          onDosageFocusClearHandled = {},
          onDosageChange = {},
          onDosageFocusChange = {},
          onDosageImeDone = {},
          onFrequencyClick = {},
          onRemoveClick = {},
          onSaveClick = {}
      )
    }
  }
}
