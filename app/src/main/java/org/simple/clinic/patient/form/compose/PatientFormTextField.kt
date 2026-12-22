package org.simple.clinic.patient.form.compose

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.ErrorText
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun PatientFormTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    error: String?,
    testTag: String,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    showClearButton: Boolean = true,
    onFocusChange: (Boolean) -> Unit = {},
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isFocused by interactionSource.collectIsFocusedAsState()
  val isError = !error.isNullOrBlank()

  Column(modifier = modifier.fillMaxWidth()) {
    MaterialTheme(
        typography = MaterialTheme.typography.copy(
            subtitle1 = SimpleTheme.typography.material.body1,
            caption = SimpleTheme.typography.material.body2
        )
    ) {
      TextField(
          modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = dimensionResource(R.dimen.text_field_min_height))
              .onFocusChanged { onFocusChange(it.isFocused) }
              .testTag(testTag),
          value = value,
          onValueChange = onValueChange,
          label = { Text(text = label) },
          isError = isError,
          singleLine = true,
          textStyle = SimpleTheme.typography.material.body1.copy(
              lineHeight = TextUnit.Unspecified,
              platformStyle = PlatformTextStyle(includeFontPadding = true)
          ),
          colors = TextFieldDefaults.textFieldColors(
              backgroundColor = SimpleTheme.colors.material.surface,
              textColor = SimpleTheme.colors.material.onSurface,
              trailingIconColor = SimpleTheme.colors.onSurface67,
              errorTrailingIconColor = SimpleTheme.colors.material.error
          ),
          keyboardOptions = keyboardOptions,
          keyboardActions = keyboardActions,
          interactionSource = interactionSource,
          trailingIcon = when {
            isError -> {
              {
                Icon(
                    painter = painterResource(com.google.android.material.R.drawable.mtrl_ic_error),
                    contentDescription = null
                )
              }
            }
            showClearButton && isFocused && value.text.isNotEmpty() -> {
              {
                IconButton(onClick = { onValueChange(TextFieldValue()) }) {
                  Icon(
                      painter = painterResource(org.simple.clinic.common.R.drawable.ic_clear_circular_16dp),
                      contentDescription = stringResource(com.google.android.material.R.string.clear_text_end_icon_content_description)
                  )
                }
              }
            }
            else -> null
          }
      )
    }

    if (isError) {
      ErrorText(
          modifier = Modifier.padding(
              start = dimensionResource(R.dimen.spacing_16),
              top = dimensionResource(R.dimen.spacing_4),
              end = dimensionResource(R.dimen.spacing_16)
          ),
          text = error.orEmpty()
      )
    }
  }
}

@Preview
@Composable
private fun PatientFormTextFieldPreview() {
  SimpleTheme {
    PatientFormTextField(
        value = TextFieldValue("Anish Acharya"),
        onValueChange = {},
        label = stringResource(R.string.patientedit_full_name),
        error = null,
        testTag = "",
        keyboardOptions = KeyboardOptions.Default
    )
  }
}

@Preview
@Composable
private fun PatientFormTextFieldWithErrorPreview() {
  SimpleTheme {
    PatientFormTextField(
        value = TextFieldValue(""),
        onValueChange = {},
        label = stringResource(R.string.patientedit_full_name),
        error = stringResource(R.string.patientedit_error_empty_fullname),
        testTag = "",
        keyboardOptions = KeyboardOptions.Default
    )
  }
}
