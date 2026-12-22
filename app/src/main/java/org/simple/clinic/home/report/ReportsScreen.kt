package org.simple.clinic.home.report

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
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
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenReportBinding
import org.simple.clinic.di.injector
import org.simple.clinic.home.report.compose.ReportsScreenView
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.util.NestedScrollableHost
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class ReportsScreen : BaseScreen<
    ReportsScreen.Key,
    ScreenReportBinding,
    ReportsModel,
    ReportsEvent,
    ReportsEffect,
    Unit>(), ReportsUi {

  @Inject
  lateinit var effectHandler: ReportsEffectHandler

  private val webViewBackClicks = PublishSubject.create<UiEvent>()

  private val composeView
    get() = binding.composeView

  private var webView: WebView? = null
  private var webViewHost: NestedScrollableHost? = null

  private var showWebView by mutableStateOf(true)
  private var showNoReport by mutableStateOf(true)

  override fun defaultModel() = ReportsModel.create()

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenReportBinding.inflate(layoutInflater, container, false)

  override fun uiRenderer() = ReportsUiRenderer(this)

  override fun events() = Observable
      .mergeArray(webViewBackClicks)
      .compose(ReportAnalyticsEvents())
      .cast<ReportsEvent>()

  override fun createUpdate() = ReportsUpdate()

  override fun createInit() = ReportsInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<Unit>) = effectHandler.build()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  @SuppressLint("SetJavaScriptEnabled")
  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    val webView = WebView(requireContext()).apply {
      settings.javaScriptEnabled = true
      webViewClient = ReportsWebViewClient(
          backClicked = { webViewBackClicks.onNext(WebBackClicked) }
      )
    }
    val webViewHost = NestedScrollableHost(requireContext(), null).apply {
      addView(webView, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
    }
    this.webView = webView
    this.webViewHost = webViewHost

    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          ReportsScreenView(
              showWebView = showWebView,
              showNoReport = showNoReport,
              webView = { visible ->
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { webViewHost },
                    update = { webView.isVisible = visible }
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
    webViewHost = null
  }

  override fun showReport(html: String) {
    showWebview(true)
    webView?.loadDataWithBaseURL(null, html, "text/html", Charsets.UTF_8.name(), null)
  }

  override fun showNoReportsAvailable() {
    showWebview(false)
    webView?.loadUrl("about:blank")
  }

  private fun showWebview(isVisible: Boolean) {
    showWebView = isVisible
    showNoReport = isVisible.not()
  }

  fun handleBackPress(): Boolean {
    val webView = webView
    return if (webView != null && webView.canGoBack()) {
      webView.goBack()
      true
    } else {
      false
    }
  }

  interface Injector {
    fun inject(target: ReportsScreen)
  }

  @Parcelize
  class Key : ScreenKey() {

    override val analyticsName = "Reports"

    override fun instantiateFragment() = ReportsScreen()
  }
}
