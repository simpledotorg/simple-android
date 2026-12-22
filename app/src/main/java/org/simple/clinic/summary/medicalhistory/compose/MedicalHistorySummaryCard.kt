package org.simple.clinic.summary.medicalhistory.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.reactivex.Observable
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.Subject
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.medicalhistory.Answer
import org.simple.clinic.medicalhistory.MedicalHistory
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.summary.medicalhistory.MedicalHistorySummaryEffectHandler
import org.simple.clinic.summary.medicalhistory.MedicalHistorySummaryEvent
import org.simple.clinic.summary.medicalhistory.MedicalHistorySummaryInit
import org.simple.clinic.summary.medicalhistory.MedicalHistorySummaryModel
import org.simple.clinic.summary.medicalhistory.MedicalHistorySummaryUi
import org.simple.clinic.summary.medicalhistory.MedicalHistorySummaryUiRenderer
import org.simple.clinic.summary.medicalhistory.MedicalHistorySummaryUpdate
import org.simple.clinic.summary.medicalhistory.SummaryMedicalHistoryAnswerToggled
import org.simple.clinic.summary.medicalhistory.ui.MedicalHistorySummary
import org.simple.clinic.widgets.ScreenCreated
import org.simple.clinic.widgets.UiEvent
import java.util.UUID

class MedicalHistorySummaryState : MedicalHistorySummaryUi {

  var medicalHistory by mutableStateOf<MedicalHistory?>(null)
    private set

  var diabetesManagementEnabled by mutableStateOf(false)
    private set

  var showSmokerQuestion by mutableStateOf(false)
    private set

  var showSmokelessTobaccoQuestion by mutableStateOf(false)
    private set

  var showHypertensionSuspectedOption by mutableStateOf(false)
    private set

  var showDiabetesSuspectedOption by mutableStateOf(false)
    private set

  override fun populateMedicalHistory(medicalHistory: MedicalHistory) {
    this.medicalHistory = medicalHistory
  }

  override fun showDiagnosisView() {
    diabetesManagementEnabled = true
  }

  override fun hideDiagnosisView() {
    diabetesManagementEnabled = false
  }

  override fun showCurrentSmokerQuestion() {
    showSmokerQuestion = true
  }

  override fun hideCurrentSmokerQuestion() {
    showSmokerQuestion = false
  }

  override fun showSmokelessTobaccoQuestion() {
    showSmokelessTobaccoQuestion = true
  }

  override fun hideSmokelessTobaccoQuestion() {
    showSmokelessTobaccoQuestion = false
  }

  override fun setHypertensionSuspectedOptionVisibility(visible: Boolean) {
    showHypertensionSuspectedOption = visible
  }

  override fun setDiabetesSuspectedOptionVisibility(visible: Boolean) {
    showDiabetesSuspectedOption = visible
  }
}

@Composable
fun MedicalHistorySummaryCard(
    patientUuid: UUID,
    showIsSmokingQuestion: Boolean,
    showSmokelessTobaccoQuestion: Boolean,
    effectHandler: MedicalHistorySummaryEffectHandler,
    events: Subject<MedicalHistorySummaryEvent>,
    onModelUpdate: (MedicalHistorySummaryModel) -> Unit,
    modifier: Modifier = Modifier,
) {
  val state = remember { MedicalHistorySummaryState() }
  val uiRenderer = remember(state) { MedicalHistorySummaryUiRenderer(state) }
  val loopEvents = remember(events) {
    Observable
        .merge(
            Observable.just<UiEvent>(ScreenCreated),
            events
        )
        .compose(ReportAnalyticsEvents())
        .ofType<MedicalHistorySummaryEvent>()
  }
  val currentOnModelUpdate by rememberUpdatedState(onModelUpdate)

  MobiusLoopEffect(
      defaultModel = MedicalHistorySummaryModel.create(
          patientUuid = patientUuid,
          showIsSmokingQuestion = showIsSmokingQuestion,
          showSmokelessTobaccoQuestion = showSmokelessTobaccoQuestion
      ),
      init = MedicalHistorySummaryInit(),
      update = MedicalHistorySummaryUpdate(),
      createEffectHandler = { effectHandler.build() },
      events = loopEvents,
      onModelUpdate = { model ->
        currentOnModelUpdate(model)
        uiRenderer.render(model)
      },
      patientUuid, effectHandler, loopEvents
  )

  val medicalHistory = state.medicalHistory

  AnimatedVisibility(
      modifier = modifier,
      visible = medicalHistory != null
  ) {
    MedicalHistorySummary(
        hypertensionAnswer = medicalHistory?.diagnosedWithHypertension,
        diabetesAnswer = medicalHistory?.diagnosedWithDiabetes,
        heartAttackAnswer = medicalHistory?.hasHadHeartAttack,
        strokeAnswer = medicalHistory?.hasHadStroke,
        kidneyAnswer = medicalHistory?.hasHadKidneyDisease,
        isSmokingAnswer = medicalHistory?.isSmoking,
        isUsingSmokelessTobaccoAnswer = medicalHistory?.isUsingSmokelessTobacco,
        diabetesManagementEnabled = state.diabetesManagementEnabled,
        showSmokerQuestion = state.showSmokerQuestion,
        showSmokelessTobaccoQuestion = state.showSmokelessTobaccoQuestion,
        showHypertensionSuspectedOption = state.showHypertensionSuspectedOption,
        showDiabetesSuspectedOption = state.showDiabetesSuspectedOption
    ) { question, answer ->
      events.onNext(SummaryMedicalHistoryAnswerToggled(question, answer))
    }
  }
}

@Preview(locale = "bn")
@Composable
private fun MedicalHistorySummaryCardLongTextPreview() {
  SimpleTheme {
    MedicalHistorySummary(
        hypertensionAnswer = Answer.Yes,
        diabetesAnswer = Answer.No,
        heartAttackAnswer = Answer.Yes,
        strokeAnswer = Answer.No,
        kidneyAnswer = Answer.Unanswered,
        isSmokingAnswer = Answer.Yes,
        isUsingSmokelessTobaccoAnswer = Answer.No,
        diabetesManagementEnabled = true,
        showSmokerQuestion = true,
        showSmokelessTobaccoQuestion = true,
        showHypertensionSuspectedOption = true,
        showDiabetesSuspectedOption = true
    ) { _, _ -> }
  }
}
