package org.simple.clinic.common.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import androidx.compose.runtime.getValue

const val PIN_ENTRY_FIELD_SLOT_TEST_TAG = "PIN_ENTRY_FIELD_SLOT"
const val PIN_ENTRY_FIELD_MASK = "●"

@Composable
fun PinEntryField(
    value: String,
    onValueChange: (String) -> Unit,
    length: Int,
    modifier: Modifier = Modifier,
    masked: Boolean = true,
    enabled: Boolean = true,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
  val isFocused by interactionSource.collectIsFocusedAsState()
  val slotSpacing = dimensionResource(R.dimen.spacing_8)
  val minWidth = dimensionResource(R.dimen.pin_entry_min_width)
  val slotWidth = (minWidth - slotSpacing * (length - 1)) / length
  val textStyle = SimpleTheme.typography.body0.copy(
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      color = SimpleTheme.colors.material.onSurface
  )

  BasicTextField(
      modifier = modifier,
      value = value,
      onValueChange = { newValue ->
        val filteredValue = newValue.filter { it in '0'..'9' }.take(length)
        if (filteredValue != value) {
          onValueChange(filteredValue)
        }
      },
      enabled = enabled,
      singleLine = true,
      textStyle = textStyle,
      cursorBrush = SolidColor(Color.Transparent),
      visualTransformation = if (masked) PasswordVisualTransformation() else VisualTransformation.None,
      interactionSource = interactionSource,
      keyboardOptions = KeyboardOptions(
          keyboardType = if (masked) KeyboardType.NumberPassword else KeyboardType.Number,
          imeAction = ImeAction.Done,
          autoCorrectEnabled = false
      ),
      keyboardActions = keyboardActions,
      decorationBox = { innerTextField ->
        Box {
          Box(
              modifier = Modifier
                  .matchParentSize()
                  .alpha(0f)
          ) {
            innerTextField()
          }

          Column {
            Row(horizontalArrangement = Arrangement.spacedBy(slotSpacing)) {
              repeat(length) { index ->
                val lineColor = if (isFocused && index > value.length) {
                  SimpleTheme.colors.material.onSurface
                } else {
                  SimpleTheme.colors.material.primary
                }
                val character = value.getOrNull(index)

                Column(
                    modifier = Modifier
                        .width(slotWidth)
                        .testTag(PIN_ENTRY_FIELD_SLOT_TEST_TAG),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Text(
                      text = when {
                        character == null -> ""
                        masked -> PIN_ENTRY_FIELD_MASK
                        else -> character.toString()
                      },
                      style = textStyle
                  )
                  Spacer(modifier = Modifier.height(slotSpacing))
                  Divider(
                      color = lineColor,
                      thickness = dimensionResource(R.dimen.spacing_1)
                  )
                }
              }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.pin_entry_bottom_inset)))
          }
        }
      }
  )
}

@Preview
@Composable
private fun PinEntryFieldEmptyPreview() {
  SimpleTheme {
    Surface {
      PinEntryField(
          value = "",
          onValueChange = {},
          length = 4
      )
    }
  }
}

@Preview
@Composable
private fun PinEntryFieldPartiallyFilledPreview() {
  SimpleTheme {
    Surface {
      PinEntryField(
          value = "12",
          onValueChange = {},
          length = 4
      )
    }
  }
}

@Preview
@Composable
private fun PinEntryFieldOtpPreview() {
  SimpleTheme {
    Surface {
      PinEntryField(
          value = "1234",
          onValueChange = {},
          length = 6,
          masked = false
      )
    }
  }
}
