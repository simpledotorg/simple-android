package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreInterceptKeyBeforeSoftKeyboard
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

fun Modifier.onBackKeyBeforeSoftKeyboard(onBackPress: () -> Unit): Modifier {
  return onPreInterceptKeyBeforeSoftKeyboard { event ->
    if (event.type == KeyEventType.KeyUp && event.key == Key.Back) {
      onBackPress()
      true
    } else {
      false
    }
  }
}

@Preview
@Composable
private fun OnBackKeyBeforeSoftKeyboardPreview() {
  SimpleTheme {
    Surface {
      Column(
          modifier = Modifier
              .onBackKeyBeforeSoftKeyboard(onBackPress = {})
              .padding(dimensionResource(R.dimen.spacing_16))
      ) {
        Text(text = "Back closes this sheet even while the keyboard is open")

        MeasurementTextField(
            value = TextFieldValue("120"),
            onValueChange = {}
        )
      }
    }
  }
}
