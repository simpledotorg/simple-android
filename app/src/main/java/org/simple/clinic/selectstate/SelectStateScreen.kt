package org.simple.clinic.selectstate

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
import org.simple.clinic.appconfig.State
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenSelectStateBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.registration.phone.RegistrationPhoneScreenKey
import org.simple.clinic.selectstate.compose.SelectStateScreenView
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class SelectStateScreen : BaseScreen<
    SelectStateScreen.Key,
    ScreenSelectStateBinding,
    SelectStateModel,
    SelectStateEvent,
    SelectStateEffect,
    SelectStateViewEffect>(), SelectStateUi, SelectStateUiActions {

  @Inject
  lateinit var effectHandlerFactory: SelectStateEffectHandler.Factory

  @Inject
  lateinit var router: Router

  private val composeView
    get() = binding.composeView

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var showProgress by mutableStateOf(false)
  private var states by mutableStateOf<List<SelectableStateItem>?>(null)
  private var errorMessage by mutableStateOf<Int?>(null)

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
          SelectStateScreenView(
              showProgress = showProgress,
              states = states,
              errorMessage = errorMessage,
              onStateClick = { composeUiEvents.onNext(StateChanged(it)) },
              onRetryClick = { composeUiEvents.onNext(RetryButtonClicked) }
          )
        }
      }
    }
  }

  override fun defaultModel() = SelectStateModel.create()

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenSelectStateBinding.inflate(layoutInflater, container, false)

  override fun uiRenderer() = SelectStateUiRenderer(this)

  override fun viewEffectHandler() = SelectStateViewEffectHandler(this)

  override fun createInit() = SelectStateInit()

  override fun createUpdate() = SelectStateUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<SelectStateViewEffect>) =
      effectHandlerFactory
          .create(viewEffectsConsumer)
          .build()

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<SelectStateEvent>()

  override fun showStates(states: List<State>, selectedState: State?) {
    this.states = SelectableStateItem.from(states = states, selectedState = selectedState)
  }

  override fun hideStates() {
    states = null
  }

  override fun showNetworkErrorMessage() {
    errorMessage = R.string.select_state_networkerror
  }

  override fun showServerErrorMessage() {
    errorMessage = R.string.select_state_servererror
  }

  override fun showGenericErrorMessage() {
    errorMessage = R.string.select_state_genericerror
  }

  override fun hideErrorView() {
    errorMessage = null
  }

  override fun showProgress() {
    showProgress = true
  }

  override fun hideProgress() {
    showProgress = false
  }

  override fun goToRegistrationScreen() {
    router.push(RegistrationPhoneScreenKey())
  }

  override fun replaceCurrentScreenToRegistrationScreen() {
    router.replaceTop(RegistrationPhoneScreenKey())
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Select State Screen"
  ) : ScreenKey() {

    override fun instantiateFragment() = SelectStateScreen()
  }

  interface Injector {
    fun inject(target: SelectStateScreen)
  }
}
