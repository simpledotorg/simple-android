package org.simple.clinic.editpatient.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.RadioButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.layout
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleRedInverseTheme
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.Gender

const val EDIT_PATIENT_BACK_TEST_TAG = "EDIT_PATIENT_BACK"
const val EDIT_PATIENT_SAVE_TEST_TAG = "EDIT_PATIENT_SAVE"
const val EDIT_PATIENT_SAVE_PROGRESS_TEST_TAG = "EDIT_PATIENT_SAVE_PROGRESS"
const val EDIT_PATIENT_DELETE_TEST_TAG = "EDIT_PATIENT_DELETE"
const val EDIT_PATIENT_FULL_NAME_TEST_TAG = "EDIT_PATIENT_FULL_NAME"
const val EDIT_PATIENT_PHONE_NUMBER_TEST_TAG = "EDIT_PATIENT_PHONE_NUMBER"
const val EDIT_PATIENT_AGE_TEST_TAG = "EDIT_PATIENT_AGE"
const val EDIT_PATIENT_DATE_OF_BIRTH_TEST_TAG = "EDIT_PATIENT_DATE_OF_BIRTH"
const val EDIT_PATIENT_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG = "EDIT_PATIENT_DATE_OF_BIRTH_AND_AGE_SEPARATOR"
const val EDIT_PATIENT_ALTERNATIVE_ID_TEST_TAG = "EDIT_PATIENT_ALTERNATIVE_ID"
const val EDIT_PATIENT_STREET_ADDRESS_TEST_TAG = "EDIT_PATIENT_STREET_ADDRESS"
const val EDIT_PATIENT_COLONY_OR_VILLAGE_TEST_TAG = "EDIT_PATIENT_COLONY_OR_VILLAGE"
const val EDIT_PATIENT_ZONE_TEST_TAG = "EDIT_PATIENT_ZONE"
const val EDIT_PATIENT_DISTRICT_TEST_TAG = "EDIT_PATIENT_DISTRICT"
const val EDIT_PATIENT_STATE_TEST_TAG = "EDIT_PATIENT_STATE"
const val EDIT_PATIENT_ADD_BP_PASSPORT_TEST_TAG = "EDIT_PATIENT_ADD_BP_PASSPORT"
const val EDIT_PATIENT_BP_PASSPORT_TEST_TAG = "EDIT_PATIENT_BP_PASSPORT"
const val EDIT_PATIENT_SHR_ID_TEST_TAG = "EDIT_PATIENT_SHR_ID"
const val EDIT_PATIENT_ADD_SHR_ID_TEST_TAG = "EDIT_PATIENT_ADD_SHR_ID"
const val EDIT_PATIENT_REMOVE_SHR_ID_TEST_TAG = "EDIT_PATIENT_REMOVE_SHR_ID"
const val EDIT_PATIENT_VILLAGE_SUGGESTION_TEST_TAG = "EDIT_PATIENT_VILLAGE_SUGGESTION"

fun editPatientGenderTestTag(gender: Gender) = "EDIT_PATIENT_GENDER_${gender.javaClass.simpleName}"

private const val DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS = 250
private val HIGHLIGHTED_IDENTIFIER_OFFSET = 8.dp

private enum class ErrorField {
  FullName,
  PhoneNumber,
  ColonyOrVillage,
  District,
  State,
  Age,
  DateOfBirth
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditPatientScreenView(
    textFields: EditPatientTextFields,
    errors: EditPatientFieldErrors,
    visibility: EditPatientFieldVisibility,
    labels: EditPatientFieldLabels,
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
  val focusRequesters = remember { ErrorField.entries.associateWith { FocusRequester() } }
  val bringIntoViewRequesters = remember { ErrorField.entries.associateWith { BringIntoViewRequester() } }
  val currentOnScrollToFirstErrorHandled by rememberUpdatedState(onScrollToFirstErrorHandled)
  val keyboardController = LocalSoftwareKeyboardController.current
  val isKeyboardVisible by rememberUpdatedState(WindowInsets.isImeVisible)

  LaunchedEffect(scrollToFirstError) {
    if (!scrollToFirstError) return@LaunchedEffect

    val fieldsWithErrors = listOf(
        ErrorField.FullName to (visibility.fullName && !errors.fullName.isNullOrBlank()),
        ErrorField.PhoneNumber to (visibility.phoneNumber && !errors.phoneNumber.isNullOrBlank()),
        ErrorField.ColonyOrVillage to (visibility.colonyOrVillage && !errors.colonyOrVillage.isNullOrBlank()),
        ErrorField.District to (visibility.district && !errors.district.isNullOrBlank()),
        ErrorField.State to (visibility.state && !errors.state.isNullOrBlank()),
        ErrorField.Age to (visibility.age && !errors.age.isNullOrBlank()),
        ErrorField.DateOfBirth to (visibility.dateOfBirth && !errors.dateOfBirth.isNullOrBlank())
    )

    val firstFieldWithError = fieldsWithErrors.firstOrNull { (_, hasError) -> hasError }?.first

    try {
      if (firstFieldWithError != null) {
        val wasKeyboardVisible = isKeyboardVisible

        bringIntoViewRequesters.getValue(firstFieldWithError).bringIntoView()
        focusRequesters.getValue(firstFieldWithError).requestFocus()

        if (!wasKeyboardVisible) {
          withFrameNanos { }
          keyboardController?.hide()
        }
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
              focusRequesters = focusRequesters,
              bringIntoViewRequesters = bringIntoViewRequesters,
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

      SaveButtonFrame(
          isSaving = isSaving,
          onSaveClick = onSaveClick
      )
    }
  }
}

@Composable
private fun ColumnScope.EditPatientForm(
    textFields: EditPatientTextFields,
    errors: EditPatientFieldErrors,
    visibility: EditPatientFieldVisibility,
    labels: EditPatientFieldLabels,
    gender: Gender?,
    bpPassports: List<EditPatientBpPassport>,
    shrId: EditPatientShrId,
    villageSuggestions: List<String>,
    focusRequesters: Map<ErrorField, FocusRequester>,
    bringIntoViewRequesters: Map<ErrorField, BringIntoViewRequester>,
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
  val addressKeyboardOptions = KeyboardOptions(
      capitalization = KeyboardCapitalization.Sentences,
      keyboardType = KeyboardType.Text,
      imeAction = ImeAction.Next
  )
  val allowedPhoneNumberCharacters = stringResource(R.string.latin_numeric_characters)

  if (visibility.fullName) {
    EditPatientTextField(
        modifier = Modifier.errorField(ErrorField.FullName, focusRequesters, bringIntoViewRequesters),
        value = textFields.fullName,
        onValueChange = onFullNameChange,
        label = stringResource(labels.fullName),
        error = errors.fullName,
        testTag = EDIT_PATIENT_FULL_NAME_TEST_TAG,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next
        )
    )
  }

  if (visibility.phoneNumber) {
    EditPatientTextField(
        modifier = Modifier
            .padding(top = spacing16)
            .errorField(ErrorField.PhoneNumber, focusRequesters, bringIntoViewRequesters),
        value = textFields.phoneNumber,
        onValueChange = { newValue ->
          if (newValue.text.all { it in allowedPhoneNumberCharacters }) {
            onPhoneNumberChange(newValue)
          }
        },
        label = stringResource(labels.phoneNumber),
        error = errors.phoneNumber,
        testTag = EDIT_PATIENT_PHONE_NUMBER_TEST_TAG,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Next
        )
    )
  }

  DateOfBirthAndAgeRow(
      age = textFields.age,
      dateOfBirth = textFields.dateOfBirth,
      ageError = errors.age,
      dateOfBirthError = errors.dateOfBirth,
      ageLabel = stringResource(labels.age),
      dateOfBirthLabel = stringResource(labels.dateOfBirth),
      showAge = visibility.age,
      showDateOfBirth = visibility.dateOfBirth,
      showSeparator = visibility.dateOfBirthAndAgeSeparator,
      focusRequesters = focusRequesters,
      bringIntoViewRequesters = bringIntoViewRequesters,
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

  IdentifierButton(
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
        selectedGender = gender,
        visibility = visibility,
        onGenderChange = onGenderChange
    )
  }

  if (visibility.alternativeId) {
    EditPatientTextField(
        modifier = Modifier.padding(top = spacing16),
        value = textFields.alternativeId,
        onValueChange = onAlternativeIdChange,
        label = stringResource(labels.alternativeId),
        error = null,
        testTag = EDIT_PATIENT_ALTERNATIVE_ID_TEST_TAG,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    )
  }

  if (visibility.streetAddress) {
    EditPatientTextField(
        modifier = Modifier.padding(top = spacing16),
        value = textFields.streetAddress,
        onValueChange = onStreetAddressChange,
        label = stringResource(labels.streetAddress),
        error = null,
        testTag = EDIT_PATIENT_STREET_ADDRESS_TEST_TAG,
        keyboardOptions = addressKeyboardOptions
    )
  }

  if (visibility.colonyOrVillage) {
    ColonyOrVillageTextField(
        modifier = Modifier
            .padding(top = spacing16)
            .errorField(ErrorField.ColonyOrVillage, focusRequesters, bringIntoViewRequesters),
        value = textFields.colonyOrVillage,
        onValueChange = onColonyOrVillageChange,
        label = stringResource(labels.colonyOrVillage),
        error = errors.colonyOrVillage,
        suggestions = villageSuggestions,
        keyboardOptions = addressKeyboardOptions
    )
  }

  if (visibility.zone) {
    EditPatientTextField(
        modifier = Modifier.padding(top = spacing16),
        value = textFields.zone,
        onValueChange = onZoneChange,
        label = stringResource(labels.zone),
        error = null,
        testTag = EDIT_PATIENT_ZONE_TEST_TAG,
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
        EditPatientTextField(
            modifier = Modifier
                .weight(1f)
                .padding(end = dimensionResource(R.dimen.spacing_4))
                .errorField(ErrorField.District, focusRequesters, bringIntoViewRequesters),
            value = textFields.district,
            onValueChange = onDistrictChange,
            label = stringResource(labels.district),
            error = errors.district,
            testTag = EDIT_PATIENT_DISTRICT_TEST_TAG,
            keyboardOptions = addressKeyboardOptions,
            showClearButton = false
        )
      }

      if (visibility.state) {
        EditPatientTextField(
            modifier = Modifier
                .weight(1f)
                .padding(start = dimensionResource(R.dimen.spacing_4))
                .errorField(ErrorField.State, focusRequesters, bringIntoViewRequesters),
            value = textFields.state,
            onValueChange = onStateChange,
            label = stringResource(labels.state),
            error = errors.state,
            testTag = EDIT_PATIENT_STATE_TEST_TAG,
            keyboardOptions = addressKeyboardOptions.copy(imeAction = ImeAction.Done),
            showClearButton = false
        )
      }
    }
  }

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
private fun DateOfBirthAndAgeRow(
    age: TextFieldValue,
    dateOfBirth: TextFieldValue,
    ageError: String?,
    dateOfBirthError: String?,
    ageLabel: String,
    dateOfBirthLabel: String,
    showAge: Boolean,
    showDateOfBirth: Boolean,
    showSeparator: Boolean,
    focusRequesters: Map<ErrorField, FocusRequester>,
    bringIntoViewRequesters: Map<ErrorField, BringIntoViewRequester>,
    onAgeChange: (TextFieldValue) -> Unit,
    onDateOfBirthChange: (TextFieldValue) -> Unit,
    onDateOfBirthFocusChange: (Boolean) -> Unit,
) {
  val enterTransition = fadeIn(tween(DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing)) +
      expandHorizontally(tween(DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing))
  val exitTransition = fadeOut(tween(DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing)) +
      shrinkHorizontally(tween(DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing))

  Row(
      modifier = Modifier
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
      EditPatientTextField(
          modifier = Modifier.errorField(ErrorField.Age, focusRequesters, bringIntoViewRequesters),
          value = age,
          onValueChange = { newValue ->
            if (newValue.text.all(Char::isDigit)) {
              onAgeChange(limitLength(age, newValue, AGE_MAX_LENGTH))
            }
          },
          label = ageLabel,
          error = ageError,
          testTag = EDIT_PATIENT_AGE_TEST_TAG,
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
              .testTag(EDIT_PATIENT_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG),
          text = stringResource(R.string.patientedit_dateofbirth_and_age_separator).uppercase(),
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.onSurface67
      )
    }

    AnimatedVisibility(
        modifier = Modifier.weight(1f, fill = false),
        visible = showDateOfBirth,
        enter = enterTransition,
        exit = exitTransition
    ) {
      EditPatientTextField(
          modifier = Modifier.errorField(ErrorField.DateOfBirth, focusRequesters, bringIntoViewRequesters),
          value = dateOfBirth,
          onValueChange = { newValue -> onDateOfBirthChange(formatDateOfBirthInput(dateOfBirth, newValue)) },
          label = dateOfBirthLabel,
          error = dateOfBirthError,
          testTag = EDIT_PATIENT_DATE_OF_BIRTH_TEST_TAG,
          keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Number,
              imeAction = ImeAction.Next
          ),
          onFocusChange = onDateOfBirthFocusChange
      )
    }
  }
}

private const val AGE_MAX_LENGTH = 3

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

      IdentifierButton(
          modifier = Modifier.testTag(EDIT_PATIENT_REMOVE_SHR_ID_TEST_TAG),
          text = stringResource(R.string.patientedit_remove_id_button),
          iconRes = R.drawable.ic_highlight_off_24px,
          onClick = onRemoveShrIdClick
      )
    }

    EditPatientShrId.AddButton -> {
      IdentifierButton(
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

@Composable
private fun IdentifierButton(
    text: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  TextButton(
      modifier = modifier
          .padding(top = dimensionResource(R.dimen.spacing_8))
          .defaultMinSize(minHeight = dimensionResource(R.dimen.spacing_32)),
      contentPadding = PaddingValues(
          start = dimensionResource(R.dimen.spacing_2),
          top = dimensionResource(R.dimen.spacing_4),
          end = 0.dp,
          bottom = dimensionResource(R.dimen.spacing_4)
      ),
      onClick = onClick
  ) {
    Icon(
        painter = painterResource(iconRes),
        contentDescription = null
    )
    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
    Text(
        text = text.uppercase(),
        style = SimpleTheme.typography.material.button
    )
  }
}

@Composable
private fun GenderRadioGroup(
    selectedGender: Gender?,
    visibility: EditPatientFieldVisibility,
    onGenderChange: (Gender) -> Unit,
    modifier: Modifier = Modifier,
) {
  val genders = listOfNotNull(
      if (visibility.female) Gender.Female to R.string.patientedit_gender_female else null,
      if (visibility.male) Gender.Male to R.string.patientedit_gender_male else null,
      if (visibility.transgender) Gender.Transgender to R.string.patientedit_gender_transgender else null
  )

  Row(
      modifier = modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
  ) {
    genders.forEachIndexed { index, (gender, labelRes) ->
      val isSelected = gender == selectedGender
      val isTransgender = gender == Gender.Transgender

      Row(
          modifier = Modifier
              .then(if (isTransgender) Modifier.weight(1f, fill = false) else Modifier)
              .then(if (index == 0) Modifier.offset(x = (-2).dp) else Modifier.padding(start = dimensionResource(R.dimen.spacing_16)))
              .defaultMinSize(minHeight = 48.dp)
              .selectable(
                  selected = isSelected,
                  role = Role.RadioButton,
                  onClick = {
                    if (!isSelected) onGenderChange(gender)
                  }
              )
              .testTag(editPatientGenderTestTag(gender)),
          verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
            modifier = Modifier.width(32.dp),
            contentAlignment = Alignment.Center
        ) {
          RadioButton(
              selected = isSelected,
              onClick = null
          )
        }
        Text(
            modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_4), end = dimensionResource(R.dimen.spacing_4)),
            text = stringResource(labelRes),
            style = SimpleTheme.typography.material.body2,
            color = if (isSelected) SimpleTheme.colors.material.onSurface else SimpleTheme.colors.onSurface67,
            maxLines = if (isTransgender) 1 else Int.MAX_VALUE,
            overflow = if (isTransgender) TextOverflow.Ellipsis else TextOverflow.Clip
        )
      }
    }
  }
}

@Composable
private fun SaveButtonFrame(
    isSaving: Boolean,
    onSaveClick: () -> Unit,
) {
  Box(
      modifier = Modifier
          .fillMaxWidth()
          .background(SimpleTheme.colors.material.primaryVariant)
          .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
          .padding(dimensionResource(R.dimen.spacing_12))
  ) {
    FilledButton(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(EDIT_PATIENT_SAVE_TEST_TAG),
        onClick = {
          if (!isSaving) onSaveClick()
        }
    ) {
      if (isSaving) {
        CircularProgressIndicator(
            modifier = Modifier
                .size(dimensionResource(R.dimen.spacing_24))
                .testTag(EDIT_PATIENT_SAVE_PROGRESS_TEST_TAG),
            color = SimpleTheme.colors.material.onPrimary
        )
      } else {
        Text(text = stringResource(R.string.patientedit_save_patient).uppercase())
      }
    }
  }
}

private fun Modifier.errorField(
    field: ErrorField,
    focusRequesters: Map<ErrorField, FocusRequester>,
    bringIntoViewRequesters: Map<ErrorField, BringIntoViewRequester>,
): Modifier = this
    .bringIntoViewRequester(bringIntoViewRequesters.getValue(field))
    .focusRequester(focusRequesters.getValue(field))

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
        textFields = EditPatientTextFields(
            fullName = TextFieldValue("Anish Acharya"),
            phoneNumber = TextFieldValue("9876543210"),
            dateOfBirth = TextFieldValue("01/01/1980"),
            streetAddress = TextFieldValue("Ganesh Nagar"),
            colonyOrVillage = TextFieldValue("Bathinda"),
            district = TextFieldValue("Bathinda"),
            state = TextFieldValue("Punjab")
        ),
        errors = EditPatientFieldErrors(),
        visibility = EditPatientFieldVisibility(age = false, dateOfBirthAndAgeSeparator = false),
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
        textFields = EditPatientTextFields(),
        errors = EditPatientFieldErrors(
            fullName = stringResource(R.string.patientedit_error_empty_fullname),
            age = stringResource(R.string.patientedit_error_both_dateofbirth_and_age_empty),
            colonyOrVillage = stringResource(R.string.patientedit_error_empty_colony_or_village),
            district = stringResource(R.string.patientedit_error_empty_district),
            state = stringResource(R.string.patientedit_error_state_empty)
        ),
        visibility = EditPatientFieldVisibility(),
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
        textFields = EditPatientTextFields(
            fullName = TextFieldValue("Shreyas Ramachandran Venkataraghavan Subramanian"),
            phoneNumber = TextFieldValue("9876543210"),
            age = TextFieldValue("45"),
            streetAddress = TextFieldValue("House 1234, Road 56, Block C, Mohammadpur Housing Society"),
            colonyOrVillage = TextFieldValue("Mohammadpur"),
            zone = TextFieldValue("Zone 5"),
            district = TextFieldValue("Dhaka North City Corporation"),
            state = TextFieldValue("Dhaka")
        ),
        errors = EditPatientFieldErrors(
            phoneNumber = stringResource(R.string.patientedit_error_phonenumber_length_less, "6")
        ),
        visibility = EditPatientFieldVisibility(dateOfBirth = false, dateOfBirthAndAgeSeparator = false, zone = true),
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
    textFields: EditPatientTextFields,
    errors: EditPatientFieldErrors,
    visibility: EditPatientFieldVisibility,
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
