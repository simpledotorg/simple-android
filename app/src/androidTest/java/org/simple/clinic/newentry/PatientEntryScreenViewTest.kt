package org.simple.clinic.newentry

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.newentry.compose.PATIENT_ENTRY_ADD_SHR_ID_TEST_TAG
import org.simple.clinic.newentry.compose.PATIENT_ENTRY_BACK_TEST_TAG
import org.simple.clinic.newentry.compose.PATIENT_ENTRY_CONSENT_SWITCH_TEST_TAG
import org.simple.clinic.newentry.compose.PATIENT_ENTRY_GENDER_ERROR_TEST_TAG
import org.simple.clinic.newentry.compose.PATIENT_ENTRY_IDENTIFIER_TEST_TAG
import org.simple.clinic.newentry.compose.PATIENT_ENTRY_REMOVE_SHR_ID_TEST_TAG
import org.simple.clinic.newentry.compose.PATIENT_ENTRY_SAVE_PROGRESS_TEST_TAG
import org.simple.clinic.newentry.compose.PATIENT_ENTRY_SAVE_TEST_TAG
import org.simple.clinic.newentry.compose.PatientEntryFieldLabels
import org.simple.clinic.newentry.compose.PatientEntryScreenView
import org.simple.clinic.newentry.compose.PatientEntryShrId
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.form.compose.PATIENT_FORM_AGE_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_ALTERNATIVE_ID_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_FULL_NAME_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_PHONE_NUMBER_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_STATE_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_ZONE_TEST_TAG
import org.simple.clinic.patient.form.compose.PatientFormField
import org.simple.clinic.patient.form.compose.PatientFormFieldErrors
import org.simple.clinic.patient.form.compose.PatientFormFieldVisibility
import org.simple.clinic.patient.form.compose.PatientFormTextFields
import org.simple.clinic.patient.form.compose.patientFormGenderTestTag

class PatientEntryScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theFormFieldsShouldBeShown() {
    setContent(
        textFields = PatientFormTextFields(fullName = TextFieldValue("Anish Acharya")),
        identifier = "123 4567"
    )

    composeRule.onNodeWithTag(PATIENT_FORM_FULL_NAME_TEST_TAG).assertTextContains("Anish Acharya")
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_ENTRY_IDENTIFIER_TEST_TAG).performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("123 4567").assertIsDisplayed()
  }

  @Test
  fun typingInTheFullNameFieldShouldNotifyTheChange() {
    val changes = mutableListOf<String>()
    setContent(onFullNameChange = { changes.add(it.text) })

    composeRule.onNodeWithTag(PATIENT_FORM_FULL_NAME_TEST_TAG).performTextInput("Anish")

    assertThat(changes).contains("Anish")
  }

  @Test
  fun typingInTheDateOfBirthFieldShouldFormatTheDate() {
    var dateOfBirth by mutableStateOf(TextFieldValue())
    composeRule.setContent {
      SimpleTheme {
        PatientEntryScreenViewForTest(
            textFields = PatientFormTextFields(dateOfBirth = dateOfBirth),
            onDateOfBirthChange = { dateOfBirth = it }
        )
      }
    }

    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG).performTextInput("01011990")

    assertThat(dateOfBirth.text).isEqualTo("01/01/1990")
  }

  @Test
  fun theAgeFieldShouldNotAcceptMoreThanThreeDigits() {
    var age by mutableStateOf(TextFieldValue())
    composeRule.setContent {
      SimpleTheme {
        PatientEntryScreenViewForTest(
            textFields = PatientFormTextFields(age = age),
            onAgeChange = { age = it }
        )
      }
    }

    composeRule.onNodeWithTag(PATIENT_FORM_AGE_TEST_TAG).performTextInput("12345")

    assertThat(age.text).isEqualTo("123")
  }

  @Test
  fun theValidationErrorsShouldBeShown() {
    val error = composeRule.activity.getString(R.string.patiententry_error_empty_fullname)
    setContent(
        errors = PatientFormFieldErrors(fullName = error),
        showGenderError = true
    )

    composeRule.onNodeWithText(error).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_ENTRY_GENDER_ERROR_TEST_TAG).performScrollTo().assertIsDisplayed()
  }

  @Test
  fun theSelectedGenderShouldBeMarkedAsSelectedAndClickingAnotherShouldNotifyTheChange() {
    val genderChanges = mutableListOf<Gender>()
    setContent(gender = Gender.Female, onGenderChange = { genderChanges.add(it) })

    composeRule.onNodeWithTag(patientFormGenderTestTag(Gender.Female)).performScrollTo().assertIsSelected()
    composeRule.onNodeWithTag(patientFormGenderTestTag(Gender.Male)).assertIsNotSelected()

    composeRule.onNodeWithTag(patientFormGenderTestTag(Gender.Female)).performClick()
    composeRule.onNodeWithTag(patientFormGenderTestTag(Gender.Male)).performClick()

    assertThat(genderChanges).containsExactly(Gender.Male)
  }

  @Test
  fun clickingOnTheButtonsShouldNotifyTheClicks() {
    val clicks = mutableListOf<String>()
    setContent(
        shrId = PatientEntryShrId.AddButton,
        onBackClick = { clicks.add("back") },
        onSaveClick = { clicks.add("save") },
        onAddShrIdClick = { clicks.add("add shr id") }
    )

    composeRule
        .onNodeWithContentDescription(composeRule.activity.getString(R.string.patiententry_contentdescription_up_button))
        .assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_ENTRY_BACK_TEST_TAG).performClick()
    composeRule.onNodeWithTag(PATIENT_ENTRY_SAVE_TEST_TAG).performClick()
    composeRule.onNodeWithTag(PATIENT_ENTRY_ADD_SHR_ID_TEST_TAG).performScrollTo().performClick()

    assertThat(clicks).containsExactly("back", "save", "add shr id").inOrder()
  }

  @Test
  fun aDisplayedShrIdShouldShowTheRemoveButton() {
    val removeClicks = mutableListOf<Unit>()
    setContent(
        shrId = PatientEntryShrId.Displayed(identifier = "91234567890"),
        onRemoveShrIdClick = { removeClicks.add(Unit) }
    )

    composeRule.onNodeWithText("91234567890").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_ENTRY_REMOVE_SHR_ID_TEST_TAG).performScrollTo().performClick()
    composeRule.onNodeWithTag(PATIENT_ENTRY_ADD_SHR_ID_TEST_TAG).assertDoesNotExist()

    assertThat(removeClicks).hasSize(1)
  }

  @Test
  fun pressingDoneOnTheStateFieldShouldNotifyTheImeAction() {
    var imeDoneClicks = 0
    setContent(onStateImeDone = { imeDoneClicks++ })

    composeRule.onNodeWithTag(PATIENT_FORM_STATE_TEST_TAG).performScrollTo().performImeAction()

    assertThat(imeDoneClicks).isEqualTo(1)
  }

  @Test
  fun togglingTheConsentSwitchShouldNotifyTheChange() {
    var isConsentGranted by mutableStateOf(true)
    composeRule.setContent {
      SimpleTheme {
        PatientEntryScreenViewForTest(
            isConsentGranted = isConsentGranted,
            onConsentChange = { isConsentGranted = it }
        )
      }
    }

    composeRule.onNodeWithTag(PATIENT_ENTRY_CONSENT_SWITCH_TEST_TAG).performScrollTo().assertIsOn().performClick()

    composeRule.onNodeWithTag(PATIENT_ENTRY_CONSENT_SWITCH_TEST_TAG).assertIsOff()
    assertThat(isConsentGranted).isFalse()
  }

  @Test
  fun clickingOnSaveWhileSavingShouldNotNotifyTheClick() {
    var saveClicks = 0
    setContent(isSaving = true, onSaveClick = { saveClicks++ })

    composeRule.onNodeWithTag(PATIENT_ENTRY_SAVE_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_ENTRY_SAVE_TEST_TAG).performClick()

    assertThat(saveClicks).isEqualTo(0)
  }

  @Test
  fun onlyTheAllowedGendersShouldBeShown() {
    composeRule.setContent {
      SimpleTheme {
        PatientEntryScreenViewForTest(visibility = PatientFormFieldVisibility(transgender = false))
      }
    }

    composeRule.onNodeWithTag(patientFormGenderTestTag(Gender.Female)).performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag(patientFormGenderTestTag(Gender.Male)).assertIsDisplayed()
    composeRule.onNodeWithTag(patientFormGenderTestTag(Gender.Transgender)).assertDoesNotExist()
  }

  @Test
  fun theHiddenFieldsShouldNotBeShown() {
    composeRule.setContent {
      SimpleTheme {
        PatientEntryScreenViewForTest(
            visibility = PatientFormFieldVisibility(
                phoneNumber = false,
                gender = false,
                alternativeId = false,
                zone = false
            )
        )
      }
    }

    composeRule.onNodeWithTag(PATIENT_FORM_FULL_NAME_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_FORM_PHONE_NUMBER_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_FORM_ALTERNATIVE_ID_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_FORM_ZONE_TEST_TAG).assertDoesNotExist()
    listOf(Gender.Female, Gender.Male, Gender.Transgender).forEach { gender ->
      composeRule.onNodeWithTag(patientFormGenderTestTag(gender)).assertDoesNotExist()
    }
  }

  @Test
  fun scrollingToTheFirstErrorShouldFocusTheFirstFieldWithAnErrorInFormOrder() {
    var handledCount = 0
    composeRule.setContent {
      SimpleTheme {
        PatientEntryScreenViewForTest(
            errors = PatientFormFieldErrors(
                phoneNumber = "Phone number error",
                state = "State error"
            ),
            scrollToFirstError = true,
            onScrollToFirstErrorHandled = { handledCount++ }
        )
      }
    }

    composeRule.waitUntil { handledCount == 1 }
    composeRule.onNodeWithTag(PATIENT_FORM_PHONE_NUMBER_TEST_TAG).assertIsDisplayed().assertIsFocused()
    composeRule.onNodeWithTag(PATIENT_FORM_STATE_TEST_TAG).assertIsNotFocused()
  }

  @Test
  fun scrollingToTheFirstErrorShouldScrollToAFieldBelowTheFold() {
    var handledCount = 0
    composeRule.setContent {
      SimpleTheme {
        PatientEntryScreenViewForTest(
            errors = PatientFormFieldErrors(state = "State error"),
            scrollToFirstError = true,
            onScrollToFirstErrorHandled = { handledCount++ }
        )
      }
    }

    composeRule.waitUntil { handledCount == 1 }
    composeRule.onNodeWithTag(PATIENT_FORM_STATE_TEST_TAG).assertIsDisplayed().assertIsFocused()
  }

  @Test
  fun theKeyboardFieldShouldBeFocusedWhenItIsVisible() {
    var handledCount = 0
    composeRule.setContent {
      SimpleTheme {
        PatientEntryScreenViewForTest(
            fieldToShowKeyboardFor = PatientFormField.FullName,
            onKeyboardShownForField = { handledCount++ }
        )
      }
    }

    composeRule.waitUntil { handledCount == 1 }
    composeRule.onNodeWithTag(PATIENT_FORM_FULL_NAME_TEST_TAG).assertIsFocused()
  }

  private fun setContent(
      textFields: PatientFormTextFields = PatientFormTextFields(),
      errors: PatientFormFieldErrors = PatientFormFieldErrors(),
      gender: Gender? = null,
      showGenderError: Boolean = false,
      identifier: String? = null,
      shrId: PatientEntryShrId = PatientEntryShrId.Hidden,
      isSaving: Boolean = false,
      onBackClick: () -> Unit = {},
      onSaveClick: () -> Unit = {},
      onFullNameChange: (TextFieldValue) -> Unit = {},
      onStateImeDone: () -> Unit = {},
      onGenderChange: (Gender) -> Unit = {},
      onAddShrIdClick: () -> Unit = {},
      onRemoveShrIdClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        PatientEntryScreenViewForTest(
            textFields = textFields,
            errors = errors,
            gender = gender,
            showGenderError = showGenderError,
            identifier = identifier,
            shrId = shrId,
            isSaving = isSaving,
            onBackClick = onBackClick,
            onSaveClick = onSaveClick,
            onFullNameChange = onFullNameChange,
            onStateImeDone = onStateImeDone,
            onGenderChange = onGenderChange,
            onAddShrIdClick = onAddShrIdClick,
            onRemoveShrIdClick = onRemoveShrIdClick
        )
      }
    }
  }

  @Composable
  private fun PatientEntryScreenViewForTest(
      textFields: PatientFormTextFields = PatientFormTextFields(),
      errors: PatientFormFieldErrors = PatientFormFieldErrors(),
      gender: Gender? = null,
      showGenderError: Boolean = false,
      identifier: String? = null,
      shrId: PatientEntryShrId = PatientEntryShrId.Hidden,
      isConsentGranted: Boolean = true,
      isSaving: Boolean = false,
      onBackClick: () -> Unit = {},
      onSaveClick: () -> Unit = {},
      onFullNameChange: (TextFieldValue) -> Unit = {},
      onAgeChange: (TextFieldValue) -> Unit = {},
      onDateOfBirthChange: (TextFieldValue) -> Unit = {},
      onStateImeDone: () -> Unit = {},
      onGenderChange: (Gender) -> Unit = {},
      onConsentChange: (Boolean) -> Unit = {},
      onAddShrIdClick: () -> Unit = {},
      onRemoveShrIdClick: () -> Unit = {},
      visibility: PatientFormFieldVisibility = PatientFormFieldVisibility(zone = true),
      scrollToFirstError: Boolean = false,
      onScrollToFirstErrorHandled: () -> Unit = {},
      fieldToShowKeyboardFor: PatientFormField? = null,
      onKeyboardShownForField: () -> Unit = {}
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
        isConsentGranted = isConsentGranted,
        consentLabel = R.string.patiententry_consent_sms_reminders,
        isSaving = isSaving,
        scrollToFirstError = scrollToFirstError,
        onScrollToFirstErrorHandled = onScrollToFirstErrorHandled,
        scrollToDateOfBirthAndAge = false,
        onScrollToDateOfBirthAndAgeHandled = {},
        fieldToShowKeyboardFor = fieldToShowKeyboardFor,
        onKeyboardShownForField = onKeyboardShownForField,
        onBackClick = onBackClick,
        onSaveClick = onSaveClick,
        onFullNameChange = onFullNameChange,
        onPhoneNumberChange = {},
        onAgeChange = onAgeChange,
        onDateOfBirthChange = onDateOfBirthChange,
        onDateOfBirthFocusChange = {},
        onAlternativeIdChange = {},
        onStreetAddressChange = {},
        onColonyOrVillageChange = {},
        onZoneChange = {},
        onDistrictChange = {},
        onStateChange = {},
        onStateImeDone = onStateImeDone,
        onGenderChange = onGenderChange,
        onConsentChange = onConsentChange,
        onAddShrIdClick = onAddShrIdClick,
        onRemoveShrIdClick = onRemoveShrIdClick
    )
  }
}
