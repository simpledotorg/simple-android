package org.simple.clinic.forgotpin.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

private const val PIN_LENGTH = 4
private const val PIN_MASK = "●"

@Composable
fun FacilityNameLabel(
    facilityName: String,
    modifier: Modifier = Modifier
) {
  Row(
      modifier = modifier.padding(dimensionResource(R.dimen.spacing_8)),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Image(
        painter = painterResource(R.drawable.ic_location_20dp),
        contentDescription = null
    )
    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
    Text(
        modifier = Modifier.weight(1f, fill = false),
        text = facilityName,
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.onToolbarPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun ForgotPinCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
  Box(modifier = modifier.fillMaxWidth()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(SimpleTheme.colors.toolbarPrimary)
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimensionResource(R.dimen.spacing_24)),
        shape = RoundedCornerShape(2.dp),
        elevation = 1.dp
    ) {
      content()
    }
  }
}

@Composable
fun PinTextField(
    pin: String,
    requestKeyboard: Boolean,
    onKeyboardRequested: () -> Unit,
    onPinChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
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

  BasicTextField(
      modifier = modifier
          .focusRequester(focusRequester)
          .onFocusChanged { hasFocus = it.isFocused },
      value = pin,
      onValueChange = { newValue ->
        val filteredPin = newValue.filter { it in '0'..'9' }.take(PIN_LENGTH)
        if (filteredPin != pin) {
          onPinChange(filteredPin)
        }
      },
      enabled = enabled,
      singleLine = true,
      textStyle = TextStyle(color = Color.Transparent),
      cursorBrush = SolidColor(Color.Transparent),
      visualTransformation = PasswordVisualTransformation(),
      keyboardOptions = KeyboardOptions(
          autoCorrectEnabled = false,
          keyboardType = KeyboardType.NumberPassword,
          imeAction = ImeAction.Done
      ),
      keyboardActions = KeyboardActions(onDone = { onDone() }),
      decorationBox = { innerTextField ->
        Box(contentAlignment = Alignment.Center) {
          PinSlots(pin = pin, hasFocus = hasFocus)
          Box(modifier = Modifier.matchParentSize()) {
            innerTextField()
          }
        }
      }
  )
}

@Composable
private fun PinSlots(
    pin: String,
    hasFocus: Boolean
) {
  val slotSpacing = dimensionResource(R.dimen.spacing_8)
  val textStyle = SimpleTheme.typography.material.subtitle1.copy(fontWeight = FontWeight.Bold)

  Row(horizontalArrangement = Arrangement.spacedBy(slotSpacing)) {
    repeat(PIN_LENGTH) { index ->
      val lineColor = if (hasFocus && index != pin.length) {
        SimpleTheme.colors.material.onSurface
      } else {
        SimpleTheme.colors.material.primary
      }

      Column(
          modifier = Modifier.width(36.dp),
          horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
            text = if (index < pin.length) PIN_MASK else "",
            style = textStyle,
            color = SimpleTheme.colors.material.onSurface
        )
        Spacer(modifier = Modifier.height(slotSpacing))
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

@Preview
@Composable
private fun FacilityNameLabelPreview() {
  SimpleTheme {
    Box(modifier = Modifier.background(SimpleTheme.colors.toolbarPrimary)) {
      FacilityNameLabel(facilityName = "CHC Bucho")
    }
  }
}

@Preview
@Composable
private fun FacilityNameLabelLongTextPreview() {
  SimpleTheme {
    Box(modifier = Modifier.background(SimpleTheme.colors.toolbarPrimary)) {
      FacilityNameLabel(facilityName = "Community Health Centre Bucho Kalan, a really long facility name that does not fit")
    }
  }
}

@Preview
@Composable
private fun PinTextFieldPreview() {
  SimpleTheme {
    PinTextField(
        pin = "12",
        requestKeyboard = false,
        onKeyboardRequested = {},
        onPinChange = {},
        onDone = {}
    )
  }
}
