package org.simple.clinic.common.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.theme.withTextViewMetrics
import androidx.compose.runtime.getValue

object MeasurementTextFieldDefaults {
  val MinWidth: Dp
    @Composable
    get() = dimensionResource(R.dimen.measurement_field_min_width)

  val DateMinWidth: Dp
    @Composable
    get() = dimensionResource(R.dimen.measurement_field_date_min_width)

  val KeyboardOptions: KeyboardOptions = KeyboardOptions(
      keyboardType = KeyboardType.Number,
      imeAction = ImeAction.Done,
      autoCorrectEnabled = false
  )
}

@Composable
fun MeasurementTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = MeasurementTextFieldDefaults.MinWidth,
    keyboardOptions: KeyboardOptions = MeasurementTextFieldDefaults.KeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isFocused by interactionSource.collectIsFocusedAsState()
  val primaryColor = SimpleTheme.colors.material.primary

  BasicTextField(
      modifier = modifier.width(IntrinsicSize.Max),
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      textStyle = SimpleTheme.typography.material.h3.withTextViewMetrics().copy(
          color = SimpleTheme.colors.material.onSurface,
          textAlign = TextAlign.Center
      ),
      cursorBrush = SolidColor(primaryColor),
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      interactionSource = interactionSource,
      decorationBox = { innerTextField ->
        Box(
            modifier = Modifier
                .widthIn(min = minWidth)
                .focusUnderline(isFocused)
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

@Preview
@Composable
private fun MeasurementTextFieldPreview() {
  SimpleTheme {
    Surface {
      MeasurementTextField(
          value = TextFieldValue("120"),
          onValueChange = {}
      )
    }
  }
}

@Preview
@Composable
private fun MeasurementTextFieldEmptyPreview() {
  SimpleTheme {
    Surface {
      MeasurementTextField(
          value = TextFieldValue(""),
          onValueChange = {},
          minWidth = MeasurementTextFieldDefaults.DateMinWidth
      )
    }
  }
}

@Preview
@Composable
private fun MeasurementTextFieldLongTextPreview() {
  SimpleTheme {
    Surface {
      MeasurementTextField(
          value = TextFieldValue("1234567890"),
          onValueChange = {}
      )
    }
  }
}
