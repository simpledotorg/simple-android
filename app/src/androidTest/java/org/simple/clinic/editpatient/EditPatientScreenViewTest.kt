package org.simple.clinic.editpatient

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.editpatient.compose.EDIT_PATIENT_ADD_BP_PASSPORT_TEST_TAG
import org.simple.clinic.editpatient.compose.EDIT_PATIENT_ADD_SHR_ID_TEST_TAG
import org.simple.clinic.editpatient.compose.EDIT_PATIENT_BACK_TEST_TAG
import org.simple.clinic.editpatient.compose.EDIT_PATIENT_DELETE_TEST_TAG
import org.simple.clinic.editpatient.compose.EDIT_PATIENT_REMOVE_SHR_ID_TEST_TAG
import org.simple.clinic.editpatient.compose.EDIT_PATIENT_SAVE_PROGRESS_TEST_TAG
import org.simple.clinic.editpatient.compose.EDIT_PATIENT_SAVE_TEST_TAG
import org.simple.clinic.editpatient.compose.EditPatientBpPassport
import org.simple.clinic.editpatient.compose.EditPatientFieldLabels
import org.simple.clinic.editpatient.compose.EditPatientScreenView
import org.simple.clinic.editpatient.compose.EditPatientShrId
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.form.compose.PATIENT_FORM_AGE_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_DISTRICT_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_FULL_NAME_TEST_TAG
import org.simple.clinic.patient.form.compose.PATIENT_FORM_ZONE_TEST_TAG
import org.simple.clinic.patient.form.compose.PatientFormFieldErrors
import org.simple.clinic.patient.form.compose.PatientFormFieldVisibility
import org.simple.clinic.patient.form.compose.PatientFormTextFields
import org.simple.clinic.patient.form.compose.patientFormGenderTestTag

class EditPatientScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theFormFieldsShouldBeShown() {
    setContent(textFields = PatientFormTextFields(fullName = TextFieldValue("Anish Acharya")))

    composeRule.onNodeWithTag(PATIENT_FORM_FULL_NAME_TEST_TAG).assertTextContains("Anish Acharya")
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_FORM_ZONE_TEST_TAG).assertDoesNotExist()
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
        EditPatientScreenViewForTest(
            textFields = PatientFormTextFields(dateOfBirth = dateOfBirth),
            onDateOfBirthChange = { dateOfBirth = it }
        )
      }
    }

    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG).performTextInput("01011990")

    assertThat(dateOfBirth.text).isEqualTo("01/01/1990")
  }

  @Test
  fun theValidationErrorsShouldBeShown() {
    val error = composeRule.activity.getString(R.string.patientedit_error_empty_fullname)
    setContent(errors = PatientFormFieldErrors(fullName = error))

    composeRule.onNodeWithText(error).assertIsDisplayed()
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
        shrId = EditPatientShrId.AddButton,
        onBackClick = { clicks.add("back") },
        onSaveClick = { clicks.add("save") },
        onDeleteClick = { clicks.add("delete") },
        onAddBpPassportClick = { clicks.add("add bp passport") },
        onAddShrIdClick = { clicks.add("add shr id") }
    )

    composeRule.onNodeWithTag(EDIT_PATIENT_BACK_TEST_TAG).performClick()
    composeRule.onNodeWithTag(EDIT_PATIENT_SAVE_TEST_TAG).performClick()
    composeRule.onNodeWithTag(EDIT_PATIENT_ADD_BP_PASSPORT_TEST_TAG).performScrollTo().performClick()
    composeRule.onNodeWithTag(EDIT_PATIENT_ADD_SHR_ID_TEST_TAG).performScrollTo().performClick()
    composeRule.onNodeWithTag(EDIT_PATIENT_DELETE_TEST_TAG).performScrollTo().performClick()

    assertThat(clicks).containsExactly("back", "save", "add bp passport", "add shr id", "delete").inOrder()
  }

  @Test
  fun aDisplayedShrIdShouldShowTheRemoveButton() {
    val removeClicks = mutableListOf<Unit>()
    setContent(
        shrId = EditPatientShrId.Displayed(label = "Health ID", identifier = "91234567890", isHighlighted = true),
        onRemoveShrIdClick = { removeClicks.add(Unit) }
    )

    composeRule.onNodeWithText("91234567890").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag(EDIT_PATIENT_REMOVE_SHR_ID_TEST_TAG).performScrollTo().performClick()
    composeRule.onNodeWithTag(EDIT_PATIENT_ADD_SHR_ID_TEST_TAG).assertDoesNotExist()

    assertThat(removeClicks).hasSize(1)
  }

  @Test
  fun bpPassportsShouldBeShown() {
    setContent(bpPassports = listOf(EditPatientBpPassport(identifier = "123 4567", isHighlighted = false)))

    composeRule.onNodeWithText("123 4567").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun clickingOnSaveWhileSavingShouldNotNotifyTheClick() {
    var saveClicks = 0
    setContent(isSaving = true, onSaveClick = { saveClicks++ })

    composeRule.onNodeWithTag(EDIT_PATIENT_SAVE_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(EDIT_PATIENT_SAVE_TEST_TAG).performClick()

    assertThat(saveClicks).isEqualTo(0)
  }

  @Test
  fun theAgeFieldShouldNotAcceptMoreThanThreeDigits() {
    var age by mutableStateOf(TextFieldValue())
    composeRule.setContent {
      SimpleTheme {
        EditPatientScreenViewForTest(
            textFields = PatientFormTextFields(age = age),
            onAgeChange = { age = it }
        )
      }
    }

    composeRule.onNodeWithTag(PATIENT_FORM_AGE_TEST_TAG).performTextInput("12345")

    assertThat(age.text).isEqualTo("123")
  }

  @Test
  fun scrollingToTheFirstErrorShouldFocusTheFirstFieldWithAnErrorInFormOrder() {
    var handledCount = 0
    composeRule.setContent {
      SimpleTheme {
        EditPatientScreenViewForTest(
            errors = PatientFormFieldErrors(
                district = "District error",
                dateOfBirth = "Date of birth error"
            ),
            scrollToFirstError = true,
            onScrollToFirstErrorHandled = { handledCount++ }
        )
      }
    }

    composeRule.waitUntil { handledCount == 1 }
    composeRule.onNodeWithTag(PATIENT_FORM_DISTRICT_TEST_TAG).assertIsDisplayed().assertIsFocused()
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG).assertIsNotFocused()
  }

  private fun setContent(
      textFields: PatientFormTextFields = PatientFormTextFields(),
      errors: PatientFormFieldErrors = PatientFormFieldErrors(),
      gender: Gender? = null,
      bpPassports: List<EditPatientBpPassport> = emptyList(),
      shrId: EditPatientShrId = EditPatientShrId.Hidden,
      isSaving: Boolean = false,
      onBackClick: () -> Unit = {},
      onSaveClick: () -> Unit = {},
      onDeleteClick: () -> Unit = {},
      onFullNameChange: (TextFieldValue) -> Unit = {},
      onGenderChange: (Gender) -> Unit = {},
      onAddBpPassportClick: () -> Unit = {},
      onAddShrIdClick: () -> Unit = {},
      onRemoveShrIdClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        EditPatientScreenViewForTest(
            textFields = textFields,
            errors = errors,
            gender = gender,
            bpPassports = bpPassports,
            shrId = shrId,
            isSaving = isSaving,
            onBackClick = onBackClick,
            onSaveClick = onSaveClick,
            onDeleteClick = onDeleteClick,
            onFullNameChange = onFullNameChange,
            onGenderChange = onGenderChange,
            onAddBpPassportClick = onAddBpPassportClick,
            onAddShrIdClick = onAddShrIdClick,
            onRemoveShrIdClick = onRemoveShrIdClick
        )
      }
    }
  }

  @Composable
  private fun EditPatientScreenViewForTest(
      textFields: PatientFormTextFields = PatientFormTextFields(),
      errors: PatientFormFieldErrors = PatientFormFieldErrors(),
      gender: Gender? = null,
      bpPassports: List<EditPatientBpPassport> = emptyList(),
      shrId: EditPatientShrId = EditPatientShrId.Hidden,
      isSaving: Boolean = false,
      onBackClick: () -> Unit = {},
      onSaveClick: () -> Unit = {},
      onDeleteClick: () -> Unit = {},
      onFullNameChange: (TextFieldValue) -> Unit = {},
      onDateOfBirthChange: (TextFieldValue) -> Unit = {},
      onGenderChange: (Gender) -> Unit = {},
      onAddBpPassportClick: () -> Unit = {},
      onAddShrIdClick: () -> Unit = {},
      onRemoveShrIdClick: () -> Unit = {},
      onAgeChange: (TextFieldValue) -> Unit = {},
      scrollToFirstError: Boolean = false,
      onScrollToFirstErrorHandled: () -> Unit = {}
  ) {
    EditPatientScreenView(
        textFields = textFields,
        errors = errors,
        visibility = PatientFormFieldVisibility(),
        labels = EditPatientFieldLabels(),
        gender = gender,
        bpPassports = bpPassports,
        shrId = shrId,
        villageSuggestions = emptyList(),
        isSaving = isSaving,
        scrollToFirstError = scrollToFirstError,
        onScrollToFirstErrorHandled = onScrollToFirstErrorHandled,
        onBackClick = onBackClick,
        onSaveClick = onSaveClick,
        onDeleteClick = onDeleteClick,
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
        onGenderChange = onGenderChange,
        onAddBpPassportClick = onAddBpPassportClick,
        onAddShrIdClick = onAddShrIdClick,
        onRemoveShrIdClick = onRemoveShrIdClick
    )
  }
}
