package org.simple.clinic.drugs.search

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.schedulers.Schedulers
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenDrugsSearchBinding
import org.simple.clinic.di.injector
import org.simple.clinic.drugs.search.compose.DrugsSearchScreenView
import org.simple.clinic.drugs.selection.custom.CustomDrugEntrySheet
import org.simple.clinic.drugs.selection.custom.OpenAs
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.util.lightStatusBar
import org.simple.clinic.widgets.UiEvent
import java.time.Duration
import java.util.UUID
import javax.inject.Inject

class DrugsSearchScreen : BaseScreen<
    DrugsSearchScreen.Key,
    ScreenDrugsSearchBinding,
    DrugSearchModel,
    DrugSearchEvent,
    DrugSearchEffect,
    DrugSearchViewEffect>(), DrugSearchUi, UiActions {

  @Inject
  lateinit var effectHandlerFactory: DrugSearchEffectHandler.Factory

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var drugFrequencyToLabelMap: Map<DrugFrequency?, DrugFrequencyLabel>

  private val composeUiEvents = PublishSubject.create<UiEvent>()
  private val searchQueryTextChanges = PublishSubject.create<String>()

  private val composeView
    get() = binding.composeView

  private val submittedSearchResults = MutableStateFlow<PagingData<DrugSearchListItem>>(PagingData.empty())
  private val searchResults by lazy {
    submittedSearchResults.cachedIn(lifecycleScope)
  }

  private var searchQuery by mutableStateOf(TextFieldValue(""))
  private var showResults by mutableStateOf(true)
  private var scrollToTopRequests by mutableStateOf(0)
  private var requestKeyboard by mutableStateOf(false)
  private var restoredSearchQuery: String? = null

  companion object {
    private const val KEY_SEARCH_QUERY = "drugs_search_query"
  }

  override fun defaultModel() = DrugSearchModel.create()

  override fun createUpdate() = DrugSearchUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<DrugSearchViewEffect>) = effectHandlerFactory.create(viewEffectsConsumer).build()

  override fun viewEffectHandler() = DrugSearchViewEffectHandler(this)

  override fun uiRenderer() = DrugSearchUiRenderer(this)

  override fun events() = Observable
      .mergeArray(
          searchQueryChanges(),
          composeUiEvents)
      .compose(ReportAnalyticsEvents())
      .cast<DrugSearchEvent>()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onResume() {
    super.onResume()
    lightStatusBar(enabled = true)
  }

  override fun onStop() {
    lightStatusBar(enabled = false)
    super.onStop()
  }

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenDrugsSearchBinding.inflate(layoutInflater, container, false)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (savedInstanceState != null) {
      val savedQuery = savedInstanceState.getString(KEY_SEARCH_QUERY).orEmpty()
      searchQuery = TextFieldValue(text = savedQuery, selection = TextRange(savedQuery.length))
      restoredSearchQuery = restorableSearchQuery(savedQuery)
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_SEARCH_QUERY, searchQuery.text)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          val lazySearchResults = searchResults.collectAsLazyPagingItems()
          DrugsSearchScreenView(
              searchQuery = searchQuery,
              showProgress = lazySearchResults.loadState.refresh is LoadState.Loading,
              showResults = showResults,
              searchResults = lazySearchResults,
              scrollToTopRequests = scrollToTopRequests,
              requestKeyboard = requestKeyboard,
              onKeyboardRequested = { requestKeyboard = false },
              onBackClick = { router.pop() },
              onSearchQueryChange = ::updateSearchQuery,
              onDrugClick = { composeUiEvents.onNext(DrugListItemClicked(it.id, screenKey.patientId)) },
              onNewCustomDrugClick = { composeUiEvents.onNext(NewCustomDrugClicked(it, screenKey.patientId)) }
          )
        }
      }
    }

    requestKeyboard = true
  }

  override fun hideSearchResults() {
    showResults = false
    submittedSearchResults.value = PagingData.empty()
  }

  override fun showSearchResults() {
    showResults = true
  }

  override fun setDrugSearchResults(searchResults: PagingData<Drug>) {
    scrollToTopRequests++
    submittedSearchResults.value = DrugSearchListItem.from(
        searchResults,
        searchQuery.text,
        drugFrequencyToLabelMap
    )
  }

  override fun openCustomDrugEntrySheetFromDrugList(drugUuid: UUID, patientUuid: UUID) {
    router.push(CustomDrugEntrySheet.Key(OpenAs.New.FromDrugList(drugUuid), patientUuid))
  }

  override fun openCustomDrugEntrySheetFromDrugName(drugName: String, patientUuid: UUID) {
    router.push(CustomDrugEntrySheet.Key(OpenAs.New.FromDrugName(drugName), patientUuid))
  }

  private fun updateSearchQuery(newSearchQuery: TextFieldValue) {
    val hasTextChanged = newSearchQuery.text != searchQuery.text
    searchQuery = newSearchQuery
    if (hasTextChanged) {
      searchQueryTextChanges.onNext(newSearchQuery.text)
    }
  }

  private fun searchQueryChanges(): Observable<UiEvent> {
    return Observable
        .defer {
          val restoredQuery = restoredSearchQuery
          restoredSearchQuery = null

          searchQueryChangedEvents(
              searchQueryTextChanges = searchQueryTextChanges,
              restoredSearchQuery = restoredQuery,
              debounceDuration = Duration.ofMillis(500),
              scheduler = Schedulers.computation()
          )
        }
        .cast<UiEvent>()
  }

  interface Injector {
    fun inject(target: DrugsSearchScreen)
  }

  @Parcelize
  data class Key(
      val patientId: UUID,
      override val analyticsName: String = "Drug Search"
  ) : ScreenKey() {

    override fun instantiateFragment() = DrugsSearchScreen()
  }
}
