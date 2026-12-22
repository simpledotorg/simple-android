package org.simple.clinic.registration.confirmpin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.SECURITY_PIN_LENGTH
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenRegistrationConfirmPinBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.registration.confirmpin.compose.RegistrationConfirmPinScreenView
import org.simple.clinic.registration.location.RegistrationLocationPermissionScreen
import org.simple.clinic.registration.pin.RegistrationPinScreenKey
import org.simple.clinic.user.OngoingRegistrationEntry
import org.simple.clinic.widgets.hideKeyboard
import javax.inject.Inject

class RegistrationConfirmPinScreen :
    BaseScreen<
        RegistrationConfirmPinScreenKey,
        ScreenRegistrationConfirmPinBinding,
        RegistrationConfirmPinModel,
        RegistrationConfirmPinEvent,
        RegistrationConfirmPinEffect,
        RegistrationConfirmPinViewEffect>(),
    RegistrationConfirmPinUi,
    RegistrationConfirmPinUiActions {

  private val composeView
    get() = binding.composeView

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: RegistrationConfirmPinEffectHandler.Factory

  private val confirmPinTextChanges = PublishSubject.create<String>()
  private val resetPinClicks = PublishSubject.create<RegistrationResetPinClicked>()
  private val imeDoneClicks = PublishSubject.create<RegistrationConfirmPinDoneClicked>()

  private var confirmPin by mutableStateOf("")
  private var showPinMismatchError by mutableStateOf(false)

  override fun defaultModel() = RegistrationConfirmPinModel.create(screenKey.registrationEntry)

  override fun uiRenderer() = RegistrationConfirmPinUiRenderer(this)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenRegistrationConfirmPinBinding.inflate(layoutInflater, container, false)

  override fun events() = Observable
      .merge(
          confirmPinTextChanges(),
          resetPinClicks,
          doneClicks()
      )
      .compose(ReportAnalyticsEvents())
      .cast<RegistrationConfirmPinEvent>()

  override fun createUpdate() = RegistrationConfirmPinUpdate()

  override fun createInit() = RegistrationConfirmPinInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<RegistrationConfirmPinViewEffect>) =
      effectHandlerFactory.create(
          viewEffectsConsumer = viewEffectsConsumer
      ).build()

  override fun viewEffectHandler() = RegistrationConfirmPinViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  companion object {
    private const val KEY_CONFIRM_PIN = "registration_confirm_pin"
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (savedInstanceState != null) {
      confirmPin = savedInstanceState.getString(KEY_CONFIRM_PIN).orEmpty()
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_CONFIRM_PIN, confirmPin)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          RegistrationConfirmPinScreenView(
              confirmPin = confirmPin,
              pinLength = SECURITY_PIN_LENGTH,
              showPinMismatchError = showPinMismatchError,
              onConfirmPinChange = ::updateConfirmPin,
              onBackClick = { router.pop() },
              onDoneClick = { imeDoneClicks.onNext(RegistrationConfirmPinDoneClicked()) },
              onResetPinClick = { resetPinClicks.onNext(RegistrationResetPinClicked()) }
          )
        }
      }
    }
  }

  private fun updateConfirmPin(newConfirmPin: String) {
    confirmPin = newConfirmPin
    confirmPinTextChanges.onNext(newConfirmPin)
  }

  private fun confirmPinTextChanges() =
      Observable
          .defer { confirmPinTextChanges.startWith(confirmPin) }
          .map(::RegistrationConfirmPinTextChanged)

  private fun doneClicks(): Observable<RegistrationConfirmPinDoneClicked> {
    val pinAutoSubmits = confirmPinTextChanges
        .filter { it.length == SECURITY_PIN_LENGTH }
        .map { RegistrationConfirmPinDoneClicked() }

    return imeDoneClicks.mergeWith(pinAutoSubmits)
  }

  override fun showPinMismatchError() {
    showPinMismatchError = true
  }

  override fun clearPin() {
    updateConfirmPin("")
  }

  override fun openFacilitySelectionScreen(entry: OngoingRegistrationEntry) {
    binding.root.hideKeyboard()
    router.push(RegistrationLocationPermissionScreen.Key(entry))
  }

  override fun goBackToPinScreen(entry: OngoingRegistrationEntry) {
    router.replaceKeyOfSameType(RegistrationPinScreenKey(entry))
  }

  interface Injector {
    fun inject(target: RegistrationConfirmPinScreen)
  }
}
