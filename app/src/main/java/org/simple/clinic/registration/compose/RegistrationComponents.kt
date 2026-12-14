package org.simple.clinic.registration.compose

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

private val CURSOR_WIDTH = 2.dp

@Composable
fun RegistrationCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
  Card(
      modifier = modifier,
      shape = RoundedCornerShape(2.dp),
      backgroundColor = SimpleTheme.colors.material.surface,
      elevation = 1.dp
  ) {
    Column(content = content)
  }
}

@Composable
fun RegistrationBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    tint: Color = Color.Unspecified,
) {
  IconButton(
      modifier = modifier.size(size),
      onClick = onClick
  ) {
    Icon(
        painter = painterResource(R.drawable.ic_arrow_back_24dp),
        contentDescription = null,
        tint = tint
    )
  }
}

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
  val indicatorColor = if (isFocused) primaryColor else SimpleTheme.colors.material.onSurface.copy(alpha = 0.42f)
  val indicatorWidth = if (isFocused) 2.dp else 1.dp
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
    Modifier.width(textWidth + horizontalPadding * 2 + CURSOR_WIDTH)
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
    RegistrationCard {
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
