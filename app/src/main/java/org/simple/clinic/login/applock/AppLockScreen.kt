package org.simple.clinic.login.applock

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spotify.mobius.functions.Consumer
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenAppLockBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.HandlesBack
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.security.di.Method
import org.simple.clinic.security.pin.PinEntryEffectHandler
import org.simple.clinic.security.pin.compose.PinEntryCard
import org.simple.clinic.security.pin.verification.PinVerificationMethod
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.applyStatusBarPadding
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class AppLockScreen : BaseScreen<
    AppLockScreenKey,
    ScreenAppLockBinding,
    AppLockModel,
    AppLockEvent,
    AppLockEffect,
    AppLockViewEffect>(), AppLockScreenUi, AppLockUiActions, HandlesBack {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var effectHandlerFactory: AppLockEffectHandler.Factory

  @Inject
  lateinit var pinEntryEffectHandlerFactory: PinEntryEffectHandler.Factory

  @Inject
  lateinit var verificationMethods: Map<Method, @JvmSuppressWildcards PinVerificationMethod>

  @Inject
  lateinit var utcClock: UtcClock

  private val appLockLogoContainer
    get() = binding.applockLogoContainer

  private val logoutButton
    get() = binding.logoutButton

  private val pinEntryCardView
    get() = binding.pinEntryCardView

  private val fullNameTextView
    get() = binding.fullNameTextView

  private val facilityTextView
    get() = binding.facilityTextView

  private val hotEvents = PublishSubject.create<AppLockEvent>()

  override fun defaultModel() = AppLockModel.create()

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenAppLockBinding.inflate(layoutInflater, container, false)

  override fun uiRenderer() = AppLockUiRenderer(this)

  override fun viewEffectHandler() = AppLockViewEffectHandler(this)

  override fun events() = hotEvents
      .cast<UiEvent>()
      .compose(ReportAnalyticsEvents())
      .cast<AppLockEvent>()

  override fun createUpdate() = AppLockUpdate()

  override fun createInit() = AppLockInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<AppLockViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    appLockLogoContainer.applyStatusBarPadding()
    logoutButton.setOnClickListener {
      Toast.makeText(context, "Work in progress", Toast.LENGTH_SHORT).show()
    }

    pinEntryCardView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          PinEntryCard(
              effectHandlerFactory = pinEntryEffectHandlerFactory,
              pinVerificationMethod = verificationMethods.getValue(Method.Local),
              clock = utcClock,
              showForgotPinButton = true,
              onForgotPinClick = { hotEvents.onNext(AppLockForgotPinClicked) },
              onPinAuthenticated = { hotEvents.onNext(AppLockPinAuthenticated) }
          )
        }
      }
    }
  }

  override fun onBackPressed(): Boolean {
    hotEvents.onNext(AppLockBackClicked)
    return true
  }

  override fun setUserFullName(fullName: String) {
    fullNameTextView.text = fullName
  }

  override fun setFacilityName(facilityName: String) {
    facilityTextView.text = facilityName
  }

  override fun restorePreviousScreen() {
    router.replaceHistory(screenKey.screenHistory)
  }

  override fun exitApp() {
    activity.finish()
  }

  override fun showConfirmResetPinDialog() {
    ConfirmResetPinDialog.show(activity.supportFragmentManager)
  }

  override fun showDataProtectionConsentDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.data_protection_consent_title)
        .setMessage(R.string.data_protection_consent_subtitle)
        .setPositiveButton(R.string.data_protection_consent_accept_button) { _, _ ->
          hotEvents.onNext(AcceptDataProtectionConsentClicked)
        }.setCancelable(false)
        .show()
  }

  interface Injector {
    fun inject(target: AppLockScreen)
  }
}
