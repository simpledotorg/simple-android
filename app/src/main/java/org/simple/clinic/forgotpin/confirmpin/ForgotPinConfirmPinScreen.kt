package org.simple.clinic.forgotpin.confirmpin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenForgotpinConfirmpinBinding
import org.simple.clinic.di.injector
import org.simple.clinic.forgotpin.compose.ForgotPinConfirmPinScreenView
import org.simple.clinic.home.HomeScreenKey
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.widgets.hideKeyboard
import javax.inject.Inject

class ForgotPinConfirmPinScreen : BaseScreen<
    ForgotPinConfirmPinScreen.Key,
    ScreenForgotpinConfirmpinBinding,
    ForgotPinConfirmPinModel,
    ForgotPinConfirmPinEvent,
    ForgotPinConfirmPinEffect,
    ForgotPinConfirmPinViewEffect>(), ForgotPinConfirmPinUi, ForgotPinConfirmPinUiActions {

  @Inject
  lateinit var effectHandlerFactory: ForgotPinConfirmPinEffectHandler.Factory

  @Inject
  lateinit var router: Router

  private val composeView
    get() = binding.composeView

  private val pinTextChanges = PublishSubject.create<String>()
  private val pinSubmits = PublishSubject.create<Unit>()

  private var userName by mutableStateOf("")
  private var facilityName by mutableStateOf("")
  private var pin by mutableStateOf("")
  private var errorMessage by mutableStateOf<Int?>(null)
  private var showProgress by mutableStateOf(false)
  private var requestKeyboard by mutableStateOf(false)

  override fun defaultModel() = ForgotPinConfirmPinModel.create(previousPin = screenKey.enteredPin)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenForgotpinConfirmpinBinding.inflate(layoutInflater, container, false)

  override fun events(): Observable<ForgotPinConfirmPinEvent> {
    return Observable
        .merge(
            pinSubmits(),
            pinTextChanges()
        )
        .compose(ReportAnalyticsEvents())
        .cast()
  }

  override fun createUpdate() = ForgotPinConfirmPinUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<ForgotPinConfirmPinViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun createInit() = ForgotPinConfirmPinInit()

  override fun uiRenderer() = ForgotPinConfirmPinUiRenderer(this)

  override fun viewEffectHandler() = ForgotPinConfirmPinViewEffectHandler(uiActions = this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  companion object {
    private const val KEY_PIN = "forgot_pin_confirm_pin"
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
          ForgotPinConfirmPinScreenView(
              userName = userName,
              facilityName = facilityName,
              pin = pin,
              errorMessage = errorMessage,
              showProgress = showProgress,
              requestKeyboard = requestKeyboard,
              onKeyboardRequested = { requestKeyboard = false },
              onBackClick = ::goBack,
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

  private fun pinSubmits() =
      pinSubmits
          .map { ForgotPinConfirmPinSubmitClicked(pin) }

  private fun pinTextChanges() =
      pinTextChanges
          .startWith(Observable.fromCallable { pin })
          .map { ForgotPinConfirmPinTextChanged(it) }

  override fun showUserName(name: String) {
    userName = name
  }

  override fun showFacility(name: String) {
    facilityName = name
  }

  private fun goBack() {
    router.pop()
  }

  override fun showPinMismatchedError() {
    showError(R.string.forgotpin_error_pin_mismatch)
  }

  override fun showUnexpectedError() {
    showError(R.string.api_unexpected_error)
  }

  override fun showNetworkError() {
    showError(R.string.api_network_error)
  }

  override fun hideError() {
    errorMessage = null
  }

  override fun showProgress() {
    showProgress = true
    composeView.hideKeyboard()
  }

  private fun hideProgress() {
    showProgress = false
  }

  override fun goToHomeScreen() {
    router.clearHistoryAndPush(HomeScreenKey)
  }

  private fun showError(@StringRes errorMessageResId: Int) {
    hideProgress()
    errorMessage = errorMessageResId
    requestKeyboard = true
  }

  interface Injector {
    fun inject(target: ForgotPinConfirmPinScreen)
  }

  @Parcelize
  data class Key(
      val enteredPin: String,
      override val analyticsName: String = "Forgot PIN Confirm PIN"
  ) : ScreenKey() {
    override fun instantiateFragment() = ForgotPinConfirmPinScreen()
  }
}
