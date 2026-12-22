package org.simple.clinic.monthlyreports.list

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
import androidx.compose.ui.res.stringResource
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenMonthlyReportsBinding
import org.simple.clinic.di.DateFormatter
import org.simple.clinic.di.DateFormatter.Type.MonthAndYear
import org.simple.clinic.di.injector
import org.simple.clinic.monthlyreports.form.QuestionnaireEntryScreen
import org.simple.clinic.monthlyreports.list.compose.MonthlyReportsScreenView
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.questionnaire.DrugStockReports
import org.simple.clinic.questionnaire.MonthlyScreeningReports
import org.simple.clinic.questionnaire.MonthlySuppliesReports
import org.simple.clinic.questionnaire.QuestionnaireType
import org.simple.clinic.questionnaireresponse.QuestionnaireResponse
import org.simple.clinic.util.scheduler.SchedulersProvider
import org.simple.clinic.widgets.UiEvent
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class MonthlyReportsScreen : BaseScreen<
    MonthlyReportsScreen.Key,
    ScreenMonthlyReportsBinding,
    MonthlyReportsModel,
    MonthlyReportsEvent,
    MonthlyReportsEffect,
    MonthlyReportsViewEffect>(), MonthlyReportsUi {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var schedulersProvider: SchedulersProvider

  @Inject
  @DateFormatter(MonthAndYear)
  lateinit var monthAndYearDateFormatter: DateTimeFormatter

  @Inject
  lateinit var effectHandlerFactory: MonthlyReportsEffectHandler.Factory

  private val composeView
    get() = binding.composeView

  private val backClicks = PublishSubject.create<Unit>()

  private val reportClicks = PublishSubject.create<QuestionnaireResponse>()

  private var facilityName by mutableStateOf("")

  private var reports by mutableStateOf(emptyList<MonthlyReportItem>())

  override fun defaultModel() = MonthlyReportsModel.default()

  override fun createInit() = MonthlyReportsInit(screenKey.questionnaireType)

  override fun createUpdate() = MonthlyReportsUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<MonthlyReportsViewEffect>) =
      effectHandlerFactory.create(viewEffectsConsumer = viewEffectsConsumer).build()

  override fun viewEffectHandler() = MonthlyReportsViewEffectHandler(this)

  override fun events(): Observable<MonthlyReportsEvent> {
    return Observable
        .mergeArray(
            backClicks(),
            reportSelection()
        )
        .compose(ReportAnalyticsEvents())
        .cast()
  }

  override fun uiRenderer() = MonthlyReportsUiRenderer(this)

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenMonthlyReportsBinding.inflate(layoutInflater, container, false)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    val titleRes = toolbarTitle(screenKey.questionnaireType)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          MonthlyReportsScreenView(
              title = titleRes?.let { stringResource(it) }.orEmpty(),
              facilityName = facilityName,
              reports = reports,
              onBackClick = { backClicks.onNext(Unit) },
              onReportClick = reportClicks::onNext
          )
        }
      }
    }
  }

  @StringRes
  private fun toolbarTitle(questionnaireType: QuestionnaireType): Int? {
    return when (questionnaireType) {
      is MonthlyScreeningReports -> R.string.monthly_screening_reports
      is MonthlySuppliesReports -> R.string.monthly_supplies_reports
      is DrugStockReports -> R.string.monthly_drug_stock_reports
      else -> null
    }
  }

  private fun backClicks(): Observable<UiEvent> {
    return backClicks
        .map {
          BackButtonClicked
        }
  }

  private fun reportSelection(): Observable<MonthlyReportsEvent> {
    return reportClicks
        .map {
          MonthlyReportItemClicked(screenKey.questionnaireType, it)
        }
  }

  @Parcelize
  data class Key(
      val questionnaireType: QuestionnaireType,
      override val analyticsName: String = "$questionnaireType List Screen"
  ) : ScreenKey() {

    override fun instantiateFragment() = MonthlyReportsScreen()
  }

  override fun setFacility(facilityName: String) {
    this.facilityName = facilityName
  }

  override fun displayMonthlyReports(monthlyReports: List<QuestionnaireResponse>) {
    reports = MonthlyReportItem.from(monthlyReports, monthAndYearDateFormatter)
  }

  override fun openMonthlyReportForm(questionnaireType: QuestionnaireType, questionnaireResponse: QuestionnaireResponse) {
    router.push(
        QuestionnaireEntryScreen.Key(
            questionnaireType = questionnaireType,
            questionnaireResponse = questionnaireResponse
        )
    )
  }

  override fun goBack() {
    router.pop()
  }

  interface Injector {
    fun inject(target: MonthlyReportsScreen)
  }
}
