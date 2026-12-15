package org.simple.clinic.newentry.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.form.compose.DateOfBirthAndAgeRow
import org.simple.clinic.patient.form.compose.GenderOption
import org.simple.clinic.patient.form.compose.GenderRadioGroup
import org.simple.clinic.patient.form.compose.PatientFormAddressFields
import org.simple.clinic.patient.form.compose.PatientFormField
import org.simple.clinic.patient.form.compose.PatientFormFieldErrors
import org.simple.clinic.patient.form.compose.PatientFormFieldLabels
import org.simple.clinic.patient.form.compose.PatientFormFieldRequesters
import org.simple.clinic.patient.form.compose.PatientFormFieldVisibility
import org.simple.clinic.patient.form.compose.PatientFormFullNameField
import org.simple.clinic.patient.form.compose.PatientFormIdentifierButton
import org.simple.clinic.patient.form.compose.PatientFormPhoneNumberField
import org.simple.clinic.patient.form.compose.PatientFormSaveButtonFrame
import org.simple.clinic.patient.form.compose.PatientFormTextFields
import org.simple.clinic.patient.form.compose.patientFormScrollContent
import org.simple.clinic.patient.form.compose.rememberPatientFormFieldRequesters

const val PATIENT_ENTRY_BACK_TEST_TAG = "PATIENT_ENTRY_BACK"
const val PATIENT_ENTRY_SAVE_TEST_TAG = "PATIENT_ENTRY_SAVE"
const val PATIENT_ENTRY_SAVE_PROGRESS_TEST_TAG = "PATIENT_ENTRY_SAVE_PROGRESS"
const val PATIENT_ENTRY_IDENTIFIER_TEST_TAG = "PATIENT_ENTRY_IDENTIFIER"
const val PATIENT_ENTRY_SHR_ID_TEST_TAG = "PATIENT_ENTRY_SHR_ID"
const val PATIENT_ENTRY_ADD_SHR_ID_TEST_TAG = "PATIENT_ENTRY_ADD_SHR_ID"
const val PATIENT_ENTRY_REMOVE_SHR_ID_TEST_TAG = "PATIENT_ENTRY_REMOVE_SHR_ID"
const val PATIENT_ENTRY_GENDER_ERROR_TEST_TAG = "PATIENT_ENTRY_GENDER_ERROR"
const val PATIENT_ENTRY_CONSENT_SWITCH_TEST_TAG = "PATIENT_ENTRY_CONSENT_SWITCH"

private const val SHOW_KEYBOARD_DELAY_MILLIS = 100L

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatientEntryScreenView(
    textFields: PatientFormTextFields,
    errors: PatientFormFieldErrors,
    visibility: PatientFormFieldVisibility,
    labels: PatientFormFieldLabels,
    gender: Gender?,
    showGenderError: Boolean,
    identifier: String?,
    shrId: PatientEntryShrId,
    villageSuggestions: List<String>,
    isConsentGranted: Boolean,
    @StringRes consentLabel: Int,
    isSaving: Boolean,
    scrollToFirstError: Boolean,
    onScrollToFirstErrorHandled: () -> Unit,
    scrollToDateOfBirthAndAge: Boolean,
    onScrollToDateOfBirthAndAgeHandled: () -> Unit,
    fieldToShowKeyboardFor: PatientFormField?,
    onKeyboardShownForField: () -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    onFullNameChange: (TextFieldValue) -> Unit,
    onPhoneNumberChange: (TextFieldValue) -> Unit,
    onAgeChange: (TextFieldValue) -> Unit,
    onDateOfBirthChange: (TextFieldValue) -> Unit,
    onDateOfBirthFocusChange: (Boolean) -> Unit,
    onAlternativeIdChange: (TextFieldValue) -> Unit,
    onStreetAddressChange: (TextFieldValue) -> Unit,
    onColonyOrVillageChange: (TextFieldValue) -> Unit,
    onZoneChange: (TextFieldValue) -> Unit,
    onDistrictChange: (TextFieldValue) -> Unit,
    onStateChange: (TextFieldValue) -> Unit,
    onStateImeDone: () -> Unit,
    onGenderChange: (Gender) -> Unit,
    onConsentChange: (Boolean) -> Unit,
    onAddShrIdClick: () -> Unit,
    onRemoveShrIdClick: () -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
  val requesters = rememberPatientFormFieldRequesters()
  val keyboardController = LocalSoftwareKeyboardController.current
  val focusManager = LocalFocusManager.current
  val isKeyboardVisible by rememberUpdatedState(WindowInsets.isImeVisible)
  val currentOnScrollToFirstErrorHandled by rememberUpdatedState(onScrollToFirstErrorHandled)
  val currentOnScrollToDateOfBirthAndAgeHandled by rememberUpdatedState(onScrollToDateOfBirthAndAgeHandled)
  val currentOnKeyboardShownForField by rememberUpdatedState(onKeyboardShownForField)
  val currentVisibility by rememberUpdatedState(visibility)
  var genderCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
  var dateOfBirthAndAgeCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

  LaunchedEffect(scrollToFirstError) {
    if (!scrollToFirstError) return@LaunchedEffect

    try {
      val fieldsWithErrors = listOf(
          PatientFormField.FullName to (visibility.fullName && !errors.fullName.isNullOrBlank()),
          PatientFormField.Age to (visibility.age && !errors.age.isNullOrBlank()),
          PatientFormField.DateOfBirth to (visibility.dateOfBirth && !errors.dateOfBirth.isNullOrBlank()),
          null to (visibility.gender && showGenderError),
          PatientFormField.PhoneNumber to (visibility.phoneNumber && !errors.phoneNumber.isNullOrBlank()),
          PatientFormField.ColonyOrVillage to (visibility.colonyOrVillage && !errors.colonyOrVillage.isNullOrBlank()),
          PatientFormField.District to (visibility.district && !errors.district.isNullOrBlank()),
          PatientFormField.State to (visibility.state && !errors.state.isNullOrBlank())
      )

      val firstFieldWithError = fieldsWithErrors.firstOrNull { (_, hasError) -> hasError }

      if (firstFieldWithError != null) {
        val field = firstFieldWithError.first

        if (field == null) {
          requesters.scrollToTop(genderCoordinates, scrollState)
        } else {
          requesters.scrollToTopAndFocus(
              field = field,
              scrollState = scrollState,
              wasKeyboardVisible = isKeyboardVisible,
              keyboardController = keyboardController
          )
        }
      }
    } finally {
      currentOnScrollToFirstErrorHandled()
    }
  }

  LaunchedEffect(scrollToDateOfBirthAndAge) {
    if (!scrollToDateOfBirthAndAge) return@LaunchedEffect

    try {
      requesters.scrollToTop(dateOfBirthAndAgeCoordinates, scrollState)
    } finally {
      currentOnScrollToDateOfBirthAndAgeHandled()
    }
  }

  LaunchedEffect(fieldToShowKeyboardFor) {
    val field = fieldToShowKeyboardFor ?: return@LaunchedEffect

    try {
      delay(SHOW_KEYBOARD_DELAY_MILLIS)

      if (currentVisibility.isVisible(field)) {
        requesters.focusRequester(field).requestFocus()
        keyboardController?.show()
      }
    } finally {
      currentOnKeyboardShownForField()
    }
  }

  Surface(
      modifier = modifier.fillMaxSize(),
      color = SimpleTheme.colors.material.background
  ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
      Row(
          modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
      ) {
        IconButton(
            modifier = Modifier
                .size(48.dp)
                .testTag(PATIENT_ENTRY_BACK_TEST_TAG),
            onClick = onBackClick
        ) {
          Icon(
              painter = painterResource(R.drawable.ic_arrow_back_24dp),
              contentDescription = stringResource(R.string.patiententry_contentdescription_up_button),
              tint = SimpleTheme.colors.onSurface67
          )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(scrollState)
                .patientFormScrollContent(requesters)
                .padding(
                    top = dimensionResource(R.dimen.spacing_12),
                    end = dimensionResource(R.dimen.spacing_16),
                    bottom = dimensionResource(R.dimen.spacing_32)
                )
        ) {
          PatientEntryForm(
              textFields = textFields,
              errors = errors,
              visibility = visibility,
              labels = labels,
              gender = gender,
              showGenderError = showGenderError,
              identifier = identifier,
              shrId = shrId,
              villageSuggestions = villageSuggestions,
              isConsentGranted = isConsentGranted,
              consentLabel = consentLabel,
              requesters = requesters,
              onGenderPositioned = { genderCoordinates = it },
              onDateOfBirthAndAgePositioned = { dateOfBirthAndAgeCoordinates = it },
              dateOfBirthKeyboardActions = KeyboardActions(
                  onNext = {
                    if (textFields.dateOfBirth.text.isNotBlank() && visibility.colonyOrVillage) {
                      requesters.focusRequester(PatientFormField.ColonyOrVillage).requestFocus()
                    } else {
                      focusManager.moveFocus(FocusDirection.Next)
                    }
                  }
              ),
              onFullNameChange = onFullNameChange,
              onPhoneNumberChange = onPhoneNumberChange,
              onAgeChange = onAgeChange,
              onDateOfBirthChange = onDateOfBirthChange,
              onDateOfBirthFocusChange = onDateOfBirthFocusChange,
              onAlternativeIdChange = onAlternativeIdChange,
              onStreetAddressChange = onStreetAddressChange,
              onColonyOrVillageChange = onColonyOrVillageChange,
              onZoneChange = onZoneChange,
              onDistrictChange = onDistrictChange,
              onStateChange = onStateChange,
              onStateImeDone = onStateImeDone,
              onGenderChange = onGenderChange,
              onConsentChange = onConsentChange,
              onAddShrIdClick = onAddShrIdClick,
              onRemoveShrIdClick = onRemoveShrIdClick
          )
        }
      }

      PatientFormSaveButtonFrame(
          text = stringResource(R.string.patiententry_save_patient),
          isSaving = isSaving,
          onSaveClick = onSaveClick,
          buttonTestTag = PATIENT_ENTRY_SAVE_TEST_TAG,
          progressTestTag = PATIENT_ENTRY_SAVE_PROGRESS_TEST_TAG
      )
    }
  }
}

@Composable
private fun PatientEntryForm(
    textFields: PatientFormTextFields,
    errors: PatientFormFieldErrors,
    visibility: PatientFormFieldVisibility,
    labels: PatientFormFieldLabels,
    gender: Gender?,
    showGenderError: Boolean,
    identifier: String?,
    shrId: PatientEntryShrId,
    villageSuggestions: List<String>,
    isConsentGranted: Boolean,
    @StringRes consentLabel: Int,
    requesters: PatientFormFieldRequesters,
    onGenderPositioned: (LayoutCoordinates) -> Unit,
    onDateOfBirthAndAgePositioned: (LayoutCoordinates) -> Unit,
    dateOfBirthKeyboardActions: KeyboardActions,
    onFullNameChange: (TextFieldValue) -> Unit,
    onPhoneNumberChange: (TextFieldValue) -> Unit,
    onAgeChange: (TextFieldValue) -> Unit,
    onDateOfBirthChange: (TextFieldValue) -> Unit,
    onDateOfBirthFocusChange: (Boolean) -> Unit,
    onAlternativeIdChange: (TextFieldValue) -> Unit,
    onStreetAddressChange: (TextFieldValue) -> Unit,
    onColonyOrVillageChange: (TextFieldValue) -> Unit,
    onZoneChange: (TextFieldValue) -> Unit,
    onDistrictChange: (TextFieldValue) -> Unit,
    onStateChange: (TextFieldValue) -> Unit,
    onStateImeDone: () -> Unit,
    onGenderChange: (Gender) -> Unit,
    onConsentChange: (Boolean) -> Unit,
    onAddShrIdClick: () -> Unit,
    onRemoveShrIdClick: () -> Unit,
) {
  val spacing4 = dimensionResource(R.dimen.spacing_4)
  val spacing8 = dimensionResource(R.dimen.spacing_8)
  val spacing16 = dimensionResource(R.dimen.spacing_16)
  val spacing24 = dimensionResource(R.dimen.spacing_24)

  if (visibility.fullName) {
    PatientFormFullNameField(
        modifier = Modifier.padding(start = spacing4),
        value = textFields.fullName,
        onValueChange = onFullNameChange,
        label = stringResource(labels.fullName),
        error = errors.fullName,
        requesters = requesters
    )
  }

  DateOfBirthAndAgeRow(
      modifier = Modifier
          .onGloballyPositioned(onDateOfBirthAndAgePositioned)
          .padding(start = spacing4),
      age = textFields.age,
      dateOfBirth = textFields.dateOfBirth,
      ageError = errors.age,
      dateOfBirthError = errors.dateOfBirth,
      ageLabel = stringResource(labels.age),
      dateOfBirthLabel = stringResource(labels.dateOfBirth),
      separatorText = stringResource(R.string.patiententry_dateofbirth_and_age_separator),
      separatorTextStyle = SimpleTheme.typography.material.body1,
      showAge = visibility.age,
      showDateOfBirth = visibility.dateOfBirth,
      showSeparator = visibility.dateOfBirthAndAgeSeparator,
      requesters = requesters,
      onAgeChange = onAgeChange,
      onDateOfBirthChange = onDateOfBirthChange,
      onDateOfBirthFocusChange = onDateOfBirthFocusChange,
      dateOfBirthKeyboardActions = dateOfBirthKeyboardActions
  )

  if (identifier != null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = spacing16)
    ) {
      IdentifierLabel(text = stringResource(R.string.patiententry_identifier_bp_passport))
      IdentifierRow(
          modifier = Modifier
              .padding(top = spacing4)
              .testTag(PATIENT_ENTRY_IDENTIFIER_TEST_TAG),
          identifier = identifier
      )
    }
  }

  if (shrId != PatientEntryShrId.Hidden) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = spacing16)
    ) {
      IdentifierLabel(text = stringResource(R.string.identifiertype_health_id))

      when (shrId) {
        is PatientEntryShrId.Displayed -> {
          IdentifierRow(
              modifier = Modifier
                  .padding(top = spacing4)
                  .testTag(PATIENT_ENTRY_SHR_ID_TEST_TAG),
              identifier = shrId.identifier
          )
          PatientFormIdentifierButton(
              modifier = Modifier.testTag(PATIENT_ENTRY_REMOVE_SHR_ID_TEST_TAG),
              text = stringResource(R.string.patientedit_remove_id_button),
              iconRes = R.drawable.ic_highlight_off_24px,
              onClick = onRemoveShrIdClick,
              topPadding = spacing8
          )
        }

        PatientEntryShrId.AddButton -> {
          PatientFormIdentifierButton(
              modifier = Modifier.testTag(PATIENT_ENTRY_ADD_SHR_ID_TEST_TAG),
              text = stringResource(R.string.patientedit_add_button),
              iconRes = R.drawable.ic_add_circle_outline_24px,
              onClick = onAddShrIdClick,
              topPadding = spacing4
          )
        }

        PatientEntryShrId.Hidden -> Unit
      }
    }
  }

  if (visibility.gender) {
    GenderRadioGroup(
        modifier = Modifier
            .padding(top = spacing16, start = spacing4)
            .onGloballyPositioned(onGenderPositioned),
        options = listOfNotNull(
            if (visibility.female) GenderOption(Gender.Female, stringResource(R.string.patiententry_gender_female)) else null,
            if (visibility.male) GenderOption(Gender.Male, stringResource(R.string.patiententry_gender_male)) else null,
            if (visibility.transgender) GenderOption(Gender.Transgender, stringResource(R.string.patiententry_gender_transgender)) else null
        ),
        selectedGender = gender,
        onGenderChange = onGenderChange
    )
  }

  if (showGenderError) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = spacing8, top = spacing4)
            .testTag(PATIENT_ENTRY_GENDER_ERROR_TEST_TAG),
        text = stringResource(R.string.patiententry_error_empty_gender),
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.material.error
    )
  }

  Column(modifier = Modifier.padding(start = spacing4)) {
    if (visibility.phoneNumber) {
      PatientFormPhoneNumberField(
          modifier = Modifier.padding(top = spacing16),
          value = textFields.phoneNumber,
          onValueChange = onPhoneNumberChange,
          label = stringResource(labels.phoneNumber),
          error = errors.phoneNumber,
          requesters = requesters
      )
    }

    PatientFormAddressFields(
        textFields = textFields,
        errors = errors,
        visibility = visibility,
        labels = labels,
        villageSuggestions = villageSuggestions,
        requesters = requesters,
        onAlternativeIdChange = onAlternativeIdChange,
        onStreetAddressChange = onStreetAddressChange,
        onColonyOrVillageChange = onColonyOrVillageChange,
        onZoneChange = onZoneChange,
        onDistrictChange = onDistrictChange,
        onStateChange = onStateChange,
        stateKeyboardActions = KeyboardActions(onDone = { onStateImeDone() })
    )
  }

  Text(
      modifier = Modifier
          .fillMaxWidth()
          .padding(start = spacing8, top = spacing24),
      text = consentText(),
      style = SimpleTheme.typography.material.body1,
      color = SimpleTheme.colors.material.onBackground
  )

  Row(
      modifier = Modifier
          .fillMaxWidth()
          .padding(top = spacing24),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Switch(
        modifier = Modifier.testTag(PATIENT_ENTRY_CONSENT_SWITCH_TEST_TAG),
        checked = isConsentGranted,
        onCheckedChange = onConsentChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colorResource(R.color.simple_light_blue_500),
            checkedTrackColor = colorResource(R.color.simple_light_blue_500)
        )
    )
    Text(
        modifier = Modifier.padding(start = spacing8),
        text = stringResource(consentLabel),
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onBackground
    )
  }
}

@Composable
private fun consentText() = buildAnnotatedString {
  withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
    append(stringResource(R.string.patiententry_consent_header))
  }

  append(stringResource(R.string.patiententry_consent_first_para))
  append("\n\n")
  append(stringResource(R.string.patiententry_consent_second_para))
}

@Composable
private fun IdentifierLabel(text: String) {
  Text(
      modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_4)),
      text = text,
      style = SimpleTheme.typography.material.body2,
      color = SimpleTheme.colors.onSurface67
  )
}

@Composable
private fun IdentifierRow(
    identifier: String,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .background(
              color = colorResource(org.simple.clinic.common.R.color.simple_yellow_100),
              shape = RoundedCornerShape(2.dp)
          )
          .padding(dimensionResource(R.dimen.spacing_4)),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
        painter = painterResource(R.drawable.patient_id_card),
        contentDescription = null,
        tint = SimpleTheme.colors.onSurface67
    )
    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_12)))
    Text(
        text = identifier,
        style = SimpleTheme.typography.body1Numeric,
        color = SimpleTheme.colors.material.onBackground
    )
  }
}

private fun PatientFormFieldVisibility.isVisible(field: PatientFormField): Boolean {
  return when (field) {
    PatientFormField.FullName -> fullName
    PatientFormField.PhoneNumber -> phoneNumber
    PatientFormField.ColonyOrVillage -> colonyOrVillage
    PatientFormField.District -> district
    PatientFormField.State -> state
    PatientFormField.Age -> age
    PatientFormField.DateOfBirth -> dateOfBirth
  }
}

@Preview
@Composable
private fun PatientEntryScreenViewPreview() {
  SimpleTheme {
    PatientEntryScreenViewForPreview(
        textFields = PatientFormTextFields(
            fullName = TextFieldValue("Anish Acharya"),
            phoneNumber = TextFieldValue("9876543210"),
            streetAddress = TextFieldValue("Ganesh Nagar"),
            colonyOrVillage = TextFieldValue("Bathinda"),
            district = TextFieldValue("Bathinda"),
            state = TextFieldValue("Punjab")
        ),
        errors = PatientFormFieldErrors(),
        visibility = PatientFormFieldVisibility(zone = true),
        gender = Gender.Female,
        showGenderError = false,
        identifier = "123 4567",
        shrId = PatientEntryShrId.AddButton,
        isSaving = false
    )
  }
}

@Preview
@Composable
private fun PatientEntryScreenViewWithErrorsPreview() {
  SimpleTheme {
    PatientEntryScreenViewForPreview(
        textFields = PatientFormTextFields(),
        errors = PatientFormFieldErrors(
            fullName = stringResource(R.string.patiententry_error_empty_fullname),
            age = stringResource(R.string.patiententry_error_both_dateofbirth_and_age_empty),
            colonyOrVillage = stringResource(R.string.patiententry_error_empty_colony_or_village),
            district = stringResource(R.string.patiententry_error_empty_district),
            state = stringResource(R.string.patiententry_error_state_empty)
        ),
        visibility = PatientFormFieldVisibility(zone = true),
        gender = null,
        showGenderError = true,
        identifier = null,
        shrId = PatientEntryShrId.Hidden,
        isSaving = true
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun PatientEntryScreenViewLongTextPreview() {
  SimpleTheme {
    PatientEntryScreenViewForPreview(
        textFields = PatientFormTextFields(
            fullName = TextFieldValue("Shreyas Ramachandran Venkataraghavan Subramanian"),
            phoneNumber = TextFieldValue("9876543210"),
            age = TextFieldValue("45"),
            streetAddress = TextFieldValue("House 1234, Road 56, Block C, Mohammadpur Housing Society"),
            colonyOrVillage = TextFieldValue("Mohammadpur"),
            zone = TextFieldValue("Zone 5"),
            district = TextFieldValue("Dhaka North City Corporation"),
            state = TextFieldValue("Dhaka")
        ),
        errors = PatientFormFieldErrors(
            phoneNumber = stringResource(R.string.patiententry_error_phonenumber_length_less, "6")
        ),
        visibility = PatientFormFieldVisibility(dateOfBirth = false, dateOfBirthAndAgeSeparator = false, zone = true),
        gender = Gender.Transgender,
        showGenderError = false,
        identifier = "123 4567",
        shrId = PatientEntryShrId.Displayed(identifier = "91234567890"),
        isSaving = false
    )
  }
}

@Composable
private fun PatientEntryScreenViewForPreview(
    textFields: PatientFormTextFields,
    errors: PatientFormFieldErrors,
    visibility: PatientFormFieldVisibility,
    gender: Gender?,
    showGenderError: Boolean,
    identifier: String?,
    shrId: PatientEntryShrId,
    isSaving: Boolean,
) {
  PatientEntryScreenView(
      textFields = textFields,
      errors = errors,
      visibility = visibility,
      labels = PatientEntryFieldLabels(),
      gender = gender,
      showGenderError = showGenderError,
      identifier = identifier,
      shrId = shrId,
      villageSuggestions = emptyList(),
      isConsentGranted = true,
      consentLabel = R.string.patiententry_consent_whatsapp_sms_reminders,
      isSaving = isSaving,
      scrollToFirstError = false,
      onScrollToFirstErrorHandled = {},
      scrollToDateOfBirthAndAge = false,
      onScrollToDateOfBirthAndAgeHandled = {},
      fieldToShowKeyboardFor = null,
      onKeyboardShownForField = {},
      onBackClick = {},
      onSaveClick = {},
      onFullNameChange = {},
      onPhoneNumberChange = {},
      onAgeChange = {},
      onDateOfBirthChange = {},
      onDateOfBirthFocusChange = {},
      onAlternativeIdChange = {},
      onStreetAddressChange = {},
      onColonyOrVillageChange = {},
      onZoneChange = {},
      onDistrictChange = {},
      onStateChange = {},
      onStateImeDone = {},
      onGenderChange = {},
      onConsentChange = {},
      onAddShrIdClick = {},
      onRemoveShrIdClick = {}
  )
}
