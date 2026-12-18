package org.simple.clinic.monthlyreports.form

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenQuestionnaireEntryFormBinding
import org.simple.clinic.di.DateFormatter
import org.simple.clinic.di.DateFormatter.Type.FormSubmissionDateTime
import org.simple.clinic.di.DateFormatter.Type.MonthAndYear
import org.simple.clinic.di.injector
import org.simple.clinic.monthlyreports.complete.MonthlyReportCompleteScreen
import org.simple.clinic.monthlyreports.form.compose.QuestionnaireEntryScreenView
import org.simple.clinic.monthlyreports.util.getMonthlyReportFormattedMonthString
import org.simple.clinic.monthlyreports.util.getMonthlyReportSubmitStatus
import org.simple.clinic.navigation.v2.HandlesBack
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.questionnaire.DrugStockReports
import org.simple.clinic.questionnaire.MonthlyScreeningReports
import org.simple.clinic.questionnaire.MonthlySuppliesReports
import org.simple.clinic.questionnaire.QuestionnaireType
import org.simple.clinic.questionnaire.component.BaseComponentData
import org.simple.clinic.questionnaire.component.ViewGroupComponentData
import org.simple.clinic.questionnaireresponse.QuestionnaireResponse
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.scheduler.SchedulersProvider
import org.simple.clinic.util.toLocalDateTimeAtZone
import org.simple.clinic.widgets.UiEvent
import org.simple.clinic.widgets.hideKeyboard
import org.simple.clinic.widgets.montyeardatepicker.LocalUserClock
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class QuestionnaireEntryScreen : BaseScreen<
    QuestionnaireEntryScreen.Key,
    ScreenQuestionnaireEntryFormBinding,
    QuestionnaireEntryModel,
    QuestionnaireEntryEvent,
    QuestionnaireEntryEffect,
    QuestionnaireEntryViewEffect>(),
    QuestionnaireEntryUi,
    HandlesBack {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var userClock: UserClock

  @Inject
  @DateFormatter(MonthAndYear)
  lateinit var monthAndYearDateFormatter: DateTimeFormatter

  @Inject
  @DateFormatter(FormSubmissionDateTime)
  lateinit var formSubmissionDateTimeFormatter: DateTimeFormatter

  @Inject
  lateinit var schedulersProvider: SchedulersProvider

  @Inject
  lateinit var effectHandlerFactory: QuestionnaireEntryEffectHandler.Factory

  var content = mutableMapOf<String, Any?>()

  private val composeView
    get() = binding.composeView

  private val hotEvents = PublishSubject.create<QuestionnaireEntryEvent>()
  private val hardwareBackClicks = PublishSubject.create<Unit>()
  private val backClicks = PublishSubject.create<Unit>()
  private val submitClicks = PublishSubject.create<Unit>()

  private var facilityName by mutableStateOf("")

  private var form by mutableStateOf<QuestionnaireForm?>(null)

  override fun defaultModel() = QuestionnaireEntryModel.from(questionnaireResponse = screenKey.questionnaireResponse)

  override fun createInit() = QuestionnaireEntryInit(screenKey.questionnaireType)

  override fun createUpdate() = QuestionnaireEntryUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<QuestionnaireEntryViewEffect>) =
      effectHandlerFactory.create(viewEffectsConsumer = viewEffectsConsumer).build()

  override fun viewEffectHandler() = QuestionnaireEntryViewEffectHandler(this)

  override fun events(): Observable<QuestionnaireEntryEvent> {
    return Observable
        .mergeArray(
            backClicks(),
            submitClicks(),
            hotEvents
        )
        .compose(ReportAnalyticsEvents())
        .cast()
  }

  override fun uiRenderer() = QuestionnaireEntryUiRenderer(this)

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenQuestionnaireEntryFormBinding.inflate(layoutInflater, container, false)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    val titleRes = toolbarTitle(screenKey.questionnaireType)
    val month = getMonthlyReportFormattedMonthString(screenKey.questionnaireResponse.content, monthAndYearDateFormatter)
    val submittedDateAndTime = submittedDateAndTime(screenKey.questionnaireResponse)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          CompositionLocalProvider(LocalUserClock provides userClock) {
            QuestionnaireEntryScreenView(
                title = titleRes?.let { stringResource(it, month) }.orEmpty(),
                facilityName = facilityName,
                submittedDateAndTime = submittedDateAndTime,
                formLayout = form?.layout,
                content = form?.content ?: content,
                onBackClick = { backClicks.onNext(Unit) },
                onSubmitClick = { submitClicks.onNext(Unit) }
            )
          }
        }
      }
    }
  }

  @Parcelize
  data class Key(
      val questionnaireType: QuestionnaireType,
      val questionnaireResponse: QuestionnaireResponse,
      override val analyticsName: String = "$questionnaireType questionnaire entry form"
  ) : ScreenKey() {

    override fun instantiateFragment() = QuestionnaireEntryScreen()
  }

  override fun setFacility(facilityName: String) {
    this.facilityName = facilityName
  }

  @StringRes
  private fun toolbarTitle(questionnaireType: QuestionnaireType): Int? {
    return when (questionnaireType) {
      is MonthlyScreeningReports -> R.string.monthly_screening_reports_screening_report
      is MonthlySuppliesReports -> R.string.monthly_supplies_report_supplies_report
      is DrugStockReports -> R.string.monthly_drug_stock_reports_drug_stock_reports
      else -> null
    }
  }

  private fun submittedDateAndTime(response: QuestionnaireResponse): String? {
    val isSubmitted = getMonthlyReportSubmitStatus(response.content)

    return if (isSubmitted) {
      formSubmissionDateTimeFormatter.format(response.timestamps.updatedAt.toLocalDateTimeAtZone(userClock.zone))
    } else {
      null
    }
  }

  override fun displayQuestionnaireFormLayout(layout: BaseComponentData) {
    content = screenKey.questionnaireResponse.content.toMutableMap()

    if (layout is ViewGroupComponentData) {
      form = QuestionnaireForm(layout = layout, content = content)
    }
  }

  private fun backClicks(): Observable<UiEvent> {
    return backClicks
        .mergeWith(hardwareBackClicks)
        .map {
          QuestionnaireEntryBackClicked
        }
  }

  private fun submitClicks(): Observable<UiEvent> {
    return submitClicks
        .map { SubmitButtonClicked(content) }
  }

  override fun goBack() {
    binding.root.hideKeyboard()
    router.pop()
  }

  override fun showUnsavedChangesWarningDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.reports_unsaved_changes_title)
        .setMessage(R.string.reports_unsaved_changes_text)
        .setPositiveButton(R.string.reports_stay_title, null)
        .setNegativeButton(R.string.reports_leave_page_title) { _, _ ->
          hotEvents.onNext(UnsavedChangesWarningLeavePageClicked)
        }
        .show()
  }

  override fun goToMonthlyReportsCompleteScreen() {
    router.push(MonthlyReportCompleteScreen.Key(screenKey.questionnaireResponse.uuid, screenKey.questionnaireType))
  }

  interface Injector {
    fun inject(target: QuestionnaireEntryScreen)
  }

  private class QuestionnaireForm(
      val layout: ViewGroupComponentData,
      val content: MutableMap<String, Any?>
  )

  override fun onBackPressed(): Boolean {
    hardwareBackClicks.onNext(Unit)
    return true
  }
}
