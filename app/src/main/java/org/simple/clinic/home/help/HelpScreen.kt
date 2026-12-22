package org.simple.clinic.home.help

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.isVisible
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenHelpBinding
import org.simple.clinic.di.injector
import org.simple.clinic.home.help.compose.HelpScreenView
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class HelpScreen : BaseScreen<
    HelpScreen.Key,
    ScreenHelpBinding,
    HelpScreenModel,
    HelpScreenEvent,
    HelpScreenEffect,
    HelpScreenViewEffect>(), HelpScreenUi, HelpScreenUiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: HelpScreenEffectHandler.Factory

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private val composeView
    get() = binding.composeView

  private var webView: WebView? = null

  private var showWebView by mutableStateOf(true)
  private var showNoContent by mutableStateOf(true)
  private var showProgress by mutableStateOf(false)
  private var errorMessage by mutableIntStateOf(R.string.help_no_connection)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  @SuppressLint("SetJavaScriptEnabled")
  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    val webView = WebView(requireContext()).apply {
      settings.javaScriptEnabled = true
    }
    this.webView = webView

    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          HelpScreenView(
              showWebView = showWebView,
              showNoContent = showNoContent,
              showProgress = showProgress,
              errorMessage = errorMessage,
              onBackClick = { router.pop() },
              onTryAgainClick = { composeUiEvents.onNext(HelpScreenTryAgainClicked) },
              webView = { visible ->
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { webView },
                    update = { it.isVisible = visible }
                )
              }
          )
        }
      }
    }
  }

  override fun onDestroyView() {
    super.onDestroyView()
    webView = null
  }

  override fun defaultModel() = HelpScreenModel.create()

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = ScreenHelpBinding
      .inflate(layoutInflater, container, false)

  override fun createEffectHandler(viewEffectsConsumer: Consumer<HelpScreenViewEffect>) =
      effectHandlerFactory.create(viewEffectsConsumer = viewEffectsConsumer).build()

  override fun viewEffectHandler() = HelpScreenViewEffectHandler(this)

  override fun createInit() = HelpScreenInit()

  override fun createUpdate() = HelpScreenUpdate()

  override fun events(): Observable<HelpScreenEvent> {
    return composeUiEvents
        .compose(ReportAnalyticsEvents())
        .cast<HelpScreenEvent>()
  }

  override fun uiRenderer() = HelpScreenUiRenderer(this)

  override fun showHelp(html: String) {
    showWebView = true
    showProgress = false
    showNoContent = false
    webView?.loadDataWithBaseURL(null, html, "text/html", Charsets.UTF_8.name(), null)
  }

  override fun showNoHelpAvailable() {
    showWebView = false
    showProgress = false
    showNoContent = true
    webView?.loadUrl("about:blank")
  }

  override fun showLoadingView() {
    showProgress = true
    showNoContent = false
  }

  override fun showNetworkErrorMessage() {
    errorMessage = R.string.help_no_connection
  }

  override fun showUnexpectedErrorMessage() {
    errorMessage = R.string.help_something_went_wrong
  }

  interface Injector {
    fun inject(target: HelpScreen)
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Help"
  ) : ScreenKey() {

    override fun instantiateFragment() = HelpScreen()
  }
}
