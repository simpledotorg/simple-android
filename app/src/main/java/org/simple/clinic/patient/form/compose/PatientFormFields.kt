package org.simple.clinic.patient.form.compose

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.Gender
import kotlin.math.roundToInt

const val PATIENT_FORM_FULL_NAME_TEST_TAG = "PATIENT_FORM_FULL_NAME"
const val PATIENT_FORM_PHONE_NUMBER_TEST_TAG = "PATIENT_FORM_PHONE_NUMBER"
const val PATIENT_FORM_AGE_TEST_TAG = "PATIENT_FORM_AGE"
const val PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG = "PATIENT_FORM_DATE_OF_BIRTH"
const val PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG = "PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR"
const val PATIENT_FORM_ALTERNATIVE_ID_TEST_TAG = "PATIENT_FORM_ALTERNATIVE_ID"
const val PATIENT_FORM_STREET_ADDRESS_TEST_TAG = "PATIENT_FORM_STREET_ADDRESS"
const val PATIENT_FORM_COLONY_OR_VILLAGE_TEST_TAG = "PATIENT_FORM_COLONY_OR_VILLAGE"
const val PATIENT_FORM_ZONE_TEST_TAG = "PATIENT_FORM_ZONE"
const val PATIENT_FORM_DISTRICT_TEST_TAG = "PATIENT_FORM_DISTRICT"
const val PATIENT_FORM_STATE_TEST_TAG = "PATIENT_FORM_STATE"
const val PATIENT_FORM_VILLAGE_SUGGESTION_TEST_TAG = "PATIENT_FORM_VILLAGE_SUGGESTION"

fun patientFormGenderTestTag(gender: Gender) = "PATIENT_FORM_GENDER_${gender.javaClass.simpleName}"

private const val DATE_OF_BIRTH_AND_AGE_TRANSITION_DURATION_MILLIS = 250
private const val AGE_MAX_LENGTH = 3

enum class PatientFormField {
  FullName,
  PhoneNumber,
  ColonyOrVillage,
  District,
  State,
  Age,
  DateOfBirth
}

@Stable
class PatientFormFieldRequesters {

  private val focusRequesters = PatientFormField.entries.associateWith { FocusRequester() }
  private val fieldCoordinates = mutableMapOf<PatientFormField, LayoutCoordinates>()
  private var scrollContentCoordinates: LayoutCoordinates? = null

  fun focusRequester(field: PatientFormField): FocusRequester = focusRequesters.getValue(field)

  fun onFieldPositioned(field: PatientFormField, coordinates: LayoutCoordinates) {
    fieldCoordinates[field] = coordinates
  }

  fun onScrollContentPositioned(coordinates: LayoutCoordinates) {
    scrollContentCoordinates = coordinates
  }

  suspend fun scrollToTop(coordinates: LayoutCoordinates?, scrollState: ScrollState) {
    val scrollContent = scrollContentCoordinates

    if (scrollContent != null && coordinates != null && scrollContent.isAttached && coordinates.isAttached) {
      val top = scrollContent.localPositionOf(coordinates, Offset.Zero).y
      scrollState.animateScrollTo(top.roundToInt())
    }
  }

  suspend fun scrollToTopAndFocus(
      field: PatientFormField,
      scrollState: ScrollState,
      wasKeyboardVisible: Boolean,
      keyboardController: SoftwareKeyboardController?,
  ) {
    scrollToTop(fieldCoordinates[field], scrollState)
    focusRequester(field).requestFocus()

    if (!wasKeyboardVisible) {
      withFrameNanos { }
      keyboardController?.hide()
    }
  }
}

@Composable
fun rememberPatientFormFieldRequesters(): PatientFormFieldRequesters = remember { PatientFormFieldRequesters() }

fun Modifier.patientFormField(
    field: PatientFormField,
    requesters: PatientFormFieldRequesters,
): Modifier = this
    .onGloballyPositioned { requesters.onFieldPositioned(field, it) }
    .focusRequester(requesters.focusRequester(field))

fun Modifier.patientFormScrollContent(
    requesters: PatientFormFieldRequesters,
): Modifier = this.onGloballyPositioned { requesters.onScrollContentPositioned(it) }

@Immutable
data class GenderOption(
    val gender: Gender,
    val label: String,
)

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
        if (newValue.text.all { it in allowedPhoneNumberCharacters }) {
          onValueChange(newValue)
        }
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
fun GenderRadioGroup(
    options: List<GenderOption>,
    selectedGender: Gender?,
    onGenderChange: (Gender) -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
  ) {
    options.forEachIndexed { index, (gender, label) ->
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
              .testTag(patientFormGenderTestTag(gender)),
          verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
            modifier = Modifier.width(32.dp),
            contentAlignment = Alignment.Center
        ) {
          RadioButton(
              selected = isSelected,
              onClick = null,
              colors = RadioButtonDefaults.colors(selectedColor = colorResource(R.color.simple_light_blue_500))
          )
        }
        Text(
            text = label,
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

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun PatientFormIdentifierButton(
    text: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topPadding: Dp = dimensionResource(R.dimen.spacing_8),
) {
  CompositionLocalProvider(LocalMinimumInteractiveComponentEnforcement provides false) {
    TextButton(
        modifier = modifier
            .padding(top = topPadding)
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
}

@Composable
fun PatientFormSaveButtonFrame(
    text: String,
    isSaving: Boolean,
    onSaveClick: () -> Unit,
    buttonTestTag: String,
    progressTestTag: String,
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
            .testTag(buttonTestTag),
        onClick = {
          if (!isSaving) onSaveClick()
        }
    ) {
      if (isSaving) {
        CircularProgressIndicator(
            modifier = Modifier
                .size(dimensionResource(R.dimen.spacing_24))
                .testTag(progressTestTag),
            color = SimpleTheme.colors.material.onPrimary
        )
      } else {
        Text(text = text.uppercase())
      }
    }
  }
}

@Preview
@Composable
private fun GenderRadioGroupPreview() {
  SimpleTheme {
    GenderRadioGroup(
        options = listOf(
            GenderOption(Gender.Female, stringResource(R.string.gender_female)),
            GenderOption(Gender.Male, stringResource(R.string.gender_male)),
            GenderOption(Gender.Transgender, stringResource(R.string.gender_transgender))
        ),
        selectedGender = Gender.Male,
        onGenderChange = {}
    )
  }
}

@Preview
@Composable
private fun PatientFormSaveButtonFramePreview() {
  SimpleTheme {
    PatientFormSaveButtonFrame(
        text = stringResource(R.string.patientedit_save_patient),
        isSaving = false,
        onSaveClick = {},
        buttonTestTag = "",
        progressTestTag = ""
    )
  }
}
