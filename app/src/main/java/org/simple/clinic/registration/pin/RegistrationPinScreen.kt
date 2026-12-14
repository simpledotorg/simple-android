package org.simple.clinic.registration.pin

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
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.SECURITY_PIN_LENGTH
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenRegistrationPinBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.registration.confirmpin.RegistrationConfirmPinScreenKey
import org.simple.clinic.registration.pin.compose.RegistrationPinScreenView
import org.simple.clinic.user.OngoingRegistrationEntry
import javax.inject.Inject

class RegistrationPinScreen :
    BaseScreen<
        RegistrationPinScreenKey,
        ScreenRegistrationPinBinding,
        RegistrationPinModel,
        RegistrationPinEvent,
        RegistrationPinEffect,
        RegistrationPinViewEffect>(),
    RegistrationPinUi,
    RegistrationPinUiActions {

  private val composeView
    get() = binding.composeView

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: RegistrationPinEffectHandler.Factory

  private val pinTextChanges = PublishSubject.create<String>()
  private val imeDoneClicks = PublishSubject.create<RegistrationPinDoneClicked>()

  private var pin by mutableStateOf("")
  private var errorMessage by mutableStateOf<String?>(null)

  override fun events() = Observable
      .merge(
          pinTextChanges(),
          doneClicks()
      )
      .compose(ReportAnalyticsEvents())
      .cast<RegistrationPinEvent>()

  override fun createUpdate() = RegistrationPinUpdate(requiredPinLength = SECURITY_PIN_LENGTH)

  override fun createInit() = RegistrationPinInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<RegistrationPinViewEffect>) = effectHandlerFactory
      .create(
          viewEffectsConsumer = viewEffectsConsumer
      )
      .build()

  override fun defaultModel() = RegistrationPinModel.create(screenKey.registrationEntry)

  override fun uiRenderer() = RegistrationPinUiRenderer(this)

  override fun viewEffectHandler() = RegistrationPinViewEffectHandler(this)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenRegistrationPinBinding.inflate(layoutInflater, container, false)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    pin = ""

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          RegistrationPinScreenView(
              pin = pin,
              pinLength = SECURITY_PIN_LENGTH,
              errorMessage = errorMessage,
              onPinChange = ::updatePin,
              onBackClick = { router.pop() },
              onDoneClick = { imeDoneClicks.onNext(RegistrationPinDoneClicked()) }
          )
        }
      }
    }
  }

  private fun updatePin(newPin: String) {
    pin = newPin
    pinTextChanges.onNext(newPin)
  }

  private fun pinTextChanges() =
      pinTextChanges
          .map(::RegistrationPinTextChanged)

  private fun doneClicks(): Observable<RegistrationPinDoneClicked> {
    val pinAutoSubmits = pinTextChanges
        .filter { it.length == SECURITY_PIN_LENGTH }
        .map { RegistrationPinDoneClicked() }

    return imeDoneClicks.mergeWith(pinAutoSubmits)
  }

  override fun showIncompletePinError() {
    errorMessage = getString(R.string.registrationpin_error_incomplete_pin)
  }

  override fun hideIncompletePinError() {
    errorMessage = null
  }

  override fun openRegistrationConfirmPinScreen(registrationEntry: OngoingRegistrationEntry) {
    router.push(RegistrationConfirmPinScreenKey(registrationEntry))
  }

  interface Injector {
    fun inject(target: RegistrationPinScreen)
  }
}
