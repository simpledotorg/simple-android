package org.simple.clinic.drugs.search

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.TestData
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.drugs.search.compose.DRUG_SEARCH_BACK_TEST_TAG
import org.simple.clinic.drugs.search.compose.DRUG_SEARCH_NEW_CUSTOM_DRUG_TEST_TAG
import org.simple.clinic.drugs.search.compose.DRUG_SEARCH_PROGRESS_TEST_TAG
import org.simple.clinic.drugs.search.compose.DRUG_SEARCH_QUERY_TEST_TAG
import org.simple.clinic.drugs.search.compose.DRUG_SEARCH_RESULTS_TEST_TAG
import org.simple.clinic.drugs.search.compose.DrugsSearchScreenView
import org.simple.clinic.drugs.search.compose.drugSearchResultTestTag
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import java.util.UUID

class DrugsSearchScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val drugFrequencyToLabelMap = mapOf(
      null to DrugFrequencyLabel(label = "None"),
      DrugFrequency.OD to DrugFrequencyLabel(label = "OD"),
      DrugFrequency.BD to DrugFrequencyLabel(label = "BD"),
      DrugFrequency.TDS to DrugFrequencyLabel(label = "TDS"),
      DrugFrequency.QDS to DrugFrequencyLabel(label = "QDS")
  )

  private val amlodipine = TestData.drug(
      id = UUID.fromString("6fecac0f-fe87-4283-b6d9-7a69be1de5af"),
      name = "Amlodipine",
      dosage = "10 mg",
      frequency = DrugFrequency.OD
  )

  @Test
  fun typingInTheSearchFieldShouldUpdateTheSearchQuery() {
    var searchQuery by mutableStateOf(TextFieldValue(""))
    setContent(
        searchQuery = { searchQuery },
        onSearchQueryChange = { searchQuery = it }
    )

    composeRule.onNodeWithTag(DRUG_SEARCH_QUERY_TEST_TAG).performTextInput("Amlo")

    assertThat(searchQuery.text).isEqualTo("Amlo")
  }

  @Test
  fun drugSearchResultsShouldShowTheDrugNameDosageAndFrequency() {
    setContent(drugs = listOf(amlodipine))

    composeRule.onNodeWithTag(drugSearchResultTestTag(amlodipine.id)).assertTextEquals("Amlodipine, 10 mg, OD")
  }

  @Test
  fun clickingOnADrugShouldOpenTheCustomDrugEntrySheet() {
    var clickedDrug: Drug? = null
    setContent(drugs = listOf(amlodipine), onDrugClick = { clickedDrug = it })

    composeRule.onNodeWithTag(drugSearchResultTestTag(amlodipine.id)).performClick()

    assertThat(clickedDrug).isEqualTo(amlodipine)
  }

  @Test
  fun clickingOnTheNewCustomDrugShouldOpenTheCustomDrugEntrySheetWithTheSearchQuery() {
    var newCustomDrugName: String? = null
    setContent(
        searchQuery = { TextFieldValue("Telmisartan") },
        searchQueryForResults = "Telmisartan",
        drugs = emptyList(),
        onNewCustomDrugClick = { newCustomDrugName = it }
    )

    composeRule.onNodeWithTag(DRUG_SEARCH_NEW_CUSTOM_DRUG_TEST_TAG)
        .assertTextEquals("Telmisartan")
        .performClick()

    assertThat(newCustomDrugName).isEqualTo("Telmisartan")
  }

  @Test
  fun theResultsShouldNotBeShownWhenTheyAreHidden() {
    setContent(drugs = listOf(amlodipine), showResults = false)

    composeRule.onNodeWithTag(DRUG_SEARCH_RESULTS_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theProgressShouldBeShownWhenTheResultsAreLoading() {
    setContent(drugs = emptyList(), showProgress = true)

    composeRule.onNodeWithTag(DRUG_SEARCH_PROGRESS_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun clickingOnBackShouldGoBack() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(DRUG_SEARCH_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun newResultsShouldScrollTheListBackToTheTop() {
    val drugs = (1..30).map { index ->
      TestData.drug(
          id = UUID.fromString("00000000-0000-4000-8000-%012d".format(index)),
          name = "Drug $index",
          dosage = "5 mg",
          frequency = DrugFrequency.OD
      )
    }
    var scrollToTopRequests by mutableStateOf(0)
    setContent(drugs = drugs, scrollToTopRequests = { scrollToTopRequests })

    composeRule.onNodeWithTag(DRUG_SEARCH_RESULTS_TEST_TAG).performScrollToKey(drugs.last().id)
    composeRule.onNodeWithTag(drugSearchResultTestTag(drugs.first().id)).assertDoesNotExist()

    scrollToTopRequests = 1

    composeRule.onNodeWithTag(drugSearchResultTestTag(drugs.first().id)).assertIsDisplayed()
  }

  private fun setContent(
      searchQuery: () -> TextFieldValue = { TextFieldValue("") },
      searchQueryForResults: String = "Amlo",
      drugs: List<Drug> = emptyList(),
      showResults: Boolean = true,
      showProgress: Boolean = false,
      onBackClick: () -> Unit = {},
      onSearchQueryChange: (TextFieldValue) -> Unit = {},
      onDrugClick: (Drug) -> Unit = {},
      onNewCustomDrugClick: (String) -> Unit = {},
      scrollToTopRequests: () -> Int = { 0 },
  ) {
    val results = flowOf(DrugSearchListItem.from(
        searchResults = PagingData.from(drugs),
        searchQuery = searchQueryForResults,
        drugFrequencyToLabelMap = drugFrequencyToLabelMap
    ))

    composeRule.setContent {
      SimpleTheme {
        DrugsSearchScreenView(
            searchQuery = searchQuery(),
            showProgress = showProgress,
            showResults = showResults,
            searchResults = results.collectAsLazyPagingItems(),
            scrollToTopRequests = scrollToTopRequests(),
            requestKeyboard = false,
            onKeyboardRequested = {},
            onBackClick = onBackClick,
            onSearchQueryChange = onSearchQueryChange,
            onDrugClick = onDrugClick,
            onNewCustomDrugClick = onNewCustomDrugClick
        )
      }
    }
  }
}
