package org.simple.clinic.settings.changelanguage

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
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenChangeLanguageBinding
import org.simple.clinic.di.injector
import org.simple.clinic.main.TheActivity
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.settings.Language
import org.simple.clinic.settings.changelanguage.compose.ChangeLanguageScreenView
import org.simple.clinic.util.lightStatusBar
import javax.inject.Inject

class ChangeLanguageScreen : BaseScreen<
    ChangeLanguageScreen.Key,
    ScreenChangeLanguageBinding,
    ChangeLanguageModel,
    ChangeLanguageEvent,
    ChangeLanguageEffect,
    ChangeLanguageViewEffect>(), ChangeLanguageUi, UiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: ChangeLanguageEffectHandler.Factory

  private val composeView
    get() = binding.composeView

  private val composeUiEvents = PublishSubject.create<ChangeLanguageEvent>()

  private var languages by mutableStateOf(emptyList<ChangeLanguageListItem>())
  private var isDoneButtonEnabled by mutableStateOf(false)

  override fun defaultModel() = ChangeLanguageModel.FETCHING_LANGUAGES

  override fun createInit() = ChangeLanguageInit()

  override fun createUpdate() = ChangeLanguageUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<ChangeLanguageViewEffect>) =
      effectHandlerFactory.create(viewEffectsConsumer).build()

  override fun viewEffectHandler() = ChangeLanguageViewEffectHandler(this)

  override fun uiRenderer() = ChangeLanguageUiRenderer(this)

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<ChangeLanguageEvent>()

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenChangeLanguageBinding.inflate(layoutInflater, container, false)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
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
          ChangeLanguageScreenView(
              languages = languages,
              isDoneButtonEnabled = isDoneButtonEnabled,
              onBackClick = { router.pop() },
              onLanguageClick = { composeUiEvents.onNext(SelectLanguageEvent(it)) },
              onDoneClick = { composeUiEvents.onNext(SaveCurrentLanguageEvent) }
          )
        }
      }
    }
  }

  override fun displayLanguages(supportedLanguages: List<Language>, selectedLanguage: Language?) {
    languages = ChangeLanguageListItem.from(supportedLanguages, selectedLanguage)
  }

  override fun setDoneButtonDisabled() {
    isDoneButtonEnabled = false
  }

  override fun setDoneButtonEnabled() {
    isDoneButtonEnabled = true
  }

  override fun goBackToPreviousScreen() {
    router.pop()
  }

  override fun restartActivity() {
    // We are setting `isFreshAuthentication` as true to prevent from showing app lock screen
    // after restarting `TheActivity`
    startActivity(TheActivity.newIntent(requireContext(), isFreshAuthentication = true))
    requireActivity().finish()
  }

  interface Injector {
    fun inject(target: ChangeLanguageScreen)
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Language Selection"
  ) : ScreenKey() {

    override fun instantiateFragment() = ChangeLanguageScreen()
  }
}
