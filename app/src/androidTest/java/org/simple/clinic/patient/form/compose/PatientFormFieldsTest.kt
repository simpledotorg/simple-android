package org.simple.clinic.patient.form.compose

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.newentry.compose.PatientEntryFieldLabels

class PatientFormFieldsTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val villages = listOf("Ram Nagar", "Rampur", "Bathinda", "Shri Ramgarh")

  @Test
  fun villageSuggestionsShouldNotBeShownForLessThanTwoCharacters() {
    setAddressFields(villageSuggestions = villages)

    composeRule.onNodeWithTag(PATIENT_FORM_COLONY_OR_VILLAGE_TEST_TAG).performTextInput("R")

    composeRule.onAllNodesWithTag(PATIENT_FORM_VILLAGE_SUGGESTION_TEST_TAG).assertCountEquals(0)
  }

  @Test
  fun villageSuggestionsShouldBeFilteredByTheStartOfAnyWord() {
    setAddressFields(villageSuggestions = villages)

    composeRule.onNodeWithTag(PATIENT_FORM_COLONY_OR_VILLAGE_TEST_TAG).performTextInput("ra")

    composeRule.onAllNodesWithTag(PATIENT_FORM_VILLAGE_SUGGESTION_TEST_TAG).assertCountEquals(3)
    composeRule.onNodeWithText("Ram Nagar").assertIsDisplayed()
    composeRule.onNodeWithText("Rampur").assertIsDisplayed()
    composeRule.onNodeWithText("Shri Ramgarh").assertIsDisplayed()
    composeRule.onNodeWithText("Bathinda").assertDoesNotExist()
  }

  @Test
  fun pickingAVillageSuggestionShouldSetTheTextAndCloseTheSuggestions() {
    var colonyOrVillage by mutableStateOf(TextFieldValue())
    composeRule.setContent {
      SimpleTheme {
        AddressFields(
            textFields = PatientFormTextFields(colonyOrVillage = colonyOrVillage),
            villageSuggestions = villages,
            onColonyOrVillageChange = { colonyOrVillage = it }
        )
      }
    }

    composeRule.onNodeWithTag(PATIENT_FORM_COLONY_OR_VILLAGE_TEST_TAG).performTextInput("Ramp")
    composeRule.onNodeWithText("Rampur").performClick()

    assertThat(colonyOrVillage.text).isEqualTo("Rampur")
    composeRule.onAllNodesWithTag(PATIENT_FORM_VILLAGE_SUGGESTION_TEST_TAG).assertCountEquals(0)
  }

  @Test
  fun onlyTheVisibleAddressFieldsShouldBeShown() {
    setAddressFields(
        visibility = PatientFormFieldVisibility(
            alternativeId = false,
            streetAddress = false,
            zone = true,
            district = true,
            state = false
        )
    )

    composeRule.onNodeWithTag(PATIENT_FORM_ALTERNATIVE_ID_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_FORM_STREET_ADDRESS_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_FORM_COLONY_OR_VILLAGE_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_FORM_ZONE_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_FORM_DISTRICT_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_FORM_STATE_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun hidingTheDistrictAndStateShouldHideBothFields() {
    setAddressFields(visibility = PatientFormFieldVisibility(district = false, state = false))

    composeRule.onNodeWithTag(PATIENT_FORM_DISTRICT_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_FORM_STATE_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_FORM_ZONE_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theCountrySpecificAddressLabelsShouldBeShown() {
    setAddressFields(
        labels = PatientEntryFieldLabels().copy(
            alternativeId = R.string.patiententry_ethiopia_medical_record_number,
            streetAddress = R.string.patiententry_street_house_road_number,
            colonyOrVillage = R.string.patiententry_kebele,
            district = R.string.patiententry_woreda,
            state = R.string.patiententry_region
        )
    )

    listOf(
        R.string.patiententry_ethiopia_medical_record_number,
        R.string.patiententry_street_house_road_number,
        R.string.patiententry_kebele,
        R.string.patiententry_woreda,
        R.string.patiententry_region
    ).forEach { label ->
      composeRule.onNodeWithText(composeRule.activity.getString(label)).assertExists()
    }
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.patiententry_village_colony_ward)).assertDoesNotExist()
  }

  @Test
  fun thePhoneNumberFieldShouldRejectNonLatinDigitsAndLetters() {
    var phoneNumber by mutableStateOf(TextFieldValue())
    composeRule.setContent {
      SimpleTheme {
        PatientFormPhoneNumberField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = "Phone number",
            error = null,
            requesters = rememberPatientFormFieldRequesters()
        )
      }
    }

    composeRule.onNodeWithTag(PATIENT_FORM_PHONE_NUMBER_TEST_TAG).performTextInput("98765")
    composeRule.onNodeWithTag(PATIENT_FORM_PHONE_NUMBER_TEST_TAG).performTextInput("१२")
    composeRule.onNodeWithTag(PATIENT_FORM_PHONE_NUMBER_TEST_TAG).performTextInput("ab")

    assertThat(phoneNumber.text).isEqualTo("98765")
  }

  @Test
  fun theAgeFieldShouldRejectNonDigitsAndKeepAtMostThreeDigits() {
    var age by mutableStateOf(TextFieldValue())
    setDateOfBirthAndAgeRow(age = { age }, onAgeChange = { age = it })

    composeRule.onNodeWithTag(PATIENT_FORM_AGE_TEST_TAG).performTextInput("4a")
    composeRule.onNodeWithTag(PATIENT_FORM_AGE_TEST_TAG).performTextInput("45")
    composeRule.onNodeWithTag(PATIENT_FORM_AGE_TEST_TAG).performTextInput("67")

    assertThat(age.text).isEqualTo("456")
  }

  @Test
  fun typingInTheDateOfBirthFieldShouldFormatTheDate() {
    var dateOfBirth by mutableStateOf(TextFieldValue())
    setDateOfBirthAndAgeRow(dateOfBirth = { dateOfBirth }, onDateOfBirthChange = { dateOfBirth = it })

    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG).performTextInput("190")
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG).performTextInput("219901")

    assertThat(dateOfBirth.text).isEqualTo("19/02/1990")
  }

  @Test
  fun onlyTheAgeFieldShouldBeShownWhenTheDateOfBirthIsHidden() {
    setDateOfBirthAndAgeRow(showAge = true, showDateOfBirth = false, showSeparator = false)

    composeRule.onNodeWithTag(PATIENT_FORM_AGE_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun onlyTheDateOfBirthFieldShouldBeShownWhenTheAgeIsHidden() {
    setDateOfBirthAndAgeRow(showAge = false, showDateOfBirth = true, showSeparator = false)

    composeRule.onNodeWithTag(PATIENT_FORM_AGE_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun bothFieldsAndTheSeparatorShouldBeShownWhenBothAreVisible() {
    setDateOfBirthAndAgeRow(showAge = true, showDateOfBirth = true, showSeparator = true)

    composeRule.onNodeWithTag(PATIENT_FORM_AGE_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(PATIENT_FORM_DATE_OF_BIRTH_AND_AGE_SEPARATOR_TEST_TAG).assertIsDisplayed()
  }

  private fun setAddressFields(
      visibility: PatientFormFieldVisibility = PatientFormFieldVisibility(),
      labels: PatientFormFieldLabels = PatientEntryFieldLabels(),
      villageSuggestions: List<String> = emptyList(),
  ) {
    var textFields by mutableStateOf(PatientFormTextFields())
    composeRule.setContent {
      SimpleTheme {
        AddressFields(
            textFields = textFields,
            visibility = visibility,
            labels = labels,
            villageSuggestions = villageSuggestions,
            onColonyOrVillageChange = { textFields = textFields.copy(colonyOrVillage = it) }
        )
      }
    }
  }

  @Composable
  private fun AddressFields(
      textFields: PatientFormTextFields,
      visibility: PatientFormFieldVisibility = PatientFormFieldVisibility(),
      labels: PatientFormFieldLabels = PatientEntryFieldLabels(),
      villageSuggestions: List<String> = emptyList(),
      onColonyOrVillageChange: (TextFieldValue) -> Unit = {},
  ) {
    Column {
      PatientFormAddressFields(
          textFields = textFields,
          errors = PatientFormFieldErrors(),
          visibility = visibility,
          labels = labels,
          villageSuggestions = villageSuggestions,
          requesters = rememberPatientFormFieldRequesters(),
          onAlternativeIdChange = {},
          onStreetAddressChange = {},
          onColonyOrVillageChange = onColonyOrVillageChange,
          onZoneChange = {},
          onDistrictChange = {},
          onStateChange = {}
      )
    }
  }

  private fun setDateOfBirthAndAgeRow(
      age: () -> TextFieldValue = { TextFieldValue() },
      dateOfBirth: () -> TextFieldValue = { TextFieldValue() },
      showAge: Boolean = true,
      showDateOfBirth: Boolean = true,
      showSeparator: Boolean = true,
      onAgeChange: (TextFieldValue) -> Unit = {},
      onDateOfBirthChange: (TextFieldValue) -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        DateOfBirthAndAgeRow(
            age = age(),
            dateOfBirth = dateOfBirth(),
            ageError = null,
            dateOfBirthError = null,
            ageLabel = "Age",
            dateOfBirthLabel = "DD/MM/YYYY",
            separatorText = "or",
            separatorTextStyle = TextStyle.Default,
            showAge = showAge,
            showDateOfBirth = showDateOfBirth,
            showSeparator = showSeparator,
            requesters = rememberPatientFormFieldRequesters(),
            onAgeChange = onAgeChange,
            onDateOfBirthChange = onDateOfBirthChange,
            onDateOfBirthFocusChange = {}
        )
      }
    }
  }
}
