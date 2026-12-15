package org.simple.clinic.editpatient.compose

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleRedInverseTheme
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

const val EDIT_PATIENT_BACK_TEST_TAG = "EDIT_PATIENT_BACK"
const val EDIT_PATIENT_SAVE_TEST_TAG = "EDIT_PATIENT_SAVE"
const val EDIT_PATIENT_SAVE_PROGRESS_TEST_TAG = "EDIT_PATIENT_SAVE_PROGRESS"
const val EDIT_PATIENT_DELETE_TEST_TAG = "EDIT_PATIENT_DELETE"
const val EDIT_PATIENT_ADD_BP_PASSPORT_TEST_TAG = "EDIT_PATIENT_ADD_BP_PASSPORT"
const val EDIT_PATIENT_BP_PASSPORT_TEST_TAG = "EDIT_PATIENT_BP_PASSPORT"
const val EDIT_PATIENT_SHR_ID_TEST_TAG = "EDIT_PATIENT_SHR_ID"
const val EDIT_PATIENT_ADD_SHR_ID_TEST_TAG = "EDIT_PATIENT_ADD_SHR_ID"
const val EDIT_PATIENT_REMOVE_SHR_ID_TEST_TAG = "EDIT_PATIENT_REMOVE_SHR_ID"

private val HIGHLIGHTED_IDENTIFIER_OFFSET = 8.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditPatientScreenView(
    textFields: PatientFormTextFields,
    errors: PatientFormFieldErrors,
    visibility: PatientFormFieldVisibility,
    labels: PatientFormFieldLabels,
    gender: Gender?,
    bpPassports: List<EditPatientBpPassport>,
    shrId: EditPatientShrId,
    villageSuggestions: List<String>,
    isSaving: Boolean,
    scrollToFirstError: Boolean,
    onScrollToFirstErrorHandled: () -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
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
    onGenderChange: (Gender) -> Unit,
    onAddBpPassportClick: () -> Unit,
    onAddShrIdClick: () -> Unit,
    onRemoveShrIdClick: () -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
  val requesters = rememberPatientFormFieldRequesters()
  val currentOnScrollToFirstErrorHandled by rememberUpdatedState(onScrollToFirstErrorHandled)
  val keyboardController = LocalSoftwareKeyboardController.current
  val isKeyboardVisible by rememberUpdatedState(WindowInsets.isImeVisible)

  LaunchedEffect(scrollToFirstError) {
    if (!scrollToFirstError) return@LaunchedEffect

    val fieldsWithErrors = listOf(
        PatientFormField.FullName to (visibility.fullName && !errors.fullName.isNullOrBlank()),
        PatientFormField.PhoneNumber to (visibility.phoneNumber && !errors.phoneNumber.isNullOrBlank()),
        PatientFormField.ColonyOrVillage to (visibility.colonyOrVillage && !errors.colonyOrVillage.isNullOrBlank()),
        PatientFormField.District to (visibility.district && !errors.district.isNullOrBlank()),
        PatientFormField.State to (visibility.state && !errors.state.isNullOrBlank()),
        PatientFormField.Age to (visibility.age && !errors.age.isNullOrBlank()),
        PatientFormField.DateOfBirth to (visibility.dateOfBirth && !errors.dateOfBirth.isNullOrBlank())
    )

    val firstFieldWithError = fieldsWithErrors.firstOrNull { (_, hasError) -> hasError }?.first

    try {
      if (firstFieldWithError != null) {
        requesters.scrollToTopAndFocus(
            field = firstFieldWithError,
            scrollState = scrollState,
            wasKeyboardVisible = isKeyboardVisible,
            keyboardController = keyboardController
        )
      }
    } finally {
      currentOnScrollToFirstErrorHandled()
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
      Box(
          modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
      ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .patientFormScrollContent(requesters)
                .padding(
                    start = dimensionResource(R.dimen.spacing_56),
                    top = dimensionResource(R.dimen.spacing_12),
                    end = dimensionResource(R.dimen.spacing_16),
                    bottom = dimensionResource(R.dimen.spacing_56)
                )
        ) {
          EditPatientForm(
              textFields = textFields,
              errors = errors,
              visibility = visibility,
              labels = labels,
              gender = gender,
              bpPassports = bpPassports,
              shrId = shrId,
              villageSuggestions = villageSuggestions,
              requesters = requesters,
              onDeleteClick = onDeleteClick,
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
              onGenderChange = onGenderChange,
              onAddBpPassportClick = onAddBpPassportClick,
              onAddShrIdClick = onAddShrIdClick,
              onRemoveShrIdClick = onRemoveShrIdClick
          )
        }

        IconButton(
            modifier = Modifier
                .size(56.dp)
                .testTag(EDIT_PATIENT_BACK_TEST_TAG),
            onClick = onBackClick
        ) {
          Icon(
              painter = painterResource(R.drawable.ic_close_24dp),
              contentDescription = null,
              tint = SimpleTheme.colors.onSurface67
          )
        }
      }

      PatientFormSaveButtonFrame(
          text = stringResource(R.string.patientedit_save_patient),
          isSaving = isSaving,
          onSaveClick = onSaveClick,
          buttonTestTag = EDIT_PATIENT_SAVE_TEST_TAG,
          progressTestTag = EDIT_PATIENT_SAVE_PROGRESS_TEST_TAG
      )
    }
  }
}

@Composable
private fun ColumnScope.EditPatientForm(
    textFields: PatientFormTextFields,
    errors: PatientFormFieldErrors,
    visibility: PatientFormFieldVisibility,
    labels: PatientFormFieldLabels,
    gender: Gender?,
    bpPassports: List<EditPatientBpPassport>,
    shrId: EditPatientShrId,
    villageSuggestions: List<String>,
    requesters: PatientFormFieldRequesters,
    onDeleteClick: () -> Unit,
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
    onGenderChange: (Gender) -> Unit,
    onAddBpPassportClick: () -> Unit,
    onAddShrIdClick: () -> Unit,
    onRemoveShrIdClick: () -> Unit,
) {
  val spacing16 = dimensionResource(R.dimen.spacing_16)

  if (visibility.fullName) {
    PatientFormFullNameField(
        value = textFields.fullName,
        onValueChange = onFullNameChange,
        label = stringResource(labels.fullName),
        error = errors.fullName,
        requesters = requesters
    )
  }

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

  DateOfBirthAndAgeRow(
      age = textFields.age,
      dateOfBirth = textFields.dateOfBirth,
      ageError = errors.age,
      dateOfBirthError = errors.dateOfBirth,
      ageLabel = stringResource(labels.age),
      dateOfBirthLabel = stringResource(labels.dateOfBirth),
      separatorText = stringResource(R.string.patientedit_dateofbirth_and_age_separator),
      separatorTextStyle = SimpleTheme.typography.material.body2,
      showAge = visibility.age,
      showDateOfBirth = visibility.dateOfBirth,
      showSeparator = visibility.dateOfBirthAndAgeSeparator,
      requesters = requesters,
      onAgeChange = onAgeChange,
      onDateOfBirthChange = onDateOfBirthChange,
      onDateOfBirthFocusChange = onDateOfBirthFocusChange
  )

  Text(
      modifier = Modifier.padding(
          top = dimensionResource(R.dimen.spacing_24),
          end = spacing16
      ),
      text = stringResource(R.string.patientedit_bp_passports_label),
      style = SimpleTheme.typography.material.body2,
      color = SimpleTheme.colors.onSurface67
  )

  if (bpPassports.isNotEmpty()) {
    Column(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8))) {
      bpPassports.forEach { bpPassport ->
        IdentifierRow(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.spacing_8))
                .testTag(EDIT_PATIENT_BP_PASSPORT_TEST_TAG),
            identifier = bpPassport.identifier,
            isHighlighted = bpPassport.isHighlighted
        )
      }
    }
  }

  PatientFormIdentifierButton(
      modifier = Modifier.testTag(EDIT_PATIENT_ADD_BP_PASSPORT_TEST_TAG),
      text = stringResource(R.string.patientedit_add_button),
      iconRes = R.drawable.ic_add_circle_outline_24px,
      onClick = onAddBpPassportClick
  )

  ShrIdSection(
      shrId = shrId,
      onAddShrIdClick = onAddShrIdClick,
      onRemoveShrIdClick = onRemoveShrIdClick
  )

  if (visibility.gender) {
    GenderRadioGroup(
        modifier = Modifier.padding(top = spacing16),
        options = listOfNotNull(
            if (visibility.female) GenderOption(Gender.Female, stringResource(R.string.patientedit_gender_female)) else null,
            if (visibility.male) GenderOption(Gender.Male, stringResource(R.string.patientedit_gender_male)) else null,
            if (visibility.transgender) GenderOption(Gender.Transgender, stringResource(R.string.patientedit_gender_transgender)) else null
        ),
        selectedGender = gender,
        onGenderChange = onGenderChange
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
      onStateChange = onStateChange
  )

  SimpleRedInverseTheme {
    FilledButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = spacing16)
            .testTag(EDIT_PATIENT_DELETE_TEST_TAG),
        onClick = onDeleteClick
    ) {
      Text(text = stringResource(R.string.patientedit_delete_patient).uppercase())
    }
  }
}

@Composable
private fun ShrIdSection(
    shrId: EditPatientShrId,
    onAddShrIdClick: () -> Unit,
    onRemoveShrIdClick: () -> Unit,
) {
  val label = when (shrId) {
    EditPatientShrId.Hidden -> return
    EditPatientShrId.AddButton -> stringResource(R.string.identifiertype_health_id)
    is EditPatientShrId.Displayed -> shrId.label
  }

  Text(
      modifier = Modifier.padding(
          top = dimensionResource(R.dimen.spacing_24),
          end = dimensionResource(R.dimen.spacing_16)
      ),
      text = label,
      style = SimpleTheme.typography.material.body2,
      color = SimpleTheme.colors.onSurface67
  )

  when (shrId) {
    is EditPatientShrId.Displayed -> {
      IdentifierRow(
          modifier = Modifier
              .padding(top = dimensionResource(R.dimen.spacing_8))
              .testTag(EDIT_PATIENT_SHR_ID_TEST_TAG),
          identifier = shrId.identifier,
          isHighlighted = shrId.isHighlighted
      )

      PatientFormIdentifierButton(
          modifier = Modifier.testTag(EDIT_PATIENT_REMOVE_SHR_ID_TEST_TAG),
          text = stringResource(R.string.patientedit_remove_id_button),
          iconRes = R.drawable.ic_highlight_off_24px,
          onClick = onRemoveShrIdClick
      )
    }

    EditPatientShrId.AddButton -> {
      PatientFormIdentifierButton(
          modifier = Modifier.testTag(EDIT_PATIENT_ADD_SHR_ID_TEST_TAG),
          text = stringResource(R.string.patientedit_add_button),
          iconRes = R.drawable.ic_add_circle_outline_24px,
          onClick = onAddShrIdClick
      )
    }

    EditPatientShrId.Hidden -> Unit
  }
}

@Composable
private fun IdentifierRow(
    identifier: String,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
) {
  val verticalPadding = if (isHighlighted) dimensionResource(R.dimen.spacing_4) else 0.dp
  val background = if (isHighlighted) {
    colorResource(org.simple.clinic.common.R.color.simple_yellow_100)
  } else {
    Color.Transparent
  }

  Row(
      modifier = modifier
          .extendStart(HIGHLIGHTED_IDENTIFIER_OFFSET)
          .fillMaxWidth()
          .background(background)
          .padding(
              horizontal = dimensionResource(R.dimen.spacing_8),
              vertical = verticalPadding
          ),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
        painter = painterResource(R.drawable.patient_id_card),
        contentDescription = null,
        tint = SimpleTheme.colors.onSurface67
    )
    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
    Text(
        text = identifier,
        style = SimpleTheme.typography.body1Numeric,
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

private fun Modifier.extendStart(amount: Dp): Modifier = layout { measurable, constraints ->
  val extra = amount.roundToPx()

  if (!constraints.hasBoundedWidth) {
    val placeable = measurable.measure(constraints)
    return@layout layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
  }

  val placeable = measurable.measure(
      constraints.copy(
          minWidth = constraints.minWidth + extra,
          maxWidth = constraints.maxWidth + extra
      )
  )

  layout((placeable.width - extra).coerceAtLeast(0), placeable.height) {
    placeable.placeRelative(-extra, 0)
  }
}

@Preview
@Composable
private fun EditPatientScreenViewPreview() {
  SimpleTheme {
    EditPatientScreenViewForPreview(
        textFields = PatientFormTextFields(
            fullName = TextFieldValue("Anish Acharya"),
            phoneNumber = TextFieldValue("9876543210"),
            dateOfBirth = TextFieldValue("01/01/1980"),
            streetAddress = TextFieldValue("Ganesh Nagar"),
            colonyOrVillage = TextFieldValue("Bathinda"),
            district = TextFieldValue("Bathinda"),
            state = TextFieldValue("Punjab")
        ),
        errors = PatientFormFieldErrors(),
        visibility = PatientFormFieldVisibility(age = false, dateOfBirthAndAgeSeparator = false),
        bpPassports = listOf(
            EditPatientBpPassport(identifier = "123 4567", isHighlighted = false),
            EditPatientBpPassport(identifier = "765 4321", isHighlighted = true)
        ),
        shrId = EditPatientShrId.AddButton,
        isSaving = false
    )
  }
}

@Preview
@Composable
private fun EditPatientScreenViewWithErrorsPreview() {
  SimpleTheme {
    EditPatientScreenViewForPreview(
        textFields = PatientFormTextFields(),
        errors = PatientFormFieldErrors(
            fullName = stringResource(R.string.patientedit_error_empty_fullname),
            age = stringResource(R.string.patientedit_error_both_dateofbirth_and_age_empty),
            colonyOrVillage = stringResource(R.string.patientedit_error_empty_colony_or_village),
            district = stringResource(R.string.patientedit_error_empty_district),
            state = stringResource(R.string.patientedit_error_state_empty)
        ),
        visibility = PatientFormFieldVisibility(),
        bpPassports = emptyList(),
        shrId = EditPatientShrId.Hidden,
        isSaving = true
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun EditPatientScreenViewLongTextPreview() {
  SimpleTheme {
    EditPatientScreenViewForPreview(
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
            phoneNumber = stringResource(R.string.patientedit_error_phonenumber_length_less, "6")
        ),
        visibility = PatientFormFieldVisibility(dateOfBirth = false, dateOfBirthAndAgeSeparator = false, zone = true),
        bpPassports = listOf(EditPatientBpPassport(identifier = "123 4567", isHighlighted = false)),
        shrId = EditPatientShrId.Displayed(
            label = stringResource(R.string.identifiertype_health_id),
            identifier = "91234567890",
            isHighlighted = true
        ),
        isSaving = false
    )
  }
}

@Composable
private fun EditPatientScreenViewForPreview(
    textFields: PatientFormTextFields,
    errors: PatientFormFieldErrors,
    visibility: PatientFormFieldVisibility,
    bpPassports: List<EditPatientBpPassport>,
    shrId: EditPatientShrId,
    isSaving: Boolean,
) {
  EditPatientScreenView(
      textFields = textFields,
      errors = errors,
      visibility = visibility,
      labels = EditPatientFieldLabels(),
      gender = Gender.Female,
      bpPassports = bpPassports,
      shrId = shrId,
      villageSuggestions = emptyList(),
      isSaving = isSaving,
      scrollToFirstError = false,
      onScrollToFirstErrorHandled = {},
      onBackClick = {},
      onSaveClick = {},
      onDeleteClick = {},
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
      onGenderChange = {},
      onAddBpPassportClick = {},
      onAddShrIdClick = {},
      onRemoveShrIdClick = {}
  )
}
