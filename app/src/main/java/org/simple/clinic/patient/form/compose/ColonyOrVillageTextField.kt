package org.simple.clinic.patient.form.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Divider
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.PopupProperties
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val PATIENT_FORM_COLONY_OR_VILLAGE_TEST_TAG = "PATIENT_FORM_COLONY_OR_VILLAGE"
const val PATIENT_FORM_VILLAGE_SUGGESTION_TEST_TAG = "PATIENT_FORM_VILLAGE_SUGGESTION"

private const val VILLAGE_SUGGESTIONS_THRESHOLD = 2

@Composable
fun ColonyOrVillageTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    error: String?,
    suggestions: List<String>,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  var isDropdownDismissed by remember { mutableStateOf(false) }
  var fieldWidth by remember { mutableIntStateOf(0) }

  val filteredSuggestions = remember(suggestions, value.text) {
    if (value.text.length >= VILLAGE_SUGGESTIONS_THRESHOLD) {
      filterVillageSuggestions(suggestions, value.text)
    } else {
      emptyList()
    }
  }
  val showSuggestions = isFocused && !isDropdownDismissed && filteredSuggestions.isNotEmpty()

  Box(modifier = modifier.onSizeChanged { fieldWidth = it.width }) {
    PatientFormTextField(
        value = value,
        onValueChange = { newValue ->
          if (newValue.text != value.text) {
            isDropdownDismissed = false
          }
          onValueChange(newValue)
        },
        label = label,
        error = error,
        testTag = PATIENT_FORM_COLONY_OR_VILLAGE_TEST_TAG,
        keyboardOptions = keyboardOptions,
        onFocusChange = { isFocused = it }
    )

    DropdownMenu(
        modifier = Modifier
            .width(with(LocalDensity.current) { fieldWidth.toDp() })
            .background(SimpleTheme.colors.material.surface),
        expanded = showSuggestions,
        onDismissRequest = { isDropdownDismissed = true },
        properties = PopupProperties(focusable = false)
    ) {
      filteredSuggestions.forEachIndexed { index, suggestion ->
        DropdownMenuItem(
            modifier = Modifier
                .defaultMinSize(minHeight = dimensionResource(R.dimen.spacing_48))
                .testTag(PATIENT_FORM_VILLAGE_SUGGESTION_TEST_TAG),
            contentPadding = PaddingValues(dimensionResource(R.dimen.spacing_12)),
            onClick = {
              isDropdownDismissed = true
              onValueChange(TextFieldValue(text = suggestion, selection = TextRange(suggestion.length)))
            }
        ) {
          Text(
              text = suggestion,
              style = SimpleTheme.typography.material.body1,
              color = SimpleTheme.colors.material.onSurface
          )
        }

        if (index < filteredSuggestions.lastIndex) {
          Divider(
              modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_12)),
              color = SimpleTheme.colors.onSurface11
          )
        }
      }
    }
  }
}


@Preview
@Composable
private fun ColonyOrVillageTextFieldPreview() {
  SimpleTheme {
    ColonyOrVillageTextField(
        value = TextFieldValue("Guru Gobind Singh Nagar"),
        onValueChange = {},
        label = stringResource(R.string.patiententry_village_colony_ward),
        error = null,
        suggestions = listOf("Guru Gobind Singh Nagar", "Gurdaspur"),
        keyboardOptions = KeyboardOptions.Default
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun ColonyOrVillageTextFieldErrorPreview() {
  SimpleTheme {
    ColonyOrVillageTextField(
        value = TextFieldValue(""),
        onValueChange = {},
        label = stringResource(R.string.patiententry_village_colony_ward),
        error = stringResource(R.string.patiententry_error_empty_colony_or_village),
        suggestions = emptyList(),
        keyboardOptions = KeyboardOptions.Default
    )
  }
}
