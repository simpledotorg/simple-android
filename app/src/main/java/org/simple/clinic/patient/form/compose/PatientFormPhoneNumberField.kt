package org.simple.clinic.patient.form.compose

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val PATIENT_FORM_PHONE_NUMBER_TEST_TAG = "PATIENT_FORM_PHONE_NUMBER"

@Composable
fun PatientFormPhoneNumberField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    error: String?,
    requesters: PatientFormFieldRequesters,
    modifier: Modifier = Modifier,
) {
  val allowedPhoneNumberCharacters = stringResource(R.string.latin_numeric_characters)

  PatientFormTextField(
      modifier = modifier.patientFormField(PatientFormField.PhoneNumber, requesters),
      value = value,
      onValueChange = { newValue ->
        onValueChange(newValue.keepingOnly(allowedPhoneNumberCharacters))
      },
      label = label,
      error = error,
      testTag = PATIENT_FORM_PHONE_NUMBER_TEST_TAG,
      keyboardOptions = KeyboardOptions(
          capitalization = KeyboardCapitalization.Sentences,
          keyboardType = KeyboardType.Phone,
          imeAction = ImeAction.Next
      )
  )
}


@Preview
@Composable
private fun PatientFormPhoneNumberFieldPreview() {
  SimpleTheme {
    PatientFormPhoneNumberField(
        value = TextFieldValue("9876543210"),
        onValueChange = {},
        label = stringResource(R.string.patiententry_phone_number),
        error = null,
        requesters = rememberPatientFormFieldRequesters()
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun PatientFormPhoneNumberFieldErrorPreview() {
  SimpleTheme {
    PatientFormPhoneNumberField(
        value = TextFieldValue("98"),
        onValueChange = {},
        label = stringResource(R.string.patiententry_phone_number),
        error = stringResource(R.string.patientedit_error_phonenumber_length_less, "6"),
        requesters = rememberPatientFormFieldRequesters()
    )
  }
}
