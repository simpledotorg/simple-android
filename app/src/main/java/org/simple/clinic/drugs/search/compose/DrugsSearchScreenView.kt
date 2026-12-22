package org.simple.clinic.drugs.search.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import kotlinx.coroutines.flow.flowOf
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.theme.withTextViewMetrics
import org.simple.clinic.common.ui.components.clipGroupedCardItemShadow
import org.simple.clinic.drugs.search.Answer
import org.simple.clinic.drugs.search.Drug
import org.simple.clinic.drugs.search.DrugFrequency
import org.simple.clinic.drugs.search.DrugSearchListItem
import org.simple.clinic.drugs.search.DrugSearchListItem.BottomCornerCapItem
import org.simple.clinic.drugs.search.DrugSearchListItem.DrugSearchResult
import org.simple.clinic.drugs.search.DrugSearchListItem.NewCustomDrug
import org.simple.clinic.drugs.search.DrugSearchListItem.TopCornerCapItem
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import org.simple.clinic.storage.Timestamps
import java.time.Instant
import java.util.UUID
import org.simple.clinic.common.ui.components.KeyboardRequestEffect
import org.simple.clinic.common.ui.components.SearchTextField
import org.simple.clinic.widgets.compose.SearchTopAppBar
import org.simple.clinic.common.ui.components.GroupedCardShapes

const val DRUG_SEARCH_QUERY_TEST_TAG = "DRUG_SEARCH_QUERY"
const val DRUG_SEARCH_RESULTS_TEST_TAG = "DRUG_SEARCH_RESULTS"
const val DRUG_SEARCH_PROGRESS_TEST_TAG = "DRUG_SEARCH_PROGRESS"
const val DRUG_SEARCH_BACK_TEST_TAG = "DRUG_SEARCH_BACK"
const val DRUG_SEARCH_NEW_CUSTOM_DRUG_TEST_TAG = "DRUG_SEARCH_NEW_CUSTOM_DRUG"

fun drugSearchResultTestTag(drugId: UUID) = "DRUG_SEARCH_RESULT_$drugId"

@Composable
fun DrugsSearchScreenView(
    searchQuery: TextFieldValue,
    showProgress: Boolean,
    showResults: Boolean,
    searchResults: LazyPagingItems<DrugSearchListItem>,
    scrollToTopRequests: Int,
    requestKeyboard: Boolean,
    onKeyboardRequested: () -> Unit,
    onBackClick: () -> Unit,
    onSearchQueryChange: (TextFieldValue) -> Unit,
    onDrugClick: (Drug) -> Unit,
    onNewCustomDrugClick: (String) -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize()) {
    DrugSearchAppBar(
        searchQuery = searchQuery,
        showProgress = showProgress,
        requestKeyboard = requestKeyboard,
        onKeyboardRequested = onKeyboardRequested,
        onBackClick = onBackClick,
        onSearchQueryChange = onSearchQueryChange
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
    ) {
      if (showResults) {
        DrugSearchResultsList(
            searchResults = searchResults,
            scrollToTopRequests = scrollToTopRequests,
            onDrugClick = onDrugClick,
            onNewCustomDrugClick = onNewCustomDrugClick
        )
      }
    }
  }
}

@Composable
private fun DrugSearchAppBar(
    searchQuery: TextFieldValue,
    showProgress: Boolean,
    requestKeyboard: Boolean,
    onKeyboardRequested: () -> Unit,
    onBackClick: () -> Unit,
    onSearchQueryChange: (TextFieldValue) -> Unit,
) {
  val focusRequester = remember { FocusRequester() }
  val hint = stringResource(R.string.customdrugssearch_hint)

  KeyboardRequestEffect(
      requestKeyboard = requestKeyboard,
      focusRequester = focusRequester,
      onKeyboardRequested = onKeyboardRequested
  )

  SearchTopAppBar(
      onBackClick = onBackClick,
      showProgress = showProgress,
      backButtonTestTag = DRUG_SEARCH_BACK_TEST_TAG,
      progressTestTag = DRUG_SEARCH_PROGRESS_TEST_TAG
  ) {
    SearchTextField(
        modifier = Modifier
            .padding(end = dimensionResource(R.dimen.spacing_4))
            .focusRequester(focusRequester)
            .semantics { contentDescription = hint }
            .testTag(DRUG_SEARCH_QUERY_TEST_TAG),
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        hint = hint,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Search
        )
    )
  }
}

@Composable
private fun DrugSearchResultsList(
    searchResults: LazyPagingItems<DrugSearchListItem>,
    scrollToTopRequests: Int,
    onDrugClick: (Drug) -> Unit,
    onNewCustomDrugClick: (String) -> Unit,
) {
  val listState = rememberLazyListState()
  val drugNameSeparator = stringResource(R.string.customdrugssearch_item_name_separator)

  LaunchedEffect(scrollToTopRequests) {
    if (scrollToTopRequests > 0) {
      listState.scrollToItem(0)
    }
  }

  LazyColumn(
      modifier = Modifier
          .fillMaxSize()
          .testTag(DRUG_SEARCH_RESULTS_TEST_TAG),
      state = listState,
      contentPadding = PaddingValues(dimensionResource(R.dimen.spacing_8))
  ) {
    items(
        count = searchResults.itemCount,
        key = { index -> itemKey(searchResults.peek(index), index) },
        contentType = searchResults.itemContentType { it::class.simpleName }
    ) { index ->
      when (val item = searchResults[index]) {
        is DrugSearchResult -> DrugSearchItem(
            modifier = Modifier.testTag(drugSearchResultTestTag(item.drug.id)),
            name = item.drugName(drugNameSeparator),
            onClick = { onDrugClick(item.drug) }
        )

        is NewCustomDrug -> DrugSearchItem(
            modifier = Modifier.testTag(DRUG_SEARCH_NEW_CUSTOM_DRUG_TEST_TAG),
            name = item.name,
            onClick = { onNewCustomDrugClick(item.name) },
            showVerticalShadows = true
        )

        DrugSearchListItem.Divider -> DrugSearchDivider()
        TopCornerCapItem -> DrugSearchCornerCap(shape = GroupedCardShapes.top, showTopShadow = true)
        BottomCornerCapItem -> DrugSearchCornerCap(shape = GroupedCardShapes.bottom, showBottomShadow = true)
        null -> Unit
      }
    }
  }
}

private fun itemKey(item: DrugSearchListItem?, index: Int): Any = when (item) {
  is DrugSearchResult -> item.drug.id
  is NewCustomDrug -> "new_custom_drug"
  TopCornerCapItem -> "top_corner_cap"
  BottomCornerCapItem -> "bottom_corner_cap"
  DrugSearchListItem.Divider, null -> "item_$index"
}

@Composable
private fun DrugSearchItem(
    name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showVerticalShadows: Boolean = false,
) {
  Surface(
      modifier = modifier
          .fillMaxWidth()
          .clipGroupedCardItemShadow(
              shadowExtent = dimensionResource(R.dimen.spacing_8),
              showTopShadow = showVerticalShadows,
              showBottomShadow = showVerticalShadows
          )
          .clickable(onClick = onClick),
      shape = RectangleShape,
      elevation = dimensionResource(R.dimen.spacing_1)
  ) {
    Text(
        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_12)),
        text = name,
        style = SimpleTheme.typography.material.body1.withTextViewMetrics(),
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

@Composable
private fun DrugSearchDivider() {
  Surface(
      modifier = Modifier
          .fillMaxWidth()
          .clipGroupedCardItemShadow(shadowExtent = dimensionResource(R.dimen.spacing_8)),
      shape = RectangleShape,
      elevation = dimensionResource(R.dimen.spacing_1)
  ) {
    Divider(
        modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_8)),
        color = SimpleTheme.colors.onSurface11
    )
  }
}

@Composable
private fun DrugSearchCornerCap(
    shape: Shape,
    showTopShadow: Boolean = false,
    showBottomShadow: Boolean = false,
) {
  Surface(
      modifier = Modifier
          .fillMaxWidth()
          .clipGroupedCardItemShadow(
              shadowExtent = dimensionResource(R.dimen.spacing_8),
              showTopShadow = showTopShadow,
              showBottomShadow = showBottomShadow
          )
          .height(dimensionResource(R.dimen.spacing_8)),
      shape = shape,
      elevation = dimensionResource(R.dimen.spacing_1)
  ) {}
}

private val previewDrugFrequencyToLabelMap = mapOf(
    null to DrugFrequencyLabel(label = "None"),
    DrugFrequency.OD to DrugFrequencyLabel(label = "OD"),
    DrugFrequency.BD to DrugFrequencyLabel(label = "BD"),
    DrugFrequency.TDS to DrugFrequencyLabel(label = "TDS"),
    DrugFrequency.QDS to DrugFrequencyLabel(label = "QDS")
)

private fun previewDrug(id: String, name: String, dosage: String?, frequency: DrugFrequency?) = Drug(
    id = UUID.fromString(id),
    name = name,
    category = null,
    frequency = frequency,
    composition = null,
    dosage = dosage,
    rxNormCode = null,
    protocol = Answer.No,
    common = Answer.Yes,
    timestamps = Timestamps(createdAt = Instant.EPOCH, updatedAt = Instant.EPOCH, deletedAt = null)
)

@Composable
private fun DrugsSearchScreenPreview(
    searchQuery: String,
    drugs: List<Drug>,
) {
  val results = flowOf(DrugSearchListItem.from(
      searchResults = PagingData.from(drugs),
      searchQuery = searchQuery,
      drugFrequencyToLabelMap = previewDrugFrequencyToLabelMap
  )).collectAsLazyPagingItems()

  SimpleTheme {
    DrugsSearchScreenView(
        searchQuery = TextFieldValue(searchQuery),
        showProgress = false,
        showResults = true,
        searchResults = results,
        scrollToTopRequests = 0,
        requestKeyboard = false,
        onKeyboardRequested = {},
        onBackClick = {},
        onSearchQueryChange = {},
        onDrugClick = {},
        onNewCustomDrugClick = {}
    )
  }
}

@Preview
@Composable
private fun DrugsSearchScreenViewPreview() {
  DrugsSearchScreenPreview(
      searchQuery = "Aml",
      drugs = listOf(
          previewDrug("6fecac0f-fe87-4283-b6d9-7a69be1de5af", "Amlodipine", "5 mg", DrugFrequency.OD),
          previewDrug("494e0237-0f42-4c61-9d62-77aaa68916af", "Amlodipine", "10 mg", null)
      )
  )
}

@Preview
@Composable
private fun DrugsSearchScreenViewNewCustomDrugPreview() {
  DrugsSearchScreenPreview(
      searchQuery = "Telmisartan",
      drugs = emptyList()
  )
}

@Preview(locale = "bn-rBD")
@Composable
private fun DrugsSearchScreenViewLongTextPreview() {
  DrugsSearchScreenPreview(
      searchQuery = "Losartan Potassium and Hydrochlorothiazide",
      drugs = listOf(
          previewDrug("4c998e87-0bb2-4875-9cfe-c1c3efb625c6", "Losartan Potassium and Hydrochlorothiazide combination tablet", "50 mg / 12.5 mg", DrugFrequency.BD)
      )
  )
}
