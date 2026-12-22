package org.simple.clinic.instantsearch

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.AnnotatedString
import androidx.core.content.ContextCompat
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.instantsearch.compose.PatientSearchResultItem
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.PatientAddress
import org.simple.clinic.patient.PatientAgeDetails
import org.simple.clinic.patient.PatientStatus
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.patient.businessid.Identifier.IdentifierType.BangladeshNationalId
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class PatientSearchResultItemTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val currentFacilityId = UUID.fromString("5f6a4f62-6b42-4c6a-9b44-3c3f6c1e2a10")
  private val otherFacilityId = UUID.fromString("7a1d3e5f-2c4b-4e6a-9f8d-1b3c5e7a9d33")

  private val searchResult = PatientSearchResultViewModel(
      uuid = UUID.fromString("0e8b4c1a-7f61-4d0f-a33e-4e0a5f0c2b11"),
      fullName = "Anish Acharya",
      gender = Gender.Male,
      ageDetails = PatientAgeDetails(
          ageValue = null,
          ageUpdatedAt = null,
          dateOfBirth = LocalDate.parse("1975-03-24")
      ),
      address = PatientAddress(
          uuid = UUID.fromString("9d2c6a1e-4b7a-4f3e-8c55-2f1e9b0d7a22"),
          streetAddress = null,
          colonyOrVillage = "Guru Gobind Singh Nagar",
          district = "Bathinda",
          zone = null,
          state = "Punjab",
          country = "India",
          createdAt = Instant.parse("2020-01-01T00:00:00Z"),
          updatedAt = Instant.parse("2020-01-01T00:00:00Z"),
          deletedAt = null
      ),
      phoneNumber = "9876543210",
      identifier = Identifier(value = "1234567890", type = BangladeshNationalId),
      assignedFacilityId = otherFacilityId,
      assignedFacilityName = "PHC Obvious",
      status = PatientStatus.Dead,
      isEligibleForReassignment = true
  )

  private val phoneLabel get() = composeRule.activity.getString(R.string.patientsearchresults_item_phone_number)
  private val birthdateLabel get() = composeRule.activity.getString(R.string.patientsearchresults_item_birthdate)
  private val identifierLabel get() = composeRule.activity.getString(R.string.identifiertype_bangladesh_national_id)
  private val reassignmentLabel get() = composeRule.activity.getString(R.string.patient_facility_reassignment)
  private val diedLabel get() = composeRule.activity.getString(R.string.patient_status_died)

  @Test
  fun allTheConditionalRowsShouldBeShownWhenTheirDataIsPresent() {
    setContent(model = searchResult, searchQuery = "4567", dateOfBirth = "24-Mar-1975")

    composeRule.onNodeWithText("Anish Acharya, M, 50", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText(phoneLabel, useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("9876543210", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText(birthdateLabel, useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("24-Mar-1975", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText(identifierLabel, useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("1234567890", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("PHC Obvious", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText(reassignmentLabel, useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText(diedLabel, useUnmergedTree = true).assertIsDisplayed()
  }

  @Test
  fun theConditionalRowsShouldBeHiddenWhenTheirDataIsMissing() {
    setContent(
        model = searchResult.copy(
            phoneNumber = null,
            assignedFacilityId = currentFacilityId,
            status = PatientStatus.Active,
            isEligibleForReassignment = false
        ),
        searchQuery = null,
        dateOfBirth = null
    )

    composeRule.onNodeWithText("Anish Acharya, M, 50", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText(phoneLabel, useUnmergedTree = true).assertDoesNotExist()
    composeRule.onNodeWithText(birthdateLabel, useUnmergedTree = true).assertDoesNotExist()
    composeRule.onNodeWithText(identifierLabel, useUnmergedTree = true).assertDoesNotExist()
    composeRule.onNodeWithText("PHC Obvious", useUnmergedTree = true).assertDoesNotExist()
    composeRule.onNodeWithText(reassignmentLabel, useUnmergedTree = true).assertDoesNotExist()
    composeRule.onNodeWithText(diedLabel, useUnmergedTree = true).assertDoesNotExist()
  }

  @Test
  fun theFacilityNameShouldNotBeShownWhenItIsBlank() {
    setContent(model = searchResult.copy(assignedFacilityName = " "), searchQuery = null, dateOfBirth = null)

    composeRule.onNodeWithText(reassignmentLabel, useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("PHC Obvious", useUnmergedTree = true).assertDoesNotExist()
  }

  @Test
  fun theMatchingPartOfTheNameShouldBeHighlighted() {
    setContent(model = searchResult, searchQuery = "acha", dateOfBirth = null)

    assertThat(highlightedText("Anish Acharya, M, 50")).isEqualTo("Acha")
  }

  @Test
  fun theMatchingPartOfThePhoneNumberShouldBeHighlighted() {
    setContent(model = searchResult, searchQuery = "6543", dateOfBirth = null)

    assertThat(highlightedText("9876543210")).isEqualTo("6543")
  }

  @Test
  fun theMatchingPartOfTheIdentifierShouldBeHighlighted() {
    setContent(model = searchResult, searchQuery = "4567", dateOfBirth = null)

    assertThat(highlightedText("1234567890")).isEqualTo("4567")
  }

  @Test
  fun nothingShouldBeHighlightedWithoutASearchQuery() {
    setContent(model = searchResult, searchQuery = null, dateOfBirth = null)

    assertThat(highlightedText("Anish Acharya, M, 50")).isNull()
    assertThat(highlightedText("9876543210")).isNull()
  }

  private fun highlightedText(text: String): String? {
    val highlightColor = Color(ContextCompat.getColor(composeRule.activity, org.simple.clinic.common.R.color.search_query_highlight))
    val annotatedString: AnnotatedString = composeRule
        .onNodeWithText(text, useUnmergedTree = true)
        .fetchSemanticsNode()
        .config[SemanticsProperties.Text]
        .single()

    return annotatedString
        .spanStyles
        .singleOrNull { it.item.background == highlightColor }
        ?.let { annotatedString.text.substring(it.start, it.end) }
  }

  private fun setContent(
      model: PatientSearchResultViewModel,
      searchQuery: String?,
      dateOfBirth: String?,
  ) {
    composeRule.setContent {
      SimpleTheme {
        PatientSearchResultItem(
            model = model,
            currentFacilityId = currentFacilityId,
            searchQuery = searchQuery,
            age = 50,
            dateOfBirth = dateOfBirth,
            onClick = {}
        )
      }
    }
  }
}
