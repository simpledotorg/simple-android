package org.simple.clinic.patient.form.compose

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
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

const val PATIENT_FORM_FULL_NAME_TEST_TAG = "PATIENT_FORM_FULL_NAME"

@Composable
fun PatientFormFullNameField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    error: String?,
    requesters: PatientFormFieldRequesters,
    modifier: Modifier = Modifier,
) {
  PatientFormTextField(
      modifier = modifier.patientFormField(PatientFormField.FullName, requesters),
      value = value,
      onValueChange = onValueChange,
      label = label,
      error = error,
      testTag = PATIENT_FORM_FULL_NAME_TEST_TAG,
      keyboardOptions = KeyboardOptions(
          capitalization = KeyboardCapitalization.Words,
          keyboardType = KeyboardType.Text,
          imeAction = ImeAction.Next
      )
  )
}


@Preview
@Composable
private fun PatientFormFullNameFieldPreview() {
  SimpleTheme {
    PatientFormFullNameField(
        value = TextFieldValue("Anish Acharya"),
        onValueChange = {},
        label = stringResource(R.string.patiententry_full_name),
        error = null,
        requesters = rememberPatientFormFieldRequesters()
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun PatientFormFullNameFieldErrorPreview() {
  SimpleTheme {
    PatientFormFullNameField(
        value = TextFieldValue(""),
        onValueChange = {},
        label = stringResource(R.string.patiententry_full_name),
        error = stringResource(R.string.patiententry_error_empty_fullname),
        requesters = rememberPatientFormFieldRequesters()
    )
  }
}
