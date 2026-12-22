package org.simple.clinic.summary.addphone.compose

import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.compose.PhoneNumberDialogContent

const val ADD_PHONE_NUMBER_TEST_TAG = "ADD_PHONE_NUMBER"
const val ADD_PHONE_NUMBER_ERROR_TEST_TAG = "ADD_PHONE_NUMBER_ERROR"

@Composable
fun AddPhoneNumberDialogView(
    phoneNumber: TextFieldValue,
    errorMessage: String?,
    onPhoneNumberChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
) {
  PhoneNumberDialogContent(
      modifier = modifier,
      phoneNumber = phoneNumber,
      hint = stringResource(R.string.patientsummary_addphone_phone_hint),
      errorMessage = errorMessage,
      onPhoneNumberChange = onPhoneNumberChange,
      fieldTestTag = ADD_PHONE_NUMBER_TEST_TAG,
      errorTestTag = ADD_PHONE_NUMBER_ERROR_TEST_TAG
  )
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

@Preview(locale = "bn-rBD")
@Composable
private fun AddPhoneNumberDialogViewLongTextPreview() {
  SimpleTheme {
    Surface {
      AddPhoneNumberDialogView(
          phoneNumber = TextFieldValue("98765432109876543210"),
          errorMessage = stringResource(R.string.patientsummary_addphone_error_phonenumber_length_less, "6"),
          onPhoneNumberChange = {}
      )
    }
  }
}
