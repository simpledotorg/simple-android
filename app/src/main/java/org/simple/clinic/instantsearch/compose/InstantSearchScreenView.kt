package org.simple.clinic.instantsearch.compose

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flowOf
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.instantsearch.InstantSearchResultsItemType
import org.simple.clinic.instantsearch.InstantSearchResultsItemType.AssignedFacilityHeader
import org.simple.clinic.instantsearch.InstantSearchResultsItemType.NearbyFacilitiesHeader
import org.simple.clinic.instantsearch.InstantSearchResultsItemType.SearchResult
import org.simple.clinic.patient.PatientAgeDetails
import java.time.LocalDate
import java.util.UUID

const val SEARCH_QUERY_TEST_TAG = "INSTANT_SEARCH_QUERY"
const val SEARCH_RESULTS_TEST_TAG = "INSTANT_SEARCH_RESULTS"
const val NO_SEARCH_RESULTS_TEST_TAG = "INSTANT_SEARCH_NO_RESULTS"
const val REGISTER_NEW_PATIENT_TEST_TAG = "INSTANT_SEARCH_REGISTER_NEW_PATIENT"
const val SCAN_ID_TEST_TAG = "INSTANT_SEARCH_SCAN_ID"

@Composable
fun InstantSearchScreenView(
    searchQuery: TextFieldValue,
    allowedCharacters: String,
    showProgress: Boolean,
    noPatientsInFacilityName: String?,
    showNoSearchResults: Boolean,
    showResults: Boolean,
    searchResults: LazyPagingItems<InstantSearchResultsItemType>,
    requestKeyboard: Boolean,
    ageOf: (PatientAgeDetails) -> Int,
    formatDate: (LocalDate) -> String,
    onKeyboardRequested: () -> Unit,
    onBackClick: () -> Unit,
    onSearchQueryChange: (TextFieldValue) -> Unit,
    onScanIdClick: () -> Unit,
    onSearchResultClick: (UUID) -> Unit,
    onRegisterNewPatientClick: () -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  Column(modifier = Modifier.fillMaxSize()) {
    InstantSearchAppBar(
        searchQuery = searchQuery,
        allowedCharacters = allowedCharacters,
        showProgress = showProgress,
        requestKeyboard = requestKeyboard,
        onKeyboardRequested = onKeyboardRequested,
        onBackClick = onBackClick,
        onSearchQueryChange = onSearchQueryChange,
        onSearch = { keyboardController?.hide() },
        onScanIdClick = onScanIdClick
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
    ) {
      if (noPatientsInFacilityName != null) {
        NoPatientsInFacility(facilityName = noPatientsInFacilityName)
      }

      if (showNoSearchResults) {
        Text(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = dimensionResource(R.dimen.spacing_40))
                .testTag(NO_SEARCH_RESULTS_TEST_TAG),
            text = stringResource(R.string.patientsearch_error_no_search_results),
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.h6,
            color = SimpleTheme.colors.onSurface67
        )
      }

      if (showResults) {
        SearchResultsList(
            searchResults = searchResults,
            ageOf = ageOf,
            formatDate = formatDate,
            onDragStart = { keyboardController?.hide() },
            onSearchResultClick = onSearchResultClick
        )
      }
    }

    RegisterNewPatientFrame(onClick = onRegisterNewPatientClick)
  }
}

@Composable
private fun InstantSearchAppBar(
    searchQuery: TextFieldValue,
    allowedCharacters: String,
    showProgress: Boolean,
    requestKeyboard: Boolean,
    onKeyboardRequested: () -> Unit,
    onBackClick: () -> Unit,
    onSearchQueryChange: (TextFieldValue) -> Unit,
    onSearch: () -> Unit,
    onScanIdClick: () -> Unit,
) {
  val accentColor = colorResource(org.simple.clinic.common.R.color.simple_light_blue_500)
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  var hasFocus by remember { mutableStateOf(false) }

  LaunchedEffect(requestKeyboard) {
    if (requestKeyboard) {
      focusRequester.requestFocus()
      keyboardController?.show()
      onKeyboardRequested()
    }
  }

  Surface(
      color = SimpleTheme.colors.material.surface,
      elevation = 4.dp
  ) {
    Column(modifier = Modifier.statusBarsPadding()) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .height(56.dp),
          verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
            modifier = Modifier.width(56.dp),
            contentAlignment = Alignment.Center
        ) {
          IconButton(onClick = onBackClick) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null,
                tint = SimpleTheme.colors.material.onSurface
            )
          }
        }

        BasicTextField(
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onFocusChanged { hasFocus = it.isFocused }
                .testTag(SEARCH_QUERY_TEST_TAG),
            value = searchQuery,
            onValueChange = { newValue ->
              val filteredText = newValue.text.filter { it in allowedCharacters }
              onSearchQueryChange(
                  if (filteredText == newValue.text) newValue
                  else TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
              )
            },
            singleLine = true,
            textStyle = SimpleTheme.typography.body0.copy(color = SimpleTheme.colors.material.onSurface),
            cursorBrush = SolidColor(accentColor),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            decorationBox = { innerTextField ->
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) {
                  if (searchQuery.text.isEmpty()) {
                    Text(
                        text = stringResource(R.string.instantsearch_hint),
                        style = SimpleTheme.typography.body0,
                        color = SimpleTheme.colors.onSurface67,
                        maxLines = 1
                    )
                  }
                  innerTextField()
                }

                if (hasFocus && searchQuery.text.isNotEmpty()) {
                  IconButton(onClick = { onSearchQueryChange(TextFieldValue("")) }) {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = null,
                        tint = SimpleTheme.colors.onSurface67
                    )
                  }
                }
              }
            }
        )

        IconButton(
            modifier = Modifier
                .width(56.dp)
                .testTag(SCAN_ID_TEST_TAG),
            onClick = onScanIdClick
        ) {
          Icon(
              painter = painterResource(R.drawable.ic_qr_code_scanner),
              contentDescription = null,
              tint = accentColor
          )
        }
      }

      if (showProgress) {
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = accentColor
        )
      }
    }
  }
}

@Composable
private fun NoPatientsInFacility(facilityName: String) {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .padding(
              top = dimensionResource(R.dimen.spacing_40),
              start = dimensionResource(R.dimen.spacing_32),
              end = dimensionResource(R.dimen.spacing_32)
          ),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        text = stringResource(R.string.patientsearch_error_no_patients_in_facility_heading, facilityName),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.onSurface67
    )
    Text(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_12)),
        text = stringResource(R.string.patientsearch_error_no_patients_in_facility),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.onSurface67
    )
  }
}

@Composable
private fun SearchResultsList(
    searchResults: LazyPagingItems<InstantSearchResultsItemType>,
    ageOf: (PatientAgeDetails) -> Int,
    formatDate: (LocalDate) -> String,
    onDragStart: () -> Unit,
    onSearchResultClick: (UUID) -> Unit,
) {
  val listState = rememberLazyListState()

  LaunchedEffect(listState) {
    listState.interactionSource.interactions
        .filterIsInstance<DragInteraction.Start>()
        .collect { onDragStart() }
  }

  LazyColumn(
      modifier = Modifier
          .fillMaxSize()
          .testTag(SEARCH_RESULTS_TEST_TAG),
      state = listState
  ) {
    items(
        count = searchResults.itemCount,
        key = searchResults.itemKey(::itemKey),
        contentType = searchResults.itemContentType { it::class.simpleName }
    ) { index ->
      when (val item = searchResults[index]) {
        is AssignedFacilityHeader -> SearchResultsHeader(
            text = stringResource(R.string.patientinstantsearch_assigned_facility_header, item.facilityName),
            isNearbyFacilities = false
        )
        NearbyFacilitiesHeader -> SearchResultsHeader(
            text = stringResource(R.string.patientinstantsearch_nearby_facilities_header),
            isNearbyFacilities = true
        )
        is SearchResult -> PatientSearchResultItem(
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.spacing_8),
                end = dimensionResource(R.dimen.spacing_8),
                bottom = dimensionResource(R.dimen.spacing_8)
            ),
            model = item.searchResultViewModel,
            currentFacilityId = item.currentFacilityId,
            searchQuery = item.searchQuery,
            age = ageOf(item.searchResultViewModel.ageDetails),
            dateOfBirth = item.searchResultViewModel.ageDetails
                .takeIf { it.type == PatientAgeDetails.Type.EXACT }
                ?.dateOfBirth
                ?.let(formatDate),
            onClick = onSearchResultClick
        )
        null -> Unit
      }
    }
  }
}

private fun itemKey(item: InstantSearchResultsItemType): Any = when (item) {
  is AssignedFacilityHeader -> "assigned_facility_header"
  NearbyFacilitiesHeader -> "nearby_facilities_header"
  is SearchResult -> item.searchResultViewModel.uuid
}

@Composable
private fun SearchResultsHeader(
    text: String,
    isNearbyFacilities: Boolean,
) {
  Text(
      modifier = Modifier
          .fillMaxWidth()
          .padding(
              start = dimensionResource(R.dimen.spacing_16),
              top = dimensionResource(R.dimen.spacing_16),
              end = dimensionResource(R.dimen.spacing_16),
              bottom = dimensionResource(R.dimen.spacing_12)
          ),
      text = text.uppercase(),
      style = SimpleTheme.typography.tag,
      color = if (isNearbyFacilities) {
        colorResource(org.simple.clinic.common.R.color.simple_red_500)
      } else {
        SimpleTheme.colors.onSurface67
      }
  )
}

@Composable
private fun RegisterNewPatientFrame(onClick: () -> Unit) {
  Surface(
      color = SimpleTheme.colors.material.primaryVariant,
      elevation = 20.dp
  ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(dimensionResource(R.dimen.spacing_12)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
          modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_4)),
          text = stringResource(R.string.patientsearchresults_register_patient_rationale),
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.material.onSurface
      )
      FilledButton(
          modifier = Modifier
              .fillMaxWidth()
              .testTag(REGISTER_NEW_PATIENT_TEST_TAG),
          onClick = onClick
      ) {
        Text(text = stringResource(R.string.patientsearchresults_register_patient).uppercase())
      }
    }
  }
}

@Preview
@Composable
private fun InstantSearchScreenViewPreview() {
  val facilityId = UUID.fromString("5f6a4f62-6b42-4c6a-9b44-3c3f6c1e2a10")
  val results = flowOf(PagingData.from(listOf(
      AssignedFacilityHeader(facilityName = "PHC Obvious"),
      SearchResult(
          searchResultViewModel = previewSearchResult().copy(assignedFacilityId = facilityId),
          currentFacilityId = facilityId,
          searchQuery = "Ani"
      ),
      NearbyFacilitiesHeader,
      SearchResult(
          searchResultViewModel = previewSearchResult().copy(uuid = UUID.fromString("1c2d3e4f-5a6b-4c7d-8e9f-0a1b2c3d4e55")),
          currentFacilityId = facilityId,
          searchQuery = "Ani"
      ),
  ))).collectAsLazyPagingItems()

  SimpleTheme {
    InstantSearchScreenView(
        searchQuery = TextFieldValue("Ani"),
        allowedCharacters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ 0123456789",
        showProgress = true,
        noPatientsInFacilityName = null,
        showNoSearchResults = false,
        showResults = true,
        searchResults = results,
        requestKeyboard = false,
        ageOf = { 43 },
        formatDate = { it.toString() },
        onKeyboardRequested = {},
        onBackClick = {},
        onSearchQueryChange = {},
        onScanIdClick = {},
        onSearchResultClick = {},
        onRegisterNewPatientClick = {}
    )
  }
}

@Preview
@Composable
private fun InstantSearchScreenViewNoResultsPreview() {
  val results = flowOf(PagingData.empty<InstantSearchResultsItemType>()).collectAsLazyPagingItems()

  SimpleTheme {
    InstantSearchScreenView(
        searchQuery = TextFieldValue("zzqx"),
        allowedCharacters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ 0123456789",
        showProgress = false,
        noPatientsInFacilityName = null,
        showNoSearchResults = true,
        showResults = false,
        searchResults = results,
        requestKeyboard = false,
        ageOf = { 43 },
        formatDate = { it.toString() },
        onKeyboardRequested = {},
        onBackClick = {},
        onSearchQueryChange = {},
        onScanIdClick = {},
        onSearchResultClick = {},
        onRegisterNewPatientClick = {}
    )
  }
}
