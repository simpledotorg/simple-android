package org.simple.clinic.home.overdue.search

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.home.overdue.search.OverdueAppointmentSearchListItem.OverdueAppointmentRow
import org.simple.clinic.home.overdue.search.OverdueAppointmentSearchListItem.SelectAllOverdueAppointmentButton
import org.simple.clinic.home.overdue.search.compose.CHIP_INPUT_TEXT_FIELD_TEST_TAG
import org.simple.clinic.home.overdue.search.compose.OVERDUE_SEARCH_BACK_TEST_TAG
import org.simple.clinic.home.overdue.search.compose.OVERDUE_SEARCH_NO_RESULTS_TEST_TAG
import org.simple.clinic.home.overdue.search.compose.OVERDUE_SEARCH_SELECT_ALL_TEST_TAG
import org.simple.clinic.home.overdue.search.compose.OverdueSearchScreenView
import org.simple.clinic.patient.Gender
import java.util.UUID

class OverdueSearchScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val allowedCharacters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ 0123456789"
  private val appointmentUuid = UUID.fromString("770895ad-0db8-42bf-ba3e-df78bf1b4706")
  private val patientUuid = UUID.fromString("c6c6b987-86c9-4334-aa30-06ca0f02a70e")

  private var searchInputs by mutableStateOf(emptyList<String>())
  private var searchQuery by mutableStateOf(TextFieldValue(""))

  private val clickedPatients = mutableListOf<UUID>()
  private var backClicks = 0
  private var selectAllClicks = 0
  private var clearSelectedClicks = 0
  private var downloadClicks = 0
  private var shareClicks = 0

  @Test
  fun searchingFromTheKeyboardShouldAddASearchInput() {
    setContent()

    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).performTextInput("Babri")
    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).performImeAction()

    assertThat(searchInputs).containsExactly("Babri")
  }

  @Test
  fun clickingOnASuggestionShouldAddItAsASearchInput() {
    setContent(searchSuggestions = listOf("Babri", "Ramesh"))

    composeRule.onNodeWithTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG).performTextInput("Ba")
    composeRule.onNodeWithText("Babri").performClick()

    assertThat(searchInputs).containsExactly("Babri")
    assertThat(searchQuery.text).isEmpty()
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    setContent()

    composeRule.onNodeWithTag(OVERDUE_SEARCH_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnASearchResultShouldOpenThatPatient() {
    setContent(results = listOf(searchResult()))

    composeRule.onNodeWithText("Anish Acharya", substring = true).performClick()

    assertThat(clickedPatients).containsExactly(patientUuid)
  }

  @Test
  fun clickingOnSelectAllShouldNotifyTheScreen() {
    setContent(results = listOf(SelectAllOverdueAppointmentButton, searchResult()))

    composeRule.onNodeWithTag(OVERDUE_SEARCH_SELECT_ALL_TEST_TAG).performClick()

    assertThat(selectAllClicks).isEqualTo(1)
  }

  @Test
  fun whenThereAreNoSearchResultsThenTheNoResultsMessageShouldBeShown() {
    val noResultsTitle = composeRule.activity.getString(R.string.overdue_search_no_search_results_title)
    setContent(showNoSearchResults = true, showSearchResults = false)

    composeRule.onNodeWithTag(OVERDUE_SEARCH_NO_RESULTS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(noResultsTitle).assertIsDisplayed()
  }

  @Test
  fun clickingOnTheDownloadAndShareButtonsShouldNotifyTheScreen() {
    val download = composeRule.activity.getString(R.string.overdue_download).uppercase()
    val share = composeRule.activity.getString(R.string.overdue_share).uppercase()
    setContent(results = listOf(searchResult()), showDownloadAndShareButtons = true)
    closeSoftKeyboard()

    composeRule.onNodeWithText(download).performClick()
    composeRule.onNodeWithText(share).performClick()

    assertThat(downloadClicks).isEqualTo(1)
    assertThat(shareClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnClearShouldClearTheSelectedAppointments() {
    val selectedCount = composeRule.activity.getString(R.string.selected_overdue_count, 2)
    val clear = composeRule.activity.getString(R.string.selected_overdue_clear)
    setContent(
        results = listOf(searchResult(isSelected = true)),
        showDownloadAndShareButtons = true,
        selectedOverdueAppointmentsCount = 2
    )

    closeSoftKeyboard()
    composeRule.onNodeWithText(selectedCount).assertIsDisplayed()
    composeRule.onNodeWithText(clear).performClick()

    assertThat(clearSelectedClicks).isEqualTo(1)
  }

  private fun searchResult(isSelected: Boolean = false): OverdueAppointmentSearchListItem {
    return OverdueAppointmentRow(
        appointmentUuid = appointmentUuid,
        patientUuid = patientUuid,
        name = "Anish Acharya",
        gender = Gender.Male,
        age = 44,
        phoneNumber = "9876543210",
        overdueDays = 10,
        villageName = "Babri",
        isOverdueSelectAndDownloadEnabled = true,
        isSelected = isSelected
    )
  }

  private fun setContent(
      searchSuggestions: List<String> = emptyList(),
      results: List<OverdueAppointmentSearchListItem> = emptyList(),
      showNoSearchResults: Boolean = false,
      showSearchResults: Boolean = true,
      showDownloadAndShareButtons: Boolean = false,
      selectedOverdueAppointmentsCount: Int? = null,
  ) {
    val searchResults = flowOf(PagingData.from(results))
    composeRule.setContent {
      SimpleTheme {
        OverdueSearchScreenView(
            searchInputs = searchInputs,
            searchQuery = searchQuery,
            searchSuggestions = searchSuggestions,
            allowedCharacters = allowedCharacters,
            showProgress = false,
            showNoSearchResults = showNoSearchResults,
            showSearchResults = showSearchResults,
            searchResults = searchResults.collectAsLazyPagingItems(),
            showDownloadAndShareButtons = showDownloadAndShareButtons,
            selectedOverdueAppointmentsCount = selectedOverdueAppointmentsCount,
            onBackClick = { backClicks++ },
            onSearchQueryChange = { searchQuery = it },
            onSearchInputsChange = { searchInputs = it },
            onOverduePatientClick = { clickedPatients.add(it) },
            onCallPatientClick = {},
            onAppointmentCheckboxClick = {},
            onSelectAllClick = { selectAllClicks++ },
            onClearSelectedClick = { clearSelectedClicks++ },
            onDownloadClick = { downloadClicks++ },
            onShareClick = { shareClicks++ }
        )
      }
    }
  }
}
