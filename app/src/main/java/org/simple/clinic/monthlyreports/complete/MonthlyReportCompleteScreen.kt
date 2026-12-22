package org.simple.clinic.monthlyreports.complete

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
import org.simple.clinic.databinding.ScreenMonthlyReportCompleteBinding
import org.simple.clinic.di.DateFormatter
import org.simple.clinic.di.DateFormatter.Type.FullMonthAndYear
import org.simple.clinic.di.injector
import org.simple.clinic.monthlyreports.complete.compose.MonthlyReportCompleteScreenView
import org.simple.clinic.monthlyreports.list.MonthlyReportsScreen
import org.simple.clinic.monthlyreports.util.parseMonthlyReportMonthStringToLocalDate
import org.simple.clinic.navigation.v2.HandlesBack
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.questionnaire.QuestionnaireType
import org.simple.clinic.questionnaireresponse.QuestionnaireResponse
import org.simple.clinic.util.scheduler.SchedulersProvider
import org.simple.clinic.widgets.UiEvent
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

class MonthlyReportCompleteScreen : BaseScreen<
    MonthlyReportCompleteScreen.Key,
    ScreenMonthlyReportCompleteBinding,
    MonthlyReportCompleteModel,
    MonthlyReportCompleteEvent,
    MonthlyReportCompleteEffect,
    MonthlyReportCompleteViewEffect>(),
    MonthlyReportCompleteUi,
    HandlesBack {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var schedulersProvider: SchedulersProvider

  @Inject
  @DateFormatter(FullMonthAndYear)
  lateinit var fullMonthAndYearFormatter: DateTimeFormatter

  @Inject
  lateinit var effectHandlerFactory: MonthlyReportCompleteEffectHandler.Factory

  private val composeView
    get() = binding.composeView

  private val doneClicks = PublishSubject.create<Unit>()

  private val hardwareBackClicks = PublishSubject.create<Unit>()

  private var submittedMonth by mutableStateOf<String?>(null)

  override fun defaultModel() = MonthlyReportCompleteModel.default()

  override fun createUpdate() = MonthlyReportCompleteUpdate()

  override fun createInit() = MonthlyReportCompleteInit(screenKey.id)

  override fun createEffectHandler(viewEffectsConsumer: Consumer<MonthlyReportCompleteViewEffect>) =
      effectHandlerFactory.create(viewEffectsConsumer = viewEffectsConsumer).build()

  override fun viewEffectHandler() = MonthlyReportCompleteViewEffectHandler(this)

  override fun events(): Observable<MonthlyReportCompleteEvent> {
    return Observable
        .mergeArray(
            doneClicks(),
        )
        .compose(ReportAnalyticsEvents())
        .cast()
  }

  override fun uiRenderer() = MonthlyReportCompleteUiRenderer(this)

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenMonthlyReportCompleteBinding.inflate(layoutInflater, container, false)

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          MonthlyReportCompleteScreenView(
              submittedMonth = submittedMonth,
              onDoneClick = { doneClicks.onNext(Unit) }
          )
        }
      }
    }
  }

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  private fun doneClicks(): Observable<UiEvent> {
    return doneClicks
        .mergeWith(hardwareBackClicks)
        .map {
          DoneButtonClicked
        }
  }

  @Parcelize
  data class Key(
      val id: UUID,
      val questionnaireType: QuestionnaireType,
      override val analyticsName: String = "$questionnaireType Complete Screen"
  ) : ScreenKey() {

    override fun instantiateFragment() = MonthlyReportCompleteScreen()
  }

  interface Injector {
    fun inject(target: MonthlyReportCompleteScreen)
  }

  override fun showFormSubmissionMonthAndYearTextView(response: QuestionnaireResponse) {
    submittedMonth = fullMonthAndYearFormatter.format(parseMonthlyReportMonthStringToLocalDate(response.content))
  }

  override fun goToMonthlyReportsScreen() {
    router.popUntil(MonthlyReportsScreen.Key(screenKey.questionnaireType))
  }

  override fun onBackPressed(): Boolean {
    hardwareBackClicks.onNext(Unit)
    return true
  }
}
