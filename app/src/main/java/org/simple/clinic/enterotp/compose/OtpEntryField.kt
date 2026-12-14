package org.simple.clinic.enterotp.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

private val OTP_FIELD_MIN_WIDTH = 168.dp

@Composable
fun OtpEntryField(
    otp: TextFieldValue,
    otpLength: Int,
    requestKeyboard: Boolean,
    onKeyboardRequested: () -> Unit,
    onOtpChange: (TextFieldValue) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  var hasFocus by remember { mutableStateOf(false) }

  LaunchedEffect(requestKeyboard) {
    if (requestKeyboard) {
      focusRequester.requestFocus()
      keyboardController?.show()
      onKeyboardRequested()
    }
  }

  val characterSpacing = dimensionResource(R.dimen.spacing_8)
  val slotWidth = (OTP_FIELD_MIN_WIDTH - characterSpacing * (otpLength - 1)) / otpLength
  val lineColor = if (hasFocus) SimpleTheme.colors.material.onSurface else SimpleTheme.colors.material.primary
  val textStyle = SimpleTheme.typography.material.subtitle1.copy(
      fontSize = 18.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      color = SimpleTheme.colors.material.onSurface
  )

  BasicTextField(
      modifier = modifier
          .focusRequester(focusRequester)
          .onFocusChanged { hasFocus = it.isFocused },
      value = otp,
      onValueChange = { newValue ->
        val filteredText = newValue.text.filter(Char::isDigit).take(otpLength)
        onOtpChange(
            if (filteredText == newValue.text) newValue
            else TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
        )
      },
      singleLine = true,
      textStyle = textStyle,
      cursorBrush = SolidColor(Color.Transparent),
      keyboardOptions = KeyboardOptions(
          keyboardType = KeyboardType.Number,
          autoCorrectEnabled = false,
          imeAction = ImeAction.Done
      ),
      keyboardActions = KeyboardActions(onDone = { onDone() }),
      decorationBox = { innerTextField ->
        Box {
          Box(
              modifier = Modifier
                  .matchParentSize()
                  .alpha(0f)
          ) {
            innerTextField()
          }

          Row(horizontalArrangement = Arrangement.spacedBy(characterSpacing)) {
            repeat(otpLength) { index ->
              Column(
                  modifier = Modifier.width(slotWidth),
                  horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = dimensionResource(R.dimen.spacing_8)),
                    text = otp.text.getOrNull(index)?.toString().orEmpty(),
                    style = textStyle
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.spacing_1))
                        .background(lineColor)
                )
              }
            }
          }
        }
      }
  )
}
