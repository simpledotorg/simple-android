package org.simple.clinic.instantsearch

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.TestData
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.instantsearch.compose.InstantSearchScreenView
import org.simple.clinic.instantsearch.compose.NO_SEARCH_RESULTS_TEST_TAG
import org.simple.clinic.instantsearch.compose.REGISTER_NEW_PATIENT_TEST_TAG
import org.simple.clinic.instantsearch.compose.SCAN_ID_TEST_TAG
import org.simple.clinic.instantsearch.compose.SEARCH_QUERY_TEST_TAG
import java.util.UUID

class InstantSearchScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val facilityId = UUID.fromString("5f6a4f62-6b42-4c6a-9b44-3c3f6c1e2a10")
  private val allowedCharacters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ 0123456789"

  @Test
  fun typingInTheSearchFieldShouldUpdateTheSearchQuery() {
    var searchQuery by mutableStateOf(TextFieldValue(""))
    setContent(
        searchQuery = { searchQuery },
        onSearchQueryChange = { searchQuery = it }
    )

    composeRule.onNodeWithTag(SEARCH_QUERY_TEST_TAG).performTextInput("Ashok 12")

    assertThat(searchQuery.text).isEqualTo("Ashok 12")
  }

  @Test
  fun charactersThatAreNotAllowedShouldBeDroppedFromTheSearchQuery() {
    var searchQuery by mutableStateOf(TextFieldValue(""))
    setContent(
        searchQuery = { searchQuery },
        onSearchQueryChange = { searchQuery = it }
    )

    composeRule.onNodeWithTag(SEARCH_QUERY_TEST_TAG).performTextInput("Ash-ok!")

    assertThat(searchQuery.text).isEqualTo("Ashok")
  }

  @Test
  fun clickingOnASearchResultShouldOpenThatPatient() {
    val patientUuid = UUID.fromString("0e8b4c1a-7f61-4d0f-a33e-4e0a5f0c2b11")
    var clickedPatientUuid: UUID? = null
    setContent(
        results = listOf(searchResult(patientUuid = patientUuid, fullName = "Ashok Kumar")),
        onSearchResultClick = { clickedPatientUuid = it }
    )

    composeRule.onNodeWithText("Ashok Kumar", substring = true).performClick()

    assertThat(clickedPatientUuid).isEqualTo(patientUuid)
  }

  @Test
  fun clickingOnRegisterNewPatientShouldNotifyTheScreen() {
    var registerNewPatientClicks = 0
    setContent(onRegisterNewPatientClick = { registerNewPatientClicks++ })

    composeRule.onNodeWithTag(REGISTER_NEW_PATIENT_TEST_TAG).performClick()

    assertThat(registerNewPatientClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnScanIdShouldNotifyTheScreen() {
    var scanIdClicks = 0
    setContent(onScanIdClick = { scanIdClicks++ })

    composeRule.onNodeWithTag(SCAN_ID_TEST_TAG).performClick()

    assertThat(scanIdClicks).isEqualTo(1)
  }

  @Test
  fun whenThereAreNoSearchResultsThenShowTheNoResultsMessage() {
    val noResultsText = composeRule.activity.getString(R.string.patientsearch_error_no_search_results)

    setContent(showNoSearchResults = true, showResults = false)

    composeRule.onNodeWithTag(NO_SEARCH_RESULTS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(noResultsText).assertIsDisplayed()
  }

  @Test
  fun whenThereAreNoPatientsInTheFacilityThenShowTheEmptyFacilityMessage() {
    val heading = composeRule.activity.getString(R.string.patientsearch_error_no_patients_in_facility_heading, "PHC Obvious")
    val message = composeRule.activity.getString(R.string.patientsearch_error_no_patients_in_facility)

    setContent(noPatientsInFacilityName = "PHC Obvious", showResults = false)

    composeRule.onNodeWithText(heading).assertIsDisplayed()
    composeRule.onNodeWithText(message).assertIsDisplayed()
  }

  @Test
  fun whenThereArePatientsInTheFacilityThenTheEmptyFacilityMessageShouldNotBeShown() {
    val message = composeRule.activity.getString(R.string.patientsearch_error_no_patients_in_facility)

    setContent(noPatientsInFacilityName = null)

    composeRule.onNodeWithText(message).assertDoesNotExist()
  }

  @Test
  fun theProgressShouldBeShownWhileSearching() {
    setContent(showProgress = true)

    composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
  }

  @Test
  fun theProgressShouldNotBeShownWhenNotSearching() {
    setContent(showProgress = false)

    composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(0)
  }

  private fun searchResult(patientUuid: UUID, fullName: String): InstantSearchResultsItemType {
    return InstantSearchResultsItemType.SearchResult.forSearchResult(
        searchResult = TestData.patientSearchResult(
            uuid = patientUuid,
            fullName = fullName,
            assignedFacilityId = facilityId
        ),
        currentFacilityId = facilityId,
        searchQuery = null,
        isPatientReassignmentFeatureEnabled = false
    )
  }

  private fun setContent(
      searchQuery: () -> TextFieldValue = { TextFieldValue("") },
      results: List<InstantSearchResultsItemType> = emptyList(),
      showNoSearchResults: Boolean = false,
      showResults: Boolean = true,
      showProgress: Boolean = false,
      noPatientsInFacilityName: String? = null,
      onSearchQueryChange: (TextFieldValue) -> Unit = {},
      onScanIdClick: () -> Unit = {},
      onSearchResultClick: (UUID) -> Unit = {},
      onRegisterNewPatientClick: () -> Unit = {},
  ) {
    val searchResults = flowOf(PagingData.from(results))
    composeRule.setContent {
      SimpleTheme {
        InstantSearchScreenView(
            searchQuery = searchQuery(),
            allowedCharacters = allowedCharacters,
            showProgress = showProgress,
            noPatientsInFacilityName = noPatientsInFacilityName,
            showNoSearchResults = showNoSearchResults,
            showResults = showResults,
            searchResults = searchResults.collectAsLazyPagingItems(),
            requestKeyboard = false,
            ageOf = { 45 },
            formatDate = { it.toString() },
            onKeyboardRequested = {},
            onBackClick = {},
            onSearchQueryChange = onSearchQueryChange,
            onScanIdClick = onScanIdClick,
            onSearchResultClick = onSearchResultClick,
            onRegisterNewPatientClick = onRegisterNewPatientClick
        )
      }
    }
  }
}
