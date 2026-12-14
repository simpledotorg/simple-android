package org.simple.clinic.login.pin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenLoginPinBinding
import org.simple.clinic.di.injector
import org.simple.clinic.login.pin.compose.LoginPinScreenView
import org.simple.clinic.main.TheActivity
import org.simple.clinic.navigation.v2.HandlesBack
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.security.di.Method
import org.simple.clinic.security.pin.PinEntryEffectHandler
import org.simple.clinic.security.pin.compose.PinEntryCard
import org.simple.clinic.security.pin.verification.LoginPinServerVerificationMethod.UserData
import org.simple.clinic.security.pin.verification.PinVerificationMethod
import org.simple.clinic.user.OngoingLoginEntry
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.disableAnimations
import org.simple.clinic.util.finishWithoutAnimations
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class LoginPinScreen : BaseScreen<
    LoginPinScreenKey,
    ScreenLoginPinBinding,
    LoginPinModel,
    LoginPinEvent,
    LoginPinEffect,
    LoginPinViewEffect>(), LoginPinScreenUi, UiActions, HandlesBack {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandler: LoginPinEffectHandler.Factory

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var pinEntryEffectHandlerFactory: PinEntryEffectHandler.Factory

  @Inject
  lateinit var verificationMethods: Map<Method, @JvmSuppressWildcards PinVerificationMethod>

  @Inject
  lateinit var utcClock: UtcClock

  private val composeView
    get() = binding.composeView

  private val backClicks = PublishSubject.create<PinBackClicked>()
  private val pinAuthenticatedData = PublishSubject.create<UserData>()

  private var phoneNumberState by mutableStateOf("")

  override fun defaultModel() = LoginPinModel.create()

  override fun uiRenderer() = LoginPinUiRenderer(this)

  override fun viewEffectHandler() = LoginPinViewEffectHandler(this)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenLoginPinBinding.inflate(layoutInflater, container, false)

  override fun events() = Observable
      .mergeArray(
          pinAuthentications(),
          backClicks
      )
      .compose(ReportAnalyticsEvents())
      .cast<LoginPinEvent>()

  override fun createUpdate() = LoginPinUpdate()

  override fun createInit() = LoginPinInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<LoginPinViewEffect>) = effectHandler
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          LoginPinScreenView(
              phoneNumber = phoneNumberState,
              onBackClick = { backClicks.onNext(PinBackClicked) },
              pinEntryCard = { modifier ->
                PinEntryCard(
                    modifier = modifier,
                    effectHandlerFactory = pinEntryEffectHandlerFactory,
                    pinVerificationMethod = verificationMethods.getValue(Method.LoginPinOnServer),
                    clock = utcClock,
                    showForgotPinButton = false,
                    onForgotPinClick = {},
                    onPinAuthenticated = { pinAuthenticatedData.onNext(it as UserData) }
                )
              }
          )
        }
      }
    }
  }

  private fun pinAuthentications(): Observable<UiEvent> {
    return pinAuthenticatedData
        .map(::mapUserDataToLoginEntry)
        .map(::LoginPinAuthenticated)
  }

  private fun mapUserDataToLoginEntry(userData: UserData): OngoingLoginEntry {
    return OngoingLoginEntry(
        uuid = userData.uuid,
        fullName = userData.fullName,
        phoneNumber = userData.phoneNumber,
        pin = userData.pin,
        pinDigest = userData.pinDigest,
        registrationFacilityUuid = userData.registrationFacilityUuid,
        status = userData.status,
        createdAt = userData.createdAt,
        updatedAt = userData.updatedAt,
        teleconsultPhoneNumber = userData.teleconsultPhoneNumber,
        capabilities = userData.capabilities
    )
  }

  override fun onBackPressed(): Boolean {
    backClicks.onNext(PinBackClicked)
    return true
  }

  override fun showPhoneNumber(phoneNumber: String) {
    phoneNumberState = phoneNumber
  }

  override fun openHomeScreen() {
    val intent = TheActivity
        .newIntent(activity, isFreshAuthentication = true)
        .disableAnimations()

    activity.startActivity(intent)
    activity.finishWithoutAnimations()
  }

  override fun goBackToRegistrationScreen() {
    router.pop()
  }

  interface Injector {
    fun inject(target: LoginPinScreen)
  }
}
