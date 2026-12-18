package org.simple.clinic.selectcountry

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
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.appconfig.AppConfigRepository
import org.simple.clinic.appconfig.Country
import org.simple.clinic.appconfig.displayname.CountryDisplayNameFetcher
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenSelectcountryBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.selectcountry.adapter.SelectableCountryItem
import org.simple.clinic.selectcountry.compose.SelectCountryContent
import org.simple.clinic.selectcountry.compose.SelectCountryScreenView
import org.simple.clinic.selectstate.SelectStateScreen
import org.simple.clinic.util.scheduler.SchedulersProvider
import javax.inject.Inject

class SelectCountryScreen : BaseScreen<
    SelectCountryScreen.Key,
    ScreenSelectcountryBinding,
    SelectCountryModel,
    SelectCountryEvent,
    SelectCountryEffect,
    SelectCountryViewEffect>(), SelectCountryUi, UiActions {

  @Inject
  lateinit var appConfigRepository: AppConfigRepository

  @Inject
  lateinit var schedulersProvider: SchedulersProvider

  @Inject
  lateinit var countryDisplayNameFetcher: CountryDisplayNameFetcher

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: SelectCountryEffectHandler.Factory

  private val composeView
    get() = binding.composeView

  private val composeUiEvents = PublishSubject.create<SelectCountryEvent>()

  private var content by mutableStateOf<SelectCountryContent>(SelectCountryContent.Progress)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = ScreenSelectcountryBinding.inflate(layoutInflater,
      container,
      false)

  override fun defaultModel() = SelectCountryModel.FETCHING

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<SelectCountryEvent>()

  override fun createInit() = SelectCountryInit()

  override fun createUpdate() = SelectCountryUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<SelectCountryViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer)
      .build()

  override fun uiRenderer() = SelectCountryUiRenderer(this)

  override fun viewEffectHandler() = SelectCountryViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<SelectCountryScreenInjector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          SelectCountryScreenView(
              content = content,
              onCountryClick = { composeUiEvents.onNext(CountryChosen(it)) },
              onRetryClick = { composeUiEvents.onNext(RetryClicked) }
          )
        }
      }
    }
  }

  override fun showProgress() {
    content = SelectCountryContent.Progress
  }

  override fun displaySupportedCountries(countries: List<Country>, chosenCountry: Country?) {
    content = SelectCountryContent.Countries(SelectableCountryItem.from(countries, chosenCountry, countryDisplayNameFetcher))
  }

  override fun displayNetworkErrorMessage() {
    content = SelectCountryContent.Error(R.string.selectcountry_networkerror)
  }

  override fun displayServerErrorMessage() {
    content = SelectCountryContent.Error(R.string.selectcountry_servererror)
  }

  override fun displayGenericErrorMessage() {
    content = SelectCountryContent.Error(R.string.selectcountry_genericerror)
  }

  override fun goToStateSelectionScreen() {
    router.push(SelectStateScreen.Key())
  }

  override fun replaceWithStateSelectionScreen() {
    router.replaceTop(SelectStateScreen.Key())
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Select Country"
  ) : ScreenKey() {

    override fun instantiateFragment() = SelectCountryScreen()
  }
}
