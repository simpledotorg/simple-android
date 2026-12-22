package org.simple.clinic.scheduleappointment.facilityselection

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenSelectFacilityBinding
import org.simple.clinic.di.injector
import org.simple.clinic.facility.Facility
import org.simple.clinic.facilitypicker.FacilityPicker
import org.simple.clinic.facilitypicker.FacilityPickerLoop
import org.simple.clinic.facilitypicker.PickFrom
import org.simple.clinic.feature.Features
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.util.lightStatusBar
import org.simple.clinic.widgets.UiEvent
import java.util.Locale
import javax.inject.Inject

class FacilitySelectionScreen :
    BaseScreen<
        FacilitySelectionScreen.Key,
        ScreenSelectFacilityBinding,
        FacilitySelectionModel,
        FacilitySelectionEvent,
        FacilitySelectionEffect,
        FacilitySelectionViewEffect>(),
    FacilitySelectionUi,
    FacilitySelectionUiActions {

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var effectHandlerFactory: FacilitySelectionEffectHandler.Factory

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var facilityPickerLoopFactory: FacilityPickerLoop.Factory

  private val composeView
    get() = binding.composeView

  private val facilityClicks = PublishSubject.create<UiEvent>()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    requireContext().injector<Injector>().inject(this)
  }

  override fun onResume() {
    super.onResume()
    lightStatusBar(enabled = true)
  }

  override fun onStop() {
    lightStatusBar(enabled = false)
    super.onStop()
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          FacilityPicker(
              loopFactory = facilityPickerLoopFactory,
              pickFrom = PickFrom.AllFacilities,
              onFacilitySelected = { facilityClicks.onNext(FacilitySelected(it)) },
              onBackClick = { router.pop() }
          )
        }
      }
    }
  }

  override fun sendSelectedFacility(selectedFacility: Facility) {
    router.popWithResult(Succeeded(SelectedFacility(selectedFacility)))
  }

  override fun defaultModel() = FacilitySelectionModel()

  override fun uiRenderer() = FacilitySelectionUiRenderer(this)

  override fun events(): Observable<FacilitySelectionEvent> {
    return facilityClicks
        .compose(ReportAnalyticsEvents())
        .cast()
  }

  override fun createUpdate() = FacilitySelectionUpdate()

  override fun createInit() = FacilitySelectionInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<FacilitySelectionViewEffect>) = effectHandlerFactory.create(viewEffectsConsumer).build()

  override fun viewEffectHandler() = FacilitySelectionViewEffectHandler(this)

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ): ScreenSelectFacilityBinding {
    return ScreenSelectFacilityBinding.inflate(layoutInflater, container, false)
  }

  @Parcelize
  class Key(
      override val analyticsName: String = "Select Facility"
  ) : ScreenKey() {

    override fun instantiateFragment() = FacilitySelectionScreen()
  }

  interface Injector {
    fun inject(target: FacilitySelectionScreen)
  }

  @Parcelize
  data class SelectedFacility(val facility: Facility) : Parcelable
}
