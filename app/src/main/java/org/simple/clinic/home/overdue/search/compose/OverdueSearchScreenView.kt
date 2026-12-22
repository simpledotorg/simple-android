package org.simple.clinic.home.overdue.search.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flowOf
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.home.overdue.compose.OverduePatientListItemRightButton
import org.simple.clinic.home.overdue.compose.OverduePatientListLeftIcon
import org.simple.clinic.home.overdue.compose.OverdueScreenBottomActionView
import org.simple.clinic.home.overdue.search.OverdueAppointmentSearchListItem
import org.simple.clinic.home.overdue.search.OverdueAppointmentSearchListItem.OverdueAppointmentRow
import org.simple.clinic.home.overdue.search.OverdueAppointmentSearchListItem.SelectAllOverdueAppointmentButton
import org.simple.clinic.patient.Gender
import java.util.UUID
import org.simple.clinic.common.ui.components.TextButton

const val OVERDUE_SEARCH_RESULTS_TEST_TAG = "OVERDUE_SEARCH_RESULTS"
const val OVERDUE_SEARCH_NO_RESULTS_TEST_TAG = "OVERDUE_SEARCH_NO_RESULTS"
const val OVERDUE_SEARCH_SELECT_ALL_TEST_TAG = "OVERDUE_SEARCH_SELECT_ALL"
const val OVERDUE_SEARCH_BACK_TEST_TAG = "OVERDUE_SEARCH_BACK"

private const val SELECT_ALL_BUTTON_KEY = "select_all_button"

@Composable
fun OverdueSearchScreenView(
    searchInputs: List<String>,
    searchQuery: TextFieldValue,
    searchSuggestions: List<String>,
    allowedCharacters: String,
    showProgress: Boolean,
    showNoSearchResults: Boolean,
    showSearchResults: Boolean,
    searchResults: LazyPagingItems<OverdueAppointmentSearchListItem>,
    showDownloadAndShareButtons: Boolean,
    selectedOverdueAppointmentsCount: Int?,
    onBackClick: () -> Unit,
    onSearchQueryChange: (TextFieldValue) -> Unit,
    onSearchInputsChange: (List<String>) -> Unit,
    onOverduePatientClick: (UUID) -> Unit,
    onCallPatientClick: (UUID) -> Unit,
    onAppointmentCheckboxClick: (UUID) -> Unit,
    onSelectAllClick: () -> Unit,
    onClearSelectedClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onShareClick: () -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
    keyboardController?.show()
  }

  val filteredSuggestions = remember(searchSuggestions, searchQuery.text) {
    filterChipInputSuggestions(searchSuggestions, searchQuery.text)
  }

  Column(modifier = Modifier.fillMaxSize()) {
    OverdueSearchAppBar(
        searchInputs = searchInputs,
        searchQuery = searchQuery,
        allowedCharacters = allowedCharacters,
        showProgress = showProgress,
        focusRequester = focusRequester,
        onBackClick = onBackClick,
        onSearchQueryChange = onSearchQueryChange,
        onSearchInputsChange = onSearchInputsChange
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
    ) {
      if (showNoSearchResults) {
        NoSearchResults()
      }

      if (showSearchResults) {
        SearchResultsList(
            searchResults = searchResults,
            onDragStart = { keyboardController?.hide() },
            onOverduePatientClick = onOverduePatientClick,
            onCallPatientClick = onCallPatientClick,
            onAppointmentCheckboxClick = onAppointmentCheckboxClick,
            onSelectAllClick = onSelectAllClick
        )
      }

      if (showDownloadAndShareButtons) {
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
          OverdueScreenBottomActionView(
              showSelectedOverdueCountView = selectedOverdueAppointmentsCount != null,
              selectedOverdueCount = selectedOverdueAppointmentsCount ?: 0,
              onClearSelected = onClearSelectedClick,
              onDownload = onDownloadClick,
              onShare = onShareClick
          )
        }
      }

      if (filteredSuggestions.isNotEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
        ) {
          ChipInputSuggestions(
              suggestions = filteredSuggestions,
              onSuggestionClick = { suggestion ->
                onSearchInputsChange(searchInputs + suggestion)
                onSearchQueryChange(TextFieldValue(""))
              }
          )
        }
      }
    }
  }
}

@Composable
private fun OverdueSearchAppBar(
    searchInputs: List<String>,
    searchQuery: TextFieldValue,
    allowedCharacters: String,
    showProgress: Boolean,
    focusRequester: FocusRequester,
    onBackClick: () -> Unit,
    onSearchQueryChange: (TextFieldValue) -> Unit,
    onSearchInputsChange: (List<String>) -> Unit,
) {
  Surface(
      color = SimpleTheme.colors.material.surface,
      elevation = 4.dp
  ) {
    Column(modifier = Modifier.statusBarsPadding()) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 56.dp)
      ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
          IconButton(
              modifier = Modifier.testTag(OVERDUE_SEARCH_BACK_TEST_TAG),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null,
                tint = SimpleTheme.colors.material.onSurface
            )
          }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp)
                .padding(end = dimensionResource(R.dimen.spacing_16)),
            contentAlignment = Alignment.CenterStart
        ) {
          ChipInputAutoCompleteTextField(
              inputs = searchInputs,
              query = searchQuery,
              hint = stringResource(R.string.overdue_search_hint),
              allowedCharacters = allowedCharacters,
              onQueryChange = onSearchQueryChange,
              onInputsChange = onSearchInputsChange,
              focusRequester = focusRequester
          )
        }
      }

      if (showProgress) {
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = colorResource(org.simple.clinic.common.R.color.simple_light_blue_500)
        )
      }
    }
  }
}

@Composable
private fun NoSearchResults() {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .padding(
              top = dimensionResource(R.dimen.spacing_64),
              start = dimensionResource(R.dimen.spacing_32),
              end = dimensionResource(R.dimen.spacing_32)
          )
          .testTag(OVERDUE_SEARCH_NO_RESULTS_TEST_TAG),
  ) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(R.string.overdue_search_no_search_results_title),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.onSurface67
    )
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_12)),
        text = stringResource(R.string.overdue_search_no_search_results_desc),
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.onSurface67
    )
  }
}

@Composable
private fun SearchResultsList(
    searchResults: LazyPagingItems<OverdueAppointmentSearchListItem>,
    onDragStart: () -> Unit,
    onOverduePatientClick: (UUID) -> Unit,
    onCallPatientClick: (UUID) -> Unit,
    onAppointmentCheckboxClick: (UUID) -> Unit,
    onSelectAllClick: () -> Unit,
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
          .testTag(OVERDUE_SEARCH_RESULTS_TEST_TAG),
      state = listState,
      contentPadding = PaddingValues(
          start = dimensionResource(R.dimen.spacing_8),
          end = dimensionResource(R.dimen.spacing_8),
          top = dimensionResource(R.dimen.spacing_8),
          bottom = dimensionResource(R.dimen.spacing_128)
      )
  ) {
    items(
        count = searchResults.itemCount,
        key = searchResults.itemKey(::itemKey),
        contentType = searchResults.itemContentType { it::class.simpleName }
    ) { index ->
      when (val item = searchResults[index]) {
        is OverdueAppointmentRow -> OverdueSearchResultItem(
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_8)),
            item = item,
            onCallClicked = onCallPatientClick,
            onRowClicked = onOverduePatientClick,
            onCheckboxClicked = onAppointmentCheckboxClick
        )

        SelectAllOverdueAppointmentButton -> SelectAllButton(onClick = onSelectAllClick)

        null -> OverdueSearchResultPlaceholder()
      }
    }
  }
}

@Composable
private fun OverdueSearchResultItem(
    item: OverdueAppointmentRow,
    onCallClicked: (UUID) -> Unit,
    onRowClicked: (UUID) -> Unit,
    onCheckboxClicked: (UUID) -> Unit,
    modifier: Modifier = Modifier,
) {
  Card(
      modifier = modifier
          .fillMaxWidth()
          .clickable { onRowClicked(item.patientUuid) }
  ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                end = dimensionResource(R.dimen.spacing_16),
                bottom = dimensionResource(R.dimen.spacing_16)
            ),
        verticalAlignment = Alignment.Top
    ) {
      Box(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_16))) {
        OverduePatientListLeftIcon(
            isOverdueSelectAndDownloadEnabled = item.isOverdueSelectAndDownloadEnabled,
            isAppointmentSelected = item.isSelected,
            appointmentUuid = item.appointmentUuid,
            gender = item.gender,
            onCheckboxClicked = onCheckboxClicked
        )
      }

      Column(
          modifier = Modifier
              .weight(1f)
              .padding(
                  start = dimensionResource(R.dimen.spacing_12),
                  top = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_12)
              )
      ) {
        Text(
            text = stringResource(R.string.overdue_list_item_name_age, item.name, item.age.toString()),
            style = SimpleTheme.typography.body0Medium.withFontPadding(),
            color = SimpleTheme.colors.material.primary
        )

        Row(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_12))) {
          Text(
              modifier = Modifier.padding(end = dimensionResource(R.dimen.spacing_8)),
              text = stringResource(R.string.overdue_list_item_village),
              style = SimpleTheme.typography.body2Bold.withFontPadding(),
              color = SimpleTheme.colors.onSurface67
          )

          if (!item.villageName.isNullOrBlank()) {
            Text(
                text = item.villageName,
                style = SimpleTheme.typography.material.body2.withFontPadding(),
                color = SimpleTheme.colors.material.onSurface
            )
          }
        }

        Text(
            modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_12)),
            text = pluralStringResource(
                R.plurals.overdue_list_item_appointment_overdue_days,
                item.overdueDays,
                item.overdueDays.toString()
            ),
            style = SimpleTheme.typography.material.body2.withFontPadding(),
            color = SimpleTheme.colors.material.error
        )
      }

      OverduePatientListItemRightButton(
          modifier = Modifier.align(Alignment.CenterVertically),
          patientUuid = item.patientUuid,
          phoneNumber = item.phoneNumber,
          onCallClicked = onCallClicked
      )
    }
  }
}

private fun TextStyle.withFontPadding(): TextStyle {
  return copy(
      lineHeight = TextUnit.Unspecified,
      platformStyle = PlatformTextStyle(includeFontPadding = true)
  )
}

private fun itemKey(item: OverdueAppointmentSearchListItem): String {
  return when (item) {
    is OverdueAppointmentRow -> item.appointmentUuid.toString()
    SelectAllOverdueAppointmentButton -> SELECT_ALL_BUTTON_KEY
  }
}

@Composable
private fun SelectAllButton(onClick: () -> Unit) {
  TextButton(
      modifier = Modifier
          .padding(bottom = dimensionResource(R.dimen.spacing_8))
          .testTag(OVERDUE_SEARCH_SELECT_ALL_TEST_TAG),
      onClick = onClick,
      contentPadding = PaddingValues(
          horizontal = dimensionResource(R.dimen.spacing_18),
          vertical = dimensionResource(R.dimen.spacing_16)
      )
  ) {
    Text(
        text = stringResource(R.string.selected_overdue_select_all_appointments).uppercase(),
        style = SimpleTheme.typography.material.button
    )
  }
}

@Composable
private fun OverdueSearchResultPlaceholder() {
  Card(
      modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = dimensionResource(R.dimen.spacing_8))
  ) {
    LinearProgressIndicator(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_48))
    )
  }
}

private val previewResults = listOf(
    SelectAllOverdueAppointmentButton,
    OverdueAppointmentRow(
        appointmentUuid = UUID.fromString("770895ad-0db8-42bf-ba3e-df78bf1b4706"),
        patientUuid = UUID.fromString("c6c6b987-86c9-4334-aa30-06ca0f02a70e"),
        name = "Anish Acharya",
        gender = Gender.Male,
        age = 44,
        phoneNumber = "9876543210",
        overdueDays = 43,
        villageName = "Babri",
        isOverdueSelectAndDownloadEnabled = true,
        isSelected = true
    ),
    OverdueAppointmentRow(
        appointmentUuid = UUID.fromString("2b3f3b4e-2b1d-4b0c-9a5c-0a4f6d9e1c22"),
        patientUuid = UUID.fromString("9f7a7e2a-5c35-4b8f-8e1b-36b1b8b8f0a1"),
        name = "Shreya Mishra",
        gender = Gender.Female,
        age = 61,
        phoneNumber = null,
        overdueDays = 3,
        villageName = null,
        isOverdueSelectAndDownloadEnabled = true,
        isSelected = false
    )
)

@Composable
private fun OverdueSearchScreenViewPreview(
    searchInputs: List<String> = listOf("Babri"),
    searchQuery: TextFieldValue = TextFieldValue(""),
    searchSuggestions: List<String> = emptyList(),
    showNoSearchResults: Boolean = false,
    showSearchResults: Boolean = true,
    results: List<OverdueAppointmentSearchListItem> = previewResults,
    showDownloadAndShareButtons: Boolean = true,
    selectedOverdueAppointmentsCount: Int? = 1,
) {
  SimpleTheme {
    OverdueSearchScreenView(
        searchInputs = searchInputs,
        searchQuery = searchQuery,
        searchSuggestions = searchSuggestions,
        allowedCharacters = stringResource(R.string.instantsearch_allowed_characters),
        showProgress = false,
        showNoSearchResults = showNoSearchResults,
        showSearchResults = showSearchResults,
        searchResults = remember(results) { flowOf(PagingData.from(results)) }.collectAsLazyPagingItems(),
        showDownloadAndShareButtons = showDownloadAndShareButtons,
        selectedOverdueAppointmentsCount = selectedOverdueAppointmentsCount,
        onBackClick = {},
        onSearchQueryChange = {},
        onSearchInputsChange = {},
        onOverduePatientClick = {},
        onCallPatientClick = {},
        onAppointmentCheckboxClick = {},
        onSelectAllClick = {},
        onClearSelectedClick = {},
        onDownloadClick = {},
        onShareClick = {}
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun OverdueSearchScreenViewEmptyPreview() {
  OverdueSearchScreenViewPreview(
      searchInputs = emptyList(),
      showSearchResults = false,
      results = emptyList(),
      showDownloadAndShareButtons = false,
      selectedOverdueAppointmentsCount = null
  )
}

@Preview(showBackground = true)
@Composable
private fun OverdueSearchScreenViewWithResultsPreview() {
  OverdueSearchScreenViewPreview()
}

@Preview(showBackground = true)
@Composable
private fun OverdueSearchScreenViewNoResultsPreview() {
  OverdueSearchScreenViewPreview(
      showNoSearchResults = true,
      showSearchResults = false,
      results = emptyList(),
      showDownloadAndShareButtons = false,
      selectedOverdueAppointmentsCount = null
  )
}

@Preview(showBackground = true)
@Composable
private fun OverdueSearchScreenViewSuggestionsPreview() {
  OverdueSearchScreenViewPreview(
      searchInputs = emptyList(),
      searchQuery = TextFieldValue("Ba"),
      searchSuggestions = listOf("Babri", "Babulal", "Ram Babu"),
      showSearchResults = false,
      results = emptyList(),
      showDownloadAndShareButtons = false,
      selectedOverdueAppointmentsCount = null
  )
}

@Preview(showBackground = true)
@Composable
private fun OverdueSearchScreenViewLongTextPreview() {
  OverdueSearchScreenViewPreview(
      searchInputs = listOf(
          "Ramchandra Shivaji Bhosale Deshmukh",
          "Bahadurgarh Kalan Uttar Paschim Gram Panchayat",
          "Rani",
          "Sultanpur Lodhi"
      ),
      results = listOf(
          OverdueAppointmentRow(
              appointmentUuid = UUID.fromString("770895ad-0db8-42bf-ba3e-df78bf1b4706"),
              patientUuid = UUID.fromString("c6c6b987-86c9-4334-aa30-06ca0f02a70e"),
              name = "Ramchandra Shivaji Bhosale Deshmukh Patil Chavan",
              gender = Gender.Male,
              age = 44,
              phoneNumber = "9876543210",
              overdueDays = 365,
              villageName = "Bahadurgarh Kalan Uttar Paschim Gram Panchayat",
              isOverdueSelectAndDownloadEnabled = false,
              isSelected = false
          )
      ),
      selectedOverdueAppointmentsCount = 1234
  )
}
