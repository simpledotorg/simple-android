package org.simple.clinic.summary.addphone.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val ADD_PHONE_NUMBER_TEST_TAG = "ADD_PHONE_NUMBER"
const val ADD_PHONE_NUMBER_ERROR_TEST_TAG = "ADD_PHONE_NUMBER_ERROR"

@Composable
fun AddPhoneNumberDialogView(
    phoneNumber: TextFieldValue,
    errorMessage: String?,
    onPhoneNumberChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
) {
  val allowedCharacters = stringResource(R.string.latin_numeric_characters)
  val hint = stringResource(R.string.patientsummary_addphone_phone_hint)

  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(
              start = 20.dp,
              top = dimensionResource(R.dimen.spacing_16),
              end = 20.dp,
              bottom = dimensionResource(R.dimen.spacing_8)
          )
  ) {
    MaterialTheme(
        typography = MaterialTheme.typography.copy(
            subtitle1 = SimpleTheme.typography.material.body1,
            caption = SimpleTheme.typography.material.body2
        )
    ) {
      TextField(
          modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 53.dp)
              .semantics { contentDescription = hint }
              .testTag(ADD_PHONE_NUMBER_TEST_TAG),
          value = phoneNumber,
          onValueChange = { newValue ->
            val filteredText = newValue.text.filter { it in allowedCharacters }
            onPhoneNumberChange(
                if (filteredText == newValue.text) newValue
                else TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
            )
          },
          label = { Text(text = hint) },
          isError = errorMessage != null,
          singleLine = true,
          textStyle = SimpleTheme.typography.material.body1.copy(
              lineHeight = TextUnit.Unspecified,
              platformStyle = PlatformTextStyle(includeFontPadding = true)
          ),
          colors = TextFieldDefaults.textFieldColors(
              backgroundColor = Color.Transparent,
              textColor = SimpleTheme.colors.material.onSurface,
              unfocusedLabelColor = if (errorMessage != null) {
                SimpleTheme.colors.material.error
              } else {
                SimpleTheme.colors.material.onSurface.copy(ContentAlpha.medium)
              }
          ),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.None),
          trailingIcon = if (errorMessage != null) {
            {
              Icon(
                  painter = painterResource(com.google.android.material.R.drawable.mtrl_ic_error),
                  contentDescription = null
              )
            }
          } else {
            null
          }
      )
    }

    if (errorMessage != null) {
      Text(
          modifier = Modifier
              .padding(
                  start = dimensionResource(R.dimen.spacing_12),
                  top = dimensionResource(R.dimen.spacing_4),
                  end = dimensionResource(R.dimen.spacing_12)
              )
              .testTag(ADD_PHONE_NUMBER_ERROR_TEST_TAG),
          text = errorMessage,
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.material.error
      )
    }
  }
}

@Preview
@Composable
private fun AddPhoneNumberDialogViewPreview() {
  SimpleTheme {
    Surface {
      AddPhoneNumberDialogView(
          phoneNumber = TextFieldValue("9876543210"),
          errorMessage = null,
          onPhoneNumberChange = {}
      )
    }
  }
}

@Preview
@Composable
private fun AddPhoneNumberDialogViewErrorPreview() {
  SimpleTheme {
    Surface {
      AddPhoneNumberDialogView(
          phoneNumber = TextFieldValue("98"),
          errorMessage = stringResource(R.string.patientsummary_addphone_error_phonenumber_length_less, "6"),
          onPhoneNumberChange = {}
      )
    }
  }
}

@Preview
@Composable
private fun AddPhoneNumberDialogViewLongTextPreview() {
  SimpleTheme {
    Surface {
      AddPhoneNumberDialogView(
          phoneNumber = TextFieldValue("98765432109876543210"),
          errorMessage = "A really long error message to check that the text wraps when the translated text does not fit on a single line.",
          onPhoneNumberChange = {}
      )
    }
  }
}
