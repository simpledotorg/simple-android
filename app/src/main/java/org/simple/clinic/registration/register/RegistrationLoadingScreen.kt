package org.simple.clinic.registration.register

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
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenRegistrationLoadingBinding
import org.simple.clinic.di.injector
import org.simple.clinic.main.TheActivity
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.registration.register.compose.RegistrationLoadingError
import org.simple.clinic.registration.register.compose.RegistrationLoadingScreenView
import org.simple.clinic.user.OngoingRegistrationEntry
import org.simple.clinic.util.disableAnimations
import org.simple.clinic.util.finishWithoutAnimations
import javax.inject.Inject

class RegistrationLoadingScreen : BaseScreen<
    RegistrationLoadingScreen.Key,
    ScreenRegistrationLoadingBinding,
    RegistrationLoadingModel,
    RegistrationLoadingEvent,
    RegistrationLoadingEffect,
    RegistrationLoadingViewEffect>(), RegistrationLoadingUi, RegistrationLoadingUiActions {

  private val composeView
    get() = binding.composeView

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: RegistrationLoadingEffectHandler.Factory

  private val retryClicks = PublishSubject.create<Unit>()

  private var error by mutableStateOf<RegistrationLoadingError?>(null)

  override fun events() = retryClicks()
      .compose(ReportAnalyticsEvents())
      .cast<RegistrationLoadingEvent>()

  override fun defaultModel() = RegistrationLoadingModel.create(screenKey.registrationEntry)

  override fun createInit() = RegistrationLoadingInit()

  override fun createUpdate() = RegistrationLoadingUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<RegistrationLoadingViewEffect>) = effectHandlerFactory
      .create(
          viewEffectsConsumer = viewEffectsConsumer
      )
      .build()

  override fun uiRenderer() = RegistrationLoadingUiRenderer(this)

  override fun viewEffectHandler() = RegistrationLoadingViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = ScreenRegistrationLoadingBinding
      .inflate(layoutInflater, container, false)

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          RegistrationLoadingScreenView(
              error = error,
              onBackClick = { router.pop() },
              onRetryClick = { retryClicks.onNext(Unit) }
          )
        }
      }
    }
  }

  private fun retryClicks() = retryClicks
      .map { RegisterErrorRetryClicked }
      .doAfterNext { showLoader() }

  override fun openHomeScreen() {
    val intent = TheActivity
        .newIntent(requireContext(), isFreshAuthentication = true)
        .disableAnimations()

    requireActivity().startActivity(intent)
    requireActivity().finishWithoutAnimations()
  }

  override fun showNetworkError() {
    error = RegistrationLoadingError(
        title = getString(R.string.registrationloader_error_internet_connection_title),
        message = null
    )
  }

  override fun showUnexpectedError() {
    error = RegistrationLoadingError(
        title = getString(R.string.registrationloader_error_unexpected_title),
        message = getString(R.string.registrationloader_error_unexpected_message)
    )
  }

  private fun showLoader() {
    error = null
  }

  interface Injector {
    fun inject(target: RegistrationLoadingScreen)
  }

  @Parcelize
  data class Key(
      val registrationEntry: OngoingRegistrationEntry,
      override val analyticsName: String = "Ongoing Registration"
  ) : ScreenKey() {

    override fun instantiateFragment() = RegistrationLoadingScreen()
  }
}
