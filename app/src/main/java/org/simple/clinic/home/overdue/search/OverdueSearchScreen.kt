package org.simple.clinic.home.overdue.search

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.input.TextFieldValue
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.activity.permissions.RequestPermissions
import org.simple.clinic.activity.permissions.RuntimePermissions
import org.simple.clinic.appconfig.Country
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.contactpatient.ContactPatientBottomSheet
import org.simple.clinic.databinding.ScreenOverdueSearchBinding
import org.simple.clinic.di.injector
import org.simple.clinic.feature.Features
import org.simple.clinic.home.overdue.OverdueAppointment
import org.simple.clinic.home.overdue.search.OverdueSearchProgressState.DONE
import org.simple.clinic.home.overdue.search.OverdueSearchProgressState.IN_PROGRESS
import org.simple.clinic.home.overdue.search.OverdueSearchProgressState.NO_RESULTS
import org.simple.clinic.home.overdue.search.compose.OverdueSearchScreenView
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.ScreenResultBus
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.overdue.download.formatdialog.Download
import org.simple.clinic.overdue.download.formatdialog.SelectOverdueDownloadFormatDialog
import org.simple.clinic.overdue.download.formatdialog.Share
import org.simple.clinic.overdue.download.formatdialog.SharingInProgress
import org.simple.clinic.summary.OpenIntention
import org.simple.clinic.summary.PatientSummaryScreenKey
import org.simple.clinic.util.RuntimeNetworkStatus
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.lightStatusBar
import org.simple.clinic.widgets.UiEvent
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class OverdueSearchScreen : BaseScreen<
    OverdueSearchScreen.Key,
    ScreenOverdueSearchBinding,
    OverdueSearchModel,
    OverdueSearchEvent,
    OverdueSearchEffect,
    OverdueSearchViewEffect>(), OverdueSearchUi, OverdueSearchUiActions {

  companion object {
    private const val KEY_SEARCH_INPUTS = "org.simple.clinic.home.overdue.search.OverdueSearchScreen.KEY_SEARCH_INPUTS"
  }

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var country: Country

  @Inject
  lateinit var runtimePermissions: RuntimePermissions

  @Inject
  lateinit var screenResults: ScreenResultBus

  @Inject
  lateinit var runtimeNetworkStatus: RuntimeNetworkStatus<UiEvent>

  @Inject
  lateinit var effectHandlerFactory: OverdueSearchEffectHandler.Factory

  private val composeView
    get() = binding.composeView

  private val hotEvents = PublishSubject.create<UiEvent>()
  private val composeUiEvents = PublishSubject.create<UiEvent>()
  private val searchInputsChanges = BehaviorSubject.create<List<String>>()

  private val submittedSearchResults = MutableStateFlow<PagingData<OverdueAppointmentSearchListItem>?>(null)
  private val searchResults by lazy {
    submittedSearchResults
        .filterNotNull()
        .cachedIn(lifecycleScope)
  }

  private var searchInputs by mutableStateOf(emptyList<String>())
  private var searchSuggestions by mutableStateOf(emptyList<String>())
  private var showProgress by mutableStateOf(false)
  private var showNoSearchResults by mutableStateOf(false)
  private var showSearchResults by mutableStateOf(false)
  private var showDownloadAndShareButtons by mutableStateOf(false)
  private var selectedOverdueAppointmentsCount by mutableStateOf<Int?>(null)
  private var hasSubmittedSearchResults by mutableStateOf(false)

  override fun defaultModel() = OverdueSearchModel.create()

  override fun createUpdate(): OverdueSearchUpdate {
    return OverdueSearchUpdate(LocalDate.now(userClock), true)
  }

  override fun createInit() = OverdueSearchInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<OverdueSearchViewEffect>) = effectHandlerFactory
      .create(
          viewEffectsConsumer = viewEffectsConsumer,
          pagingCacheScope = { lifecycleScope }
      )
      .build()

  override fun uiRenderer() = OverdueSearchUiRenderer(
      ui = this,
      isOverdueSelectAndDownloadEnabled = country.isoCountryCode == Country.INDIA
  )

  override fun viewEffectHandler() = OverdueSearchViewEffectHandler(this)

  override fun events() = Observable
      .mergeArray(
          composeUiEvents,
          hotEvents,
          overdueSearchInputsChanges()
      )
      .compose(RequestPermissions(runtimePermissions, screenResults.streamResults().ofType()))
      .compose(runtimeNetworkStatus::apply)
      .compose(ReportAnalyticsEvents())
      .cast<OverdueSearchEvent>()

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

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?): ScreenOverdueSearchBinding {
    return ScreenOverdueSearchBinding.inflate(layoutInflater, container, false)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    val restoredSearchInputs = savedInstanceState?.getStringArrayList(KEY_SEARCH_INPUTS)
    if (restoredSearchInputs != null && !searchInputsChanges.hasValue()) {
      updateSearchInputs(restoredSearchInputs)
    }

    val allowedCharacters = getString(R.string.instantsearch_allowed_characters)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
          val lazySearchResults = searchResults.collectAsLazyPagingItems()

          if (hasSubmittedSearchResults) {
            LaunchedEffect(lazySearchResults) {
              snapshotFlow { lazySearchResults.loadState to lazySearchResults.itemCount }
                  .collect { (loadStates, itemCount) ->
                    hotEvents.onNext(OverdueSearchLoadStateChanged(searchProgressState(loadStates, itemCount)))
                  }
            }
          }

          OverdueSearchScreenView(
              searchInputs = searchInputs,
              searchQuery = searchQuery,
              searchSuggestions = searchSuggestions,
              allowedCharacters = allowedCharacters,
              showProgress = showProgress,
              showNoSearchResults = showNoSearchResults,
              showSearchResults = showSearchResults,
              searchResults = lazySearchResults,
              showDownloadAndShareButtons = showDownloadAndShareButtons,
              selectedOverdueAppointmentsCount = selectedOverdueAppointmentsCount,
              onBackClick = { router.pop() },
              onSearchQueryChange = { searchQuery = it },
              onSearchInputsChange = ::updateSearchInputs,
              onOverduePatientClick = { composeUiEvents.onNext(OverduePatientClicked(it)) },
              onCallPatientClick = { composeUiEvents.onNext(CallPatientClicked(it)) },
              onAppointmentCheckboxClick = { composeUiEvents.onNext(OverdueAppointmentCheckBoxClicked(it)) },
              onSelectAllClick = { composeUiEvents.onNext(SelectAllButtonClicked) },
              onClearSelectedClick = { composeUiEvents.onNext(ClearSelectedOverdueAppointmentsClicked) },
              onDownloadClick = { composeUiEvents.onNext(DownloadButtonClicked()) },
              onShareClick = { composeUiEvents.onNext(ShareButtonClicked()) }
          )
        }
      }
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putStringArrayList(KEY_SEARCH_INPUTS, ArrayList(searchInputs))
  }

  override fun showSearchResults() {
    showSearchResults = true
  }

  override fun hideSearchResults() {
    showSearchResults = false
  }

  override fun setOverdueSearchResultsPagingData(
      overdueSearchResults: PagingData<OverdueAppointment>,
      selectedOverdueAppointments: Set<UUID>
  ) {
    submittedSearchResults.value = OverdueAppointmentSearchListItem.from(
        appointments = overdueSearchResults,
        selectedOverdueAppointments = selectedOverdueAppointments,
        clock = userClock,
        isOverdueSelectAndDownloadEnabled = country.isoCountryCode == Country.INDIA
    )
    hasSubmittedSearchResults = true
  }

  override fun showDownloadAndShareButtons() {
    showDownloadAndShareButtons = true
  }

  override fun hideDownloadAndShareButtons() {
    showDownloadAndShareButtons = false
  }

  override fun showSelectedOverdueAppointmentCount(selectedOverdueAppointments: Int) {
    selectedOverdueAppointmentsCount = selectedOverdueAppointments
  }

  override fun hideSelectedOverdueAppointmentCount() {
    selectedOverdueAppointmentsCount = null
  }

  override fun showProgress() {
    showProgress = true
  }

  override fun hideProgress() {
    showProgress = false
  }

  override fun showNoSearchResults() {
    showNoSearchResults = true
  }

  override fun hideNoSearchResults() {
    showNoSearchResults = false
  }

  override fun openPatientSummaryScreen(patientUuid: UUID) {
    router.push(PatientSummaryScreenKey(patientUuid, OpenIntention.ViewExistingPatient, Instant.now(userClock)))
  }

  override fun openContactPatientSheet(patientUuid: UUID) {
    router.push(ContactPatientBottomSheet.Key(patientUuid))
  }

  override fun openSelectDownloadFormatDialog() {
    router.push(SelectOverdueDownloadFormatDialog.Key(Download))
  }

  override fun openSelectShareFormatDialog() {
    router.push(SelectOverdueDownloadFormatDialog.Key(Share))
  }

  override fun openShareInProgressDialog() {
    router.push(SelectOverdueDownloadFormatDialog.Key(SharingInProgress))
  }

  override fun showNoInternetConnectionDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.overdue_download_no_active_network_connection_dialog_title)
        .setMessage(R.string.overdue_download_no_active_network_connection_dialog_message)
        .setPositiveButton(R.string.overdue_download_no_active_network_connection_dialog_positive_button, null)
        .show()
  }

  override fun setOverdueSearchSuggestions(searchSuggestions: List<String>) {
    this.searchSuggestions = searchSuggestions
  }

  private fun updateSearchInputs(searchInputs: List<String>) {
    this.searchInputs = searchInputs
    searchInputsChanges.onNext(searchInputs)
  }

  private fun searchProgressState(loadStates: CombinedLoadStates, itemCount: Int): OverdueSearchProgressState {
    val isLoadingData = loadStates.refresh is LoadState.Loading
    val endOfPaginationReached = loadStates.append.endOfPaginationReached
    val showNoSearchResults = !isLoadingData && endOfPaginationReached && itemCount == 0

    return when {
      isLoadingData -> IN_PROGRESS
      showNoSearchResults -> NO_RESULTS
      else -> DONE
    }
  }

  private fun overdueSearchInputsChanges(): Observable<UiEvent> {
    return searchInputsChanges
        .debounce(500, TimeUnit.MILLISECONDS)
        .map(::OverdueSearchInputsChanged)
  }

  interface Injector {
    fun inject(target: OverdueSearchScreen)
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Overdue Search Screen"
  ) : ScreenKey() {

    override fun instantiateFragment(): Fragment {
      return OverdueSearchScreen()
    }
  }
}
