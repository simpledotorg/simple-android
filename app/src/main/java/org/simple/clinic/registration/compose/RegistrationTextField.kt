package org.simple.clinic.registration.compose

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.SimpleCard
import org.simple.clinic.common.ui.components.focusUnderline
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun RegistrationTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textAlign: TextAlign = TextAlign.Start,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    wrapContentWidth: Boolean = false,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isFocused by interactionSource.collectIsFocusedAsState()
  val primaryColor = SimpleTheme.colors.material.primary
  val textStyle = SimpleTheme.typography.material.h5.copy(
      color = SimpleTheme.colors.material.onSurface,
      textAlign = textAlign
  )
  val horizontalPadding = dimensionResource(R.dimen.spacing_12)

  val widthModifier = if (wrapContentWidth) {
    val textMeasurer = rememberTextMeasurer()
    val textWidth = with(LocalDensity.current) {
      textMeasurer.measure(text = value.text, style = textStyle, maxLines = 1).size.width.toDp()
    }
    Modifier.width(textWidth + horizontalPadding * 2 + dimensionResource(R.dimen.spacing_2))
  } else {
    Modifier
  }

  BasicTextField(
      modifier = modifier.then(widthModifier),
      value = value,
      onValueChange = onValueChange,
      enabled = enabled,
      singleLine = true,
      textStyle = textStyle,
      cursorBrush = SolidColor(primaryColor),
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      interactionSource = interactionSource,
      decorationBox = { innerTextField ->
        Box(
            modifier = Modifier
                .focusUnderline(isFocused)
                .padding(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = dimensionResource(R.dimen.spacing_16),
                    bottom = dimensionResource(R.dimen.spacing_4)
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
private fun RegistrationTextFieldPreview() {
  SimpleTheme {
    SimpleCard {
      RegistrationTextField(
          modifier = Modifier
              .fillMaxWidth()
              .padding(dimensionResource(R.dimen.spacing_24)),
          value = TextFieldValue("Anish Acharya"),
          onValueChange = {},
          textAlign = TextAlign.Center
      )
    }
  }
}
