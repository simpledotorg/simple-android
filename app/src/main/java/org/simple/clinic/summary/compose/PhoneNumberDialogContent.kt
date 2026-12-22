package org.simple.clinic.summary.compose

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
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun PhoneNumberDialogContent(
    phoneNumber: TextFieldValue,
    hint: String,
    errorMessage: String?,
    onPhoneNumberChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    fieldTestTag: String = "",
    errorTestTag: String = "",
) {
  val allowedCharacters = stringResource(R.string.latin_numeric_characters)
  val isError = errorMessage != null

  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(
              start = dimensionResource(R.dimen.spacing_20),
              top = dimensionResource(R.dimen.spacing_16),
              end = dimensionResource(R.dimen.spacing_20),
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
              .heightIn(min = dimensionResource(R.dimen.text_field_min_height))
              .semantics { contentDescription = hint }
              .testTag(fieldTestTag),
          value = phoneNumber,
          onValueChange = { newValue ->
            val filteredText = newValue.text.filter { it in allowedCharacters }
            onPhoneNumberChange(
                if (filteredText == newValue.text) newValue
                else TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
            )
          },
          label = { Text(text = hint) },
          isError = isError,
          singleLine = true,
          textStyle = SimpleTheme.typography.material.body1.copy(
              lineHeight = TextUnit.Unspecified,
              platformStyle = PlatformTextStyle(includeFontPadding = true)
          ),
          colors = TextFieldDefaults.textFieldColors(
              backgroundColor = Color.Transparent,
              textColor = SimpleTheme.colors.material.onSurface,
              unfocusedLabelColor = if (isError) {
                SimpleTheme.colors.material.error
              } else {
                SimpleTheme.colors.material.onSurface.copy(ContentAlpha.medium)
              }
          ),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.None),
          trailingIcon = if (isError) {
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
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_4),
                  end = dimensionResource(R.dimen.spacing_16)
              )
              .testTag(errorTestTag),
          text = errorMessage,
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.material.error
      )
    }
  }
}

@Preview
@Composable
private fun PhoneNumberDialogContentPreview() {
  SimpleTheme {
    Surface {
      PhoneNumberDialogContent(
          phoneNumber = TextFieldValue("9876543210"),
          hint = stringResource(R.string.patientsummary_addphone_phone_hint),
          errorMessage = null,
          onPhoneNumberChange = {}
      )
    }
  }
}

@Preview
@Composable
private fun PhoneNumberDialogContentErrorPreview() {
  SimpleTheme {
    Surface {
      PhoneNumberDialogContent(
          phoneNumber = TextFieldValue(""),
          hint = stringResource(R.string.patientsummary_updatephone_phone_hint),
          errorMessage = stringResource(R.string.patientsummary_updatephone_error_phonenumber_empty),
          onPhoneNumberChange = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun PhoneNumberDialogContentLongTextPreview() {
  SimpleTheme {
    Surface {
      PhoneNumberDialogContent(
          phoneNumber = TextFieldValue("98"),
          hint = stringResource(R.string.patientsummary_addphone_phone_hint),
          errorMessage = stringResource(R.string.patientsummary_addphone_error_phonenumber_length_less, "6"),
          onPhoneNumberChange = {}
      )
    }
  }
}
