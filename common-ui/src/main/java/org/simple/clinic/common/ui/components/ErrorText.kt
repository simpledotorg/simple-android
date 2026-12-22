package org.simple.clinic.common.ui.components

import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun ErrorText(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
) {
  Text(
      modifier = modifier,
      text = text,
      textAlign = textAlign,
      style = SimpleTheme.typography.material.body2,
      color = SimpleTheme.colors.material.error
  )
}

@Preview
@Composable
private fun ErrorTextPreview() {
  SimpleTheme {
    Surface {
      ErrorText(text = "Phone number cannot be empty")
    }
  }
}
