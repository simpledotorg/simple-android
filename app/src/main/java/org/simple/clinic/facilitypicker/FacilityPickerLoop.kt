package org.simple.clinic.facilitypicker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.facility.Facility
import org.simple.clinic.facility.change.FacilityListItem
import org.simple.clinic.mobius.MobiusDelegate
import org.simple.clinic.util.unsafeLazy

class FacilityPickerLoop @AssistedInject constructor(
    private val effectHandlerFactory: FacilityPickerEffectHandler.Factory,
    private val uiRendererFactory: FacilityPickerUiRenderer.Factory,
    private val config: FacilityPickerConfig,
    @Assisted private val pickFrom: PickFrom
) : FacilityPickerUi, FacilityPickerUiActions {

  @AssistedFactory
  interface Factory {
    fun create(pickFrom: PickFrom): FacilityPickerLoop
  }

  var searchQuery by mutableStateOf("")
    private set

  var showProgress by mutableStateOf(false)
    private set

  var facilityItems by mutableStateOf<List<FacilityListItem>>(emptyList())
    private set

  var onFacilitySelected: (Facility) -> Unit = {}

  private val searchQueryChanges = BehaviorSubject.createDefault("")
  private val facilityClicks = PublishSubject.create<Facility>()

  private val events: Observable<FacilityPickerEvent> by unsafeLazy {
    Observable
        .merge(
            searchQueryChanges.map(::SearchQueryChanged),
            facilityClicks.map(::FacilityClicked)
        )
        .compose(ReportAnalyticsEvents())
        .cast<FacilityPickerEvent>()
  }

  private val delegate: MobiusDelegate<FacilityPickerModel, FacilityPickerEvent, FacilityPickerEffect> by unsafeLazy {
    val uiRenderer = uiRendererFactory.create(this)

    MobiusDelegate.forView(
        events = events,
        defaultModel = FacilityPickerModel.create().queryChanged(searchQuery),
        update = FacilityPickerUpdate(pickFrom),
        effectHandler = effectHandlerFactory.inject(this).build(),
        init = FacilityPickerInit(pickFrom, config),
        modelUpdateListener = uiRenderer::render
    )
  }

  fun start() {
    delegate.start()
  }

  fun stop() {
    delegate.stop()
  }

  fun onSearchQueryChange(query: String) {
    if (query == searchQuery) return

    searchQuery = query
    searchQueryChanges.onNext(query)
  }

  fun onFacilityClick(facility: Facility) {
    facilityClicks.onNext(facility)
  }

  override fun showProgressIndicator() {
    showProgress = true
  }

  override fun hideProgressIndicator() {
    showProgress = false
  }

  override fun updateFacilities(facilityItems: List<FacilityListItem>) {
    this.facilityItems = facilityItems
  }

  override fun dispatchSelectedFacility(facility: Facility) {
    onFacilitySelected(facility)
  }
}
