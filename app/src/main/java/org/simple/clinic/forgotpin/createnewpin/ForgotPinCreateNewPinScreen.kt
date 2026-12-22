package org.simple.clinic.forgotpin.createnewpin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenForgotpinCreatepinBinding
import org.simple.clinic.di.injector
import org.simple.clinic.forgotpin.compose.ForgotPinCreateNewPinScreenView
import org.simple.clinic.forgotpin.confirmpin.ForgotPinConfirmPinScreen
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.widgets.hideKeyboard
import javax.inject.Inject

class ForgotPinCreateNewPinScreen : BaseScreen<
    ForgotPinCreateNewPinScreen.Key,
    ScreenForgotpinCreatepinBinding,
    ForgotPinCreateNewModel,
    ForgotPinCreateNewEvent,
    ForgotPinCreateNewEffect,
    ForgotPinCreateNewViewEffect>(), ForgotPinCreateNewPinUi, UiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: ForgotPinCreateNewEffectHandler.Factory

  private val composeView
    get() = binding.composeView

  private val pinTextChanges = PublishSubject.create<String>()
  private val pinSubmits = PublishSubject.create<Unit>()

  private var userName by mutableStateOf("")
  private var facilityName by mutableStateOf("")
  private var pin by mutableStateOf("")
  private var showInvalidPinError by mutableStateOf(false)
  private var requestKeyboard by mutableStateOf(false)

  override fun defaultModel() = ForgotPinCreateNewModel.create()

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenForgotpinCreatepinBinding.inflate(layoutInflater, container, false)

  override fun createUpdate() = ForgotPinCreateNewUpdate()

  override fun createInit() = ForgotPinCreateNewInit()

  override fun events(): Observable<ForgotPinCreateNewEvent> {
    return Observable
        .merge(
            pinTextChanges(),
            pinSubmitClicked()
        )
        .compose(ReportAnalyticsEvents())
        .cast<ForgotPinCreateNewEvent>()
  }

  override fun createEffectHandler(viewEffectsConsumer: Consumer<ForgotPinCreateNewViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun uiRenderer() = ForgotPinCreateNewUiRenderer(this)

  override fun viewEffectHandler() = ForgotPinCreateNewViewEffectHandler(uiActions = this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  companion object {
    private const val KEY_PIN = "forgot_pin_new_pin"
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (savedInstanceState != null) {
      pin = savedInstanceState.getString(KEY_PIN).orEmpty()
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_PIN, pin)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    requestKeyboard = true

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          ForgotPinCreateNewPinScreenView(
              userName = userName,
              facilityName = facilityName,
              pin = pin,
              showInvalidPinError = showInvalidPinError,
              requestKeyboard = requestKeyboard,
              onKeyboardRequested = { requestKeyboard = false },
              onPinChange = ::updatePin,
              onPinSubmit = { pinSubmits.onNext(Unit) }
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
          .startWith(Observable.fromCallable { pin })
          .map { ForgotPinCreateNewPinTextChanged(it) }

  private fun pinSubmitClicked() =
      pinSubmits
          .map { ForgotPinCreateNewPinSubmitClicked }

  override fun showUserName(name: String) {
    userName = name
  }

  override fun showFacility(name: String) {
    facilityName = name
  }

  override fun showInvalidPinError() {
    showInvalidPinError = true
  }

  override fun showConfirmPinScreen(pin: String) {
    composeView.hideKeyboard()
    router.push(ForgotPinConfirmPinScreen.Key(pin))
  }

  override fun hideInvalidPinError() {
    showInvalidPinError = false
  }

  interface Injector {
    fun inject(target: ForgotPinCreateNewPinScreen)
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Forgot PIN Create New PIN"
  ) : ScreenKey() {
    override fun instantiateFragment(): Fragment = ForgotPinCreateNewPinScreen()
  }
}
