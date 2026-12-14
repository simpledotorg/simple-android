package org.simple.clinic.instantsearch

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.lifecycleScope
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState.Loading
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.activity.permissions.RequestPermissions
import org.simple.clinic.activity.permissions.RuntimePermissions
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenInstantSearchBinding
import org.simple.clinic.di.injector
import org.simple.clinic.facility.Facility
import org.simple.clinic.facility.alertchange.AlertFacilityChangeSheet
import org.simple.clinic.facility.alertchange.Continuation
import org.simple.clinic.feature.Feature.PatientReassignment
import org.simple.clinic.feature.Feature.SharedHealthRecord
import org.simple.clinic.feature.Features
import org.simple.clinic.instantsearch.InstantSearchProgressState.DONE
import org.simple.clinic.instantsearch.InstantSearchProgressState.IN_PROGRESS
import org.simple.clinic.instantsearch.InstantSearchProgressState.NO_RESULTS
import org.simple.clinic.instantsearch.compose.InstantSearchScreenView
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenResultBus
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.newentry.PatientEntryScreen
import org.simple.clinic.patient.PatientSearchResult
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.scanid.OpenedFrom
import org.simple.clinic.scanid.ScanSimpleIdScreenKey
import org.simple.clinic.scanid.scannedqrcode.ScannedQrCodeSheet
import org.simple.clinic.summary.OpenIntention
import org.simple.clinic.summary.PatientSummaryScreenKey
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.lightStatusBar
import org.simple.clinic.util.setFragmentResultListener
import org.simple.clinic.widgets.UiEvent
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Named

class InstantSearchScreen :
    BaseScreen<
        InstantSearchScreenKey,
        ScreenInstantSearchBinding,
        InstantSearchModel,
        InstantSearchEvent,
        InstantSearchEffect,
        InstantSearchViewEffect>(),
    InstantSearchUi,
    InstantSearchUiActions {

  @Inject
  lateinit var effectHandlerFactory: InstantSearchEffectHandler.Factory

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var screenResults: ScreenResultBus

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var runtimePermissions: RuntimePermissions

  @Inject
  lateinit var userClock: UserClock

  @Inject
  @Named("full_date")
  lateinit var dateTimeFormatter: DateTimeFormatter

  private val loadStateChanges = PublishSubject.create<SearchResultsLoadStateChanged>()
  private val lifecycleEvents = PublishSubject.create<UiEvent>()
  private val composeUiEvents = PublishSubject.create<UiEvent>()
  private val searchQueryTextChanges = PublishSubject.create<String>()

  private val composeView
    get() = binding.composeView

  private val submittedSearchResults = MutableStateFlow<PagingData<InstantSearchResultsItemType>?>(null)
  private val searchResults by lazy {
    submittedSearchResults
        .filterNotNull()
        .cachedIn(lifecycleScope)
  }

  private var searchQuery by mutableStateOf(TextFieldValue(""))
  private var showProgress by mutableStateOf(false)
  private var noPatientsInFacilityName by mutableStateOf<String?>(null)
  private var showNoSearchResults by mutableStateOf(false)
  private var showResults by mutableStateOf(true)
  private var hasSubmittedSearchResults by mutableStateOf(false)
  private var requestKeyboard by mutableStateOf(false)

  private val blankScannedQrCodeResults = PublishSubject.create<UiEvent>()

  override fun defaultModel() = InstantSearchModel.create(screenKey.additionalIdentifier, screenKey.initialSearchQuery)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenInstantSearchBinding.inflate(layoutInflater, container, false)

  override fun events() = Observable
      .mergeArray(
          searchQueryChanges(),
          composeUiEvents,
          blankScannedQrCodeResults,
          loadStateChanges,
          lifecycleEvents
      )
      .compose(RequestPermissions(runtimePermissions, screenResults.streamResults().ofType()))
      .compose(ReportAnalyticsEvents())
      .cast<InstantSearchEvent>()

  override fun createUpdate() = InstantSearchUpdate(
      isSharedHealthRecordEnabled = features.isEnabled(SharedHealthRecord)
  )

  override fun createInit() = InstantSearchInit(
      isSharedHealthRecordEnabled = features.isEnabled(SharedHealthRecord)
  )

  override fun createEffectHandler(viewEffectsConsumer: Consumer<InstantSearchViewEffect>) = effectHandlerFactory.create(
      viewEffectsConsumer = viewEffectsConsumer
  ).build()

  override fun uiRenderer() = InstantSearchUiRenderer(this)

  override fun viewEffectHandler() = InstantSearchViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setFragmentResultListener(BlankScannedQrCode) { _, result ->
      if (result is Succeeded) {
        val scannedQrCodeResult = ScannedQrCodeSheet.blankScannedQrCodeResult(result)
        blankScannedQrCodeResults.onNext(BlankScannedQrCodeResultReceived(scannedQrCodeResult))
      }
    }
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    val allowedCharacters = getString(R.string.instantsearch_allowed_characters)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          val lazySearchResults = searchResults.collectAsLazyPagingItems()

          if (hasSubmittedSearchResults) {
            LaunchedEffect(lazySearchResults) {
              snapshotFlow { lazySearchResults.loadState to lazySearchResults.itemCount }
                  .collect { (loadStates, itemCount) ->
                    loadStateChanges.onNext(SearchResultsLoadStateChanged(searchProgressState(loadStates, itemCount)))
                  }
            }
          }

          InstantSearchScreenView(
              searchQuery = searchQuery,
              allowedCharacters = allowedCharacters,
              showProgress = showProgress,
              noPatientsInFacilityName = noPatientsInFacilityName,
              showNoSearchResults = showNoSearchResults,
              showResults = showResults,
              searchResults = lazySearchResults,
              requestKeyboard = requestKeyboard,
              ageOf = { it.estimateAge(userClock) },
              formatDate = { dateTimeFormatter.format(it) },
              onKeyboardRequested = { requestKeyboard = false },
              onBackClick = { router.pop() },
              onSearchQueryChange = ::updateSearchQuery,
              onScanIdClick = { composeUiEvents.onNext(OpenQrCodeScannerClicked()) },
              onSearchResultClick = { composeUiEvents.onNext(SearchResultClicked(it)) },
              onRegisterNewPatientClick = { composeUiEvents.onNext(RegisterNewPatientClicked) }
          )
        }
      }
    }
  }

  override fun onStart() {
    super.onStart()
    lifecycleEvents.onNext(InstantSearchScreenShown)
  }

  override fun onResume() {
    super.onResume()
    lightStatusBar(enabled = true)
  }

  override fun onStop() {
    lightStatusBar(enabled = false)
    super.onStop()
  }

  override fun showAllPatients(patients: PagingData<PatientSearchResult>, facility: Facility) {
    submitSearchResults(InstantSearchResultsItemType.from(
        patientSearchResults = patients,
        currentFacility = facility,
        searchQuery = null,
        isPatientReassignmentFeatureEnabled = features.isEnabled(PatientReassignment),
    ))
  }

  override fun showPatientsSearchResults(
      patients: PagingData<PatientSearchResult>,
      facility: Facility,
      searchQuery: String
  ) {
    submitSearchResults(InstantSearchResultsItemType.from(
        patientSearchResults = patients,
        currentFacility = facility,
        searchQuery = searchQuery,
        isPatientReassignmentFeatureEnabled = features.isEnabled(PatientReassignment),
    ))
  }

  override fun openPatientSummary(patientId: UUID) {
    router.push(PatientSummaryScreenKey(
        patientUuid = patientId,
        intention = OpenIntention.ViewExistingPatient,
        screenCreatedTimestamp = Instant.now(utcClock)
    ))
  }

  override fun openLinkIdWithPatientScreen(patientId: UUID, identifier: Identifier) {
    router.push(PatientSummaryScreenKey(
        patientUuid = patientId,
        intention = OpenIntention.LinkIdWithPatient(identifier),
        screenCreatedTimestamp = Instant.now(utcClock)
    ))
  }

  override fun openScannedQrCodeSheet(identifier: Identifier) {
    router.pushExpectingResult(BlankScannedQrCode, ScannedQrCodeSheet.Key(identifier))
  }

  override fun openPatientEntryScreen(facility: Facility) {
    router.push(AlertFacilityChangeSheet.Key(
        currentFacilityName = facility.name,
        continuation = Continuation.ContinueToScreen(PatientEntryScreen.Key())
    ))
  }

  override fun showKeyboard() {
    requestKeyboard = true
  }

  override fun openQrCodeScanner() {
    router.push(ScanSimpleIdScreenKey(OpenedFrom.InstantSearchScreen))
  }

  override fun prefillSearchQuery(initialSearchQuery: String) {
    updateSearchQuery(TextFieldValue(text = initialSearchQuery, selection = TextRange(initialSearchQuery.length)))
  }

  override fun showProgress() {
    showProgress = true
  }

  override fun hideProgress() {
    showProgress = false
  }

  override fun showNoPatientsInFacility(facilityName: String) {
    noPatientsInFacilityName = facilityName
  }

  override fun hideNoPatientsInFacility() {
    noPatientsInFacilityName = null
  }

  override fun showNoSearchResults() {
    showNoSearchResults = true
  }

  override fun hideNoSearchResults() {
    showNoSearchResults = false
  }

  override fun showResults() {
    showResults = true
  }

  override fun hideResults() {
    showResults = false
  }

  private fun submitSearchResults(searchResults: PagingData<InstantSearchResultsItemType>) {
    submittedSearchResults.value = searchResults
    hasSubmittedSearchResults = true
  }

  private fun updateSearchQuery(newSearchQuery: TextFieldValue) {
    val hasTextChanged = newSearchQuery.text != searchQuery.text
    searchQuery = newSearchQuery
    if (hasTextChanged) {
      searchQueryTextChanges.onNext(newSearchQuery.text)
    }
  }

  private fun searchProgressState(loadStates: CombinedLoadStates, itemCount: Int): InstantSearchProgressState {
    val isLoading = loadStates.refresh is Loading
    val endOfPaginationReached = loadStates.append.endOfPaginationReached
    val showNoSearchResults = !isLoading && endOfPaginationReached && itemCount == 0

    return when {
      isLoading -> IN_PROGRESS
      showNoSearchResults -> NO_RESULTS
      else -> DONE
    }
  }

  private fun searchQueryChanges(): Observable<UiEvent> {
    return searchQueryTextChanges
        .debounce(500, TimeUnit.MILLISECONDS)
        .map { searchQuery -> SearchQueryChanged(searchQuery.trim()) }
  }

  interface Injector {
    fun inject(target: InstantSearchScreen)
  }

  @Parcelize
  private object BlankScannedQrCode : Parcelable
}
