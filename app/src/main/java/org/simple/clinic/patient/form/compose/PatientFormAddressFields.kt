package org.simple.clinic.patient.form.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val PATIENT_FORM_ALTERNATIVE_ID_TEST_TAG = "PATIENT_FORM_ALTERNATIVE_ID"
const val PATIENT_FORM_STREET_ADDRESS_TEST_TAG = "PATIENT_FORM_STREET_ADDRESS"
const val PATIENT_FORM_ZONE_TEST_TAG = "PATIENT_FORM_ZONE"
const val PATIENT_FORM_DISTRICT_TEST_TAG = "PATIENT_FORM_DISTRICT"
const val PATIENT_FORM_STATE_TEST_TAG = "PATIENT_FORM_STATE"

@Composable
fun PatientFormAddressFields(
    textFields: PatientFormTextFields,
    errors: PatientFormFieldErrors,
    visibility: PatientFormFieldVisibility,
    labels: PatientFormFieldLabels,
    villageSuggestions: List<String>,
    requesters: PatientFormFieldRequesters,
    onAlternativeIdChange: (TextFieldValue) -> Unit,
    onStreetAddressChange: (TextFieldValue) -> Unit,
    onColonyOrVillageChange: (TextFieldValue) -> Unit,
    onZoneChange: (TextFieldValue) -> Unit,
    onDistrictChange: (TextFieldValue) -> Unit,
    onStateChange: (TextFieldValue) -> Unit,
    stateKeyboardActions: KeyboardActions = KeyboardActions.Default,
) {
  val spacing16 = dimensionResource(R.dimen.spacing_16)
  val addressKeyboardOptions = KeyboardOptions(
      capitalization = KeyboardCapitalization.Sentences,
      keyboardType = KeyboardType.Text,
      imeAction = ImeAction.Next
  )

  if (visibility.alternativeId) {
    PatientFormTextField(
        modifier = Modifier.padding(top = spacing16),
        value = textFields.alternativeId,
        onValueChange = onAlternativeIdChange,
        label = stringResource(labels.alternativeId),
        error = null,
        testTag = PATIENT_FORM_ALTERNATIVE_ID_TEST_TAG,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    )
  }

  if (visibility.streetAddress) {
    PatientFormTextField(
        modifier = Modifier.padding(top = spacing16),
        value = textFields.streetAddress,
        onValueChange = onStreetAddressChange,
        label = stringResource(labels.streetAddress),
        error = null,
        testTag = PATIENT_FORM_STREET_ADDRESS_TEST_TAG,
        keyboardOptions = addressKeyboardOptions
    )
  }

  if (visibility.colonyOrVillage) {
    ColonyOrVillageTextField(
        modifier = Modifier
            .padding(top = spacing16)
            .patientFormField(PatientFormField.ColonyOrVillage, requesters),
        value = textFields.colonyOrVillage,
        onValueChange = onColonyOrVillageChange,
        label = stringResource(labels.colonyOrVillage),
        error = errors.colonyOrVillage,
        suggestions = villageSuggestions,
        keyboardOptions = addressKeyboardOptions
    )
  }

  if (visibility.zone) {
    PatientFormTextField(
        modifier = Modifier.padding(top = spacing16),
        value = textFields.zone,
        onValueChange = onZoneChange,
        label = stringResource(labels.zone),
        error = null,
        testTag = PATIENT_FORM_ZONE_TEST_TAG,
        keyboardOptions = addressKeyboardOptions
    )
  }

  if (visibility.district || visibility.state) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = spacing16)
    ) {
      if (visibility.district) {
        PatientFormTextField(
            modifier = Modifier
                .weight(1f)
                .padding(end = dimensionResource(R.dimen.spacing_4))
                .patientFormField(PatientFormField.District, requesters),
            value = textFields.district,
            onValueChange = onDistrictChange,
            label = stringResource(labels.district),
            error = errors.district,
            testTag = PATIENT_FORM_DISTRICT_TEST_TAG,
            keyboardOptions = addressKeyboardOptions,
            showClearButton = false
        )
      }

      if (visibility.state) {
        PatientFormTextField(
            modifier = Modifier
                .weight(1f)
                .padding(start = dimensionResource(R.dimen.spacing_4))
                .patientFormField(PatientFormField.State, requesters),
            value = textFields.state,
            onValueChange = onStateChange,
            label = stringResource(labels.state),
            error = errors.state,
            testTag = PATIENT_FORM_STATE_TEST_TAG,
            keyboardOptions = addressKeyboardOptions.copy(imeAction = ImeAction.Done),
            keyboardActions = stateKeyboardActions,
            showClearButton = false
        )
      }
    }
  }
}


private val previewLabels = PatientFormFieldLabels(
    fullName = R.string.patiententry_full_name,
    phoneNumber = R.string.patiententry_phone_number,
    age = R.string.patiententry_age,
    dateOfBirth = R.string.patiententry_date_of_birth_unfocused,
    alternativeId = R.string.patiententry_bangladesh_national_id,
    streetAddress = R.string.patiententry_street_address,
    colonyOrVillage = R.string.patiententry_village_colony_ward,
    zone = R.string.patiententry_zone,
    district = R.string.patiententry_district,
    state = R.string.patiententry_state,
)

@Composable
private fun PatientFormAddressFieldsForPreview(
    textFields: PatientFormTextFields,
    errors: PatientFormFieldErrors = PatientFormFieldErrors(),
    visibility: PatientFormFieldVisibility = PatientFormFieldVisibility(),
) {
  SimpleTheme {
    Surface {
      Column {
        PatientFormAddressFields(
            textFields = textFields,
            errors = errors,
            visibility = visibility,
            labels = previewLabels,
            villageSuggestions = emptyList(),
            requesters = rememberPatientFormFieldRequesters(),
            onAlternativeIdChange = {},
            onStreetAddressChange = {},
            onColonyOrVillageChange = {},
            onZoneChange = {},
            onDistrictChange = {},
            onStateChange = {}
        )
      }
    }
  }
}

@Preview
@Composable
private fun PatientFormAddressFieldsPreview() {
  PatientFormAddressFieldsForPreview(
      textFields = PatientFormTextFields(
          streetAddress = TextFieldValue("House No. 14, Street No. 10/11"),
          colonyOrVillage = TextFieldValue("Guru Gobind Singh Nagar"),
          district = TextFieldValue("Bathinda"),
          state = TextFieldValue("Punjab")
      ),
      visibility = PatientFormFieldVisibility(zone = true)
  )
}

@Preview(locale = "bn")
@Composable
private fun PatientFormAddressFieldsErrorPreview() {
  PatientFormAddressFieldsForPreview(
      textFields = PatientFormTextFields(),
      errors = PatientFormFieldErrors(
          colonyOrVillage = stringResource(R.string.patiententry_error_empty_colony_or_village),
          district = stringResource(R.string.patiententry_error_empty_district),
          state = stringResource(R.string.patiententry_error_state_empty)
      ),
      visibility = PatientFormFieldVisibility(alternativeId = false)
  )
}
