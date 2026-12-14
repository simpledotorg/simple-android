package org.simple.clinic.summary.addcholesterol.compose

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onInterceptKeyBeforeSoftKeyboard
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val CHOLESTEROL_ENTRY_FIELD_TEST_TAG = "CHOLESTEROL_ENTRY_FIELD"
const val CHOLESTEROL_ENTRY_PROGRESS_TEST_TAG = "CHOLESTEROL_ENTRY_PROGRESS"
const val CHOLESTEROL_ENTRY_ERROR_TEST_TAG = "CHOLESTEROL_ENTRY_ERROR"

private val MEASUREMENT_INPUT_MIN_WIDTH = 84.dp

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CholesterolEntrySheetView(
    cholesterol: TextFieldValue,
    showProgress: Boolean,
    errorMessage: String?,
    onCholesterolChange: (TextFieldValue) -> Unit,
    onSaveClick: () -> Unit,
    onHardwareBackPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  val title = stringResource(R.string.add_cholesterol_title)

  LaunchedEffect(showProgress) {
    if (!showProgress) {
      focusRequester.requestFocus()
      keyboardController?.show()
    }
  }

  Column(
      modifier = modifier
          .fillMaxWidth()
          .onInterceptKeyBeforeSoftKeyboard { event ->
            if (event.key == Key.Back && event.type == KeyEventType.KeyUp) {
              onHardwareBackPress()
              true
            } else {
              false
            }
          },
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_24)),
        text = title,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    if (showProgress) {
      CircularProgressIndicator(
          modifier = Modifier
              .padding(vertical = dimensionResource(R.dimen.spacing_40))
              .testTag(CHOLESTEROL_ENTRY_PROGRESS_TEST_TAG)
      )
    } else {
      CholesterolTextField(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_128),
                  top = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_128),
                  bottom = if (errorMessage == null) dimensionResource(R.dimen.spacing_24) else 0.dp
              )
              .focusRequester(focusRequester)
              .semantics { contentDescription = title }
              .testTag(CHOLESTEROL_ENTRY_FIELD_TEST_TAG),
          value = cholesterol,
          onValueChange = { newValue -> onCholesterolChange(filterDigits(newValue)) },
          onImeDone = onSaveClick
      )

      if (errorMessage != null) {
        Text(
            modifier = Modifier
                .padding(
                    top = dimensionResource(R.dimen.spacing_12),
                    bottom = dimensionResource(R.dimen.spacing_24)
                )
                .testTag(CHOLESTEROL_ENTRY_ERROR_TEST_TAG),
            text = errorMessage,
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.body2,
            color = SimpleTheme.colors.material.error
        )
      }
    }
  }
}

@Composable
private fun CholesterolTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    onImeDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isFocused by interactionSource.collectIsFocusedAsState()
  val primaryColor = SimpleTheme.colors.material.primary
  val indicatorColor = if (isFocused) primaryColor else SimpleTheme.colors.material.onSurface.copy(alpha = 0.42f)
  val indicatorWidth = if (isFocused) 2.dp else 1.dp

  BasicTextField(
      modifier = modifier,
      value = value,
      onValueChange = onValueChange,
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
      keyboardActions = KeyboardActions(onDone = { onImeDone() }),
      interactionSource = interactionSource,
      decorationBox = { innerTextField ->
        Box(
            modifier = Modifier
                .widthIn(min = MEASUREMENT_INPUT_MIN_WIDTH)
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

private fun filterDigits(value: TextFieldValue): TextFieldValue {
  val filteredText = value.text.filter { it in '0'..'9' }

  return if (filteredText == value.text) {
    value
  } else {
    TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
  }
}

@Preview
@Composable
private fun CholesterolEntrySheetViewPreview() {
  SimpleTheme {
    Surface {
      CholesterolEntrySheetView(
          cholesterol = TextFieldValue("180"),
          showProgress = false,
          errorMessage = null,
          onCholesterolChange = {},
          onSaveClick = {},
          onHardwareBackPress = {}
      )
    }
  }
}

@Preview
@Composable
private fun CholesterolEntrySheetViewErrorPreview() {
  SimpleTheme {
    Surface {
      CholesterolEntrySheetView(
          cholesterol = TextFieldValue("10"),
          showProgress = false,
          errorMessage = stringResource(R.string.cholesterol_error_lower_limit),
          onCholesterolChange = {},
          onSaveClick = {},
          onHardwareBackPress = {}
      )
    }
  }
}

@Preview
@Composable
private fun CholesterolEntrySheetViewProgressPreview() {
  SimpleTheme {
    Surface {
      CholesterolEntrySheetView(
          cholesterol = TextFieldValue(""),
          showProgress = true,
          errorMessage = null,
          onCholesterolChange = {},
          onSaveClick = {},
          onHardwareBackPress = {}
      )
    }
  }
}

@Preview
@Composable
private fun CholesterolEntrySheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      CholesterolEntrySheetView(
          cholesterol = TextFieldValue("1000"),
          showProgress = false,
          errorMessage = "A really long error message to check that the text wraps when the translated text does not fit on a single line.",
          onCholesterolChange = {},
          onSaveClick = {},
          onHardwareBackPress = {}
      )
    }
  }
}
