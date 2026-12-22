package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import com.google.android.material.R as MaterialR

const val SEARCH_TEXT_FIELD_CLEAR_TEST_TAG = "SEARCH_TEXT_FIELD_CLEAR"

@Composable
fun SearchTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = SimpleTheme.typography.body0,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
  var hasFocus by remember { mutableStateOf(false) }

  BasicTextField(
      modifier = modifier.onFocusChanged { hasFocus = it.isFocused },
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      textStyle = textStyle.copy(color = SimpleTheme.colors.material.onSurface),
      cursorBrush = SolidColor(colorResource(R.color.simple_light_blue_500)),
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      decorationBox = { innerTextField ->
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(modifier = Modifier.weight(1f)) {
            if (value.text.isEmpty()) {
              Text(
                  text = hint,
                  style = textStyle,
                  color = SimpleTheme.colors.onSurface67,
                  maxLines = 1
              )
            }
            innerTextField()
          }

          if (hasFocus && value.text.isNotEmpty()) {
            IconButton(
                modifier = Modifier.testTag(SEARCH_TEXT_FIELD_CLEAR_TEST_TAG),
                onClick = { onValueChange(TextFieldValue("")) }
            ) {
              Icon(
                  imageVector = Icons.Filled.Cancel,
                  contentDescription = stringResource(MaterialR.string.clear_text_end_icon_content_description),
                  tint = SimpleTheme.colors.onSurface67
              )
            }
          }
        }
      }
  )
}

@Composable
fun SearchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = SimpleTheme.typography.body0,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
  var textFieldValueState by remember { mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length))) }
  val textFieldValue = textFieldValueState.copy(text = value)

  SideEffect {
    if (textFieldValue.selection != textFieldValueState.selection || textFieldValue.composition != textFieldValueState.composition) {
      textFieldValueState = textFieldValue
    }
  }

  SearchTextField(
      modifier = modifier,
      value = textFieldValue,
      onValueChange = { newValue ->
        textFieldValueState = newValue
        if (newValue.text != value) {
          onValueChange(newValue.text)
        }
      },
      hint = hint,
      textStyle = textStyle,
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions
  )
}

@Preview
@Composable
private fun SearchTextFieldEmptyPreview() {
  SimpleTheme {
    Surface {
      SearchTextField(
          value = TextFieldValue(""),
          onValueChange = {},
          hint = "Search by name or phone number"
      )
    }
  }
}

@Preview
@Composable
private fun SearchTextFieldWithTextPreview() {
  SimpleTheme {
    Surface {
      SearchTextField(
          value = TextFieldValue("Anish"),
          onValueChange = {},
          hint = "Search by name or phone number"
      )
    }
  }
}
