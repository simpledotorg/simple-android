package org.simple.clinic.patient.form.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val PATIENT_FORM_AGE_TEST_TAG = "PATIENT_FORM_AGE"
const val PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG = "PATIENT_FORM_DATE_OF_BIRTH"
const val PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG = "PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR"

private const val DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS = 250
private const val AGE_MAX_LENGTH = 3

@Composable
fun DateOfBirthAndAgeRow(
    age: TextFieldValue,
    dateOfBirth: TextFieldValue,
    ageError: String?,
    dateOfBirthError: String?,
    ageLabel: String,
    dateOfBirthLabel: String,
    separatorText: String,
    separatorTextStyle: TextStyle,
    showAge: Boolean,
    showDateOfBirth: Boolean,
    showSeparator: Boolean,
    requesters: PatientFormFieldRequesters,
    onAgeChange: (TextFieldValue) -> Unit,
    onDateOfBirthChange: (TextFieldValue) -> Unit,
    onDateOfBirthFocusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    dateOfBirthKeyboardActions: KeyboardActions = KeyboardActions.Default,
) {
  val enterTransition = fadeIn(tween(DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing)) +
      expandHorizontally(tween(DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing))
  val exitTransition = fadeOut(tween(DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing)) +
      shrinkHorizontally(tween(DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing))

  Row(
      modifier = modifier
          .fillMaxWidth()
          .padding(top = dimensionResource(R.dimen.spacing_16)),
      verticalAlignment = Alignment.CenterVertically
  ) {
    AnimatedVisibility(
        modifier = Modifier.weight(0.6f, fill = false),
        visible = showAge,
        enter = enterTransition,
        exit = exitTransition
    ) {
      PatientFormTextField(
          modifier = Modifier.patientFormField(PatientFormField.Age, requesters),
          value = age,
          onValueChange = { newValue ->
            if (newValue.text.all(Char::isDigit)) {
              onAgeChange(limitLength(age, newValue, AGE_MAX_LENGTH))
            }
          },
          label = ageLabel,
          error = ageError,
          testTag = PATIENT_FORM_AGE_TEST_TAG,
          keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Number,
              imeAction = ImeAction.Next
          )
      )
    }

    AnimatedVisibility(
        visible = showSeparator,
        enter = enterTransition,
        exit = exitTransition
    ) {
      Text(
          modifier = Modifier
              .padding(horizontal = dimensionResource(R.dimen.spacing_16))
              .testTag(PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG),
          text = separatorText.uppercase(),
          style = separatorTextStyle,
          color = SimpleTheme.colors.onSurface67
      )
    }

    AnimatedVisibility(
        modifier = Modifier.weight(1f, fill = false),
        visible = showDateOfBirth,
        enter = enterTransition,
        exit = exitTransition
    ) {
      PatientFormTextField(
          modifier = Modifier.patientFormField(PatientFormField.DateOfBirth, requesters),
          value = dateOfBirth,
          onValueChange = { newValue -> onDateOfBirthChange(formatDateOfBirthInput(dateOfBirth, newValue)) },
          label = dateOfBirthLabel,
          error = dateOfBirthError,
          testTag = PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG,
          keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Number,
              imeAction = ImeAction.Next
          ),
          keyboardActions = dateOfBirthKeyboardActions,
          onFocusChange = onDateOfBirthFocusChange
      )
    }
  }
}


@Composable
private fun DateOfBirthAndAgeRowForPreview(
    age: String,
    dateOfBirth: String,
    ageError: String? = null,
    dateOfBirthError: String? = null,
    showAge: Boolean = true,
    showDateOfBirth: Boolean = true,
    showSeparator: Boolean = true,
) {
  SimpleTheme {
    Surface {
      DateOfBirthAndAgeRow(
          age = TextFieldValue(age),
          dateOfBirth = TextFieldValue(dateOfBirth),
          ageError = ageError,
          dateOfBirthError = dateOfBirthError,
          ageLabel = stringResource(R.string.patiententry_age),
          dateOfBirthLabel = stringResource(R.string.patiententry_date_of_birth_unfocused),
          separatorText = stringResource(R.string.patiententry_dateofbirth_and_age_separator),
          separatorTextStyle = SimpleTheme.typography.material.body1,
          showAge = showAge,
          showDateOfBirth = showDateOfBirth,
          showSeparator = showSeparator,
          requesters = rememberPatientFormFieldRequesters(),
          onAgeChange = {},
          onDateOfBirthChange = {},
          onDateOfBirthFocusChange = {}
      )
    }
  }
}

@Preview
@Composable
private fun DateOfBirthAndAgeRowBothPreview() {
  DateOfBirthAndAgeRowForPreview(age = "", dateOfBirth = "")
}

@Preview
@Composable
private fun DateOfBirthAndAgeRowAgeOnlyPreview() {
  DateOfBirthAndAgeRowForPreview(age = "45", dateOfBirth = "", showDateOfBirth = false, showSeparator = false)
}

@Preview(locale = "bn")
@Composable
private fun DateOfBirthAndAgeRowErrorPreview() {
  DateOfBirthAndAgeRowForPreview(
      age = "",
      dateOfBirth = "",
      ageError = stringResource(R.string.patiententry_error_both_dateofbirth_and_age_empty)
  )
}
