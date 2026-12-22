package org.simple.clinic.registration.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import org.simple.clinic.common.ui.components.PinEntryField
import org.simple.clinic.common.ui.components.focusUnderline
import androidx.compose.runtime.getValue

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

@Composable
fun RegistrationPinLayout(
    onBackClick: () -> Unit,
    backButtonSize: Dp,
    logoTopPadding: Dp,
    logoBottomPadding: Dp,
    modifier: Modifier = Modifier,
    backButtonModifier: Modifier = Modifier,
    cardContent: @Composable ColumnScope.() -> Unit,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(SimpleTheme.colors.toolbarPrimary)
            .statusBarsPadding()
    ) {
      Image(
          modifier = Modifier
              .align(Alignment.TopCenter)
              .padding(top = logoTopPadding, bottom = logoBottomPadding),
          painter = painterResource(R.drawable.logo_large),
          contentDescription = null
      )

      RegistrationBackButton(
          modifier = backButtonModifier.align(Alignment.TopStart),
          size = backButtonSize,
          onClick = onBackClick
      )
    }

    Box {
      Box(
          modifier = Modifier
              .fillMaxWidth()
              .height(dimensionResource(R.dimen.spacing_48))
              .background(SimpleTheme.colors.toolbarPrimary)
      )

      RegistrationCard(
          modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = dimensionResource(R.dimen.spacing_24)),
          content = cardContent
      )
    }
  }
}

@Preview
@Composable
private fun RegistrationPinLayoutPreview() {
  SimpleTheme {
    RegistrationPinLayout(
        onBackClick = {},
        backButtonSize = 56.dp,
        logoTopPadding = dimensionResource(R.dimen.spacing_44),
        logoBottomPadding = dimensionResource(R.dimen.spacing_40)
    ) {
      PinEntryField(
          modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .padding(dimensionResource(R.dimen.spacing_24)),
          value = "12",
          onValueChange = {},
          length = 4
      )
    }
  }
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
