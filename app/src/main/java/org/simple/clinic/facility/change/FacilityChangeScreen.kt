package org.simple.clinic.facility.change

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenFacilityChangeBinding
import org.simple.clinic.di.injector
import org.simple.clinic.facility.Facility
import org.simple.clinic.facility.change.confirm.ConfirmFacilityChangeSheet
import org.simple.clinic.facilitypicker.FacilityPicker
import org.simple.clinic.facilitypicker.FacilityPickerLoop
import org.simple.clinic.facilitypicker.PickFrom
import org.simple.clinic.feature.Features
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.activity.permissions.RuntimePermissions
import org.simple.clinic.util.lightStatusBar
import org.simple.clinic.util.setFragmentResultListener
import org.simple.clinic.widgets.UiEvent
import java.util.Locale
import javax.inject.Inject

class FacilityChangeScreen :
    BaseScreen<
        FacilityChangeScreen.Key,
        ScreenFacilityChangeBinding,
        FacilityChangeModel,
        FacilityChangeEvent,
        FacilityChangeEffect,
        FacilityChangeViewEffect>(),
    FacilityChangeUi,
    FacilityChangeUiActions {

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var runtimePermissions: RuntimePermissions

  @Inject
  lateinit var effectHandlerFactory: FacilityChangeEffectHandler.Factory

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var facilityPickerLoopFactory: FacilityPickerLoop.Factory

  private val facilityClicks = PublishSubject.create<UiEvent>()

  override fun defaultModel() = FacilityChangeModel.create()

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenFacilityChangeBinding.inflate(layoutInflater, container, false)

  override fun events() = facilityClicks
      .compose(ReportAnalyticsEvents())
      .cast<FacilityChangeEvent>()

  override fun createInit() = FacilityChangeInit()

  override fun createUpdate() = FacilityChangeUpdate()

  override fun uiRenderer() = FacilityChangeUiRenderer(this)

  override fun createEffectHandler(viewEffectsConsumer: Consumer<FacilityChangeViewEffect>) = effectHandlerFactory.create(viewEffectsConsumer).build()

  override fun viewEffectHandler() = FacilityChangeViewEffectHandler(this)

  private val composeView
    get() = binding.composeView

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setFragmentResultListener(ConfirmFacility) { _, result ->
      if (result is Succeeded) {
        val facilityChangeConfirmed = ConfirmFacilityChangeSheet.wasFacilityChanged(result)

        handleFacilityChangeConfirmed(facilityChangeConfirmed)
      }
    }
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
    setupUiComponents()
  }

  private fun handleFacilityChangeConfirmed(facilityChangeConfirmed: Boolean) {
    if (facilityChangeConfirmed)
      exitAfterChange()
    else
      goBack()
  }

  private fun setupUiComponents() {
    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          FacilityPicker(
              loopFactory = facilityPickerLoopFactory,
              pickFrom = PickFrom.InCurrentGroup,
              onFacilitySelected = { facilityClicks.onNext(FacilityChangeClicked(it)) },
              onBackClick = { router.pop() }
          )
        }
      }
    }
  }

  private fun exitAfterChange() {
    router.popWithResult(Succeeded(FacilityChanged))
  }

  override fun goBack() {
    router.pop()
  }

  override fun openConfirmationSheet(facility: Facility) {
    router.pushExpectingResult(ConfirmFacility, ConfirmFacilityChangeSheet.Key(facility))
  }

  @Parcelize
  class Key : ScreenKey() {

    override val analyticsName = "Change Facility"

    override fun instantiateFragment() = FacilityChangeScreen()
  }

  interface Injector {
    fun inject(target: FacilityChangeScreen)
  }

  @Parcelize
  object ConfirmFacility : Parcelable

  @Parcelize
  object FacilityChanged : Parcelable
}
