package org.simple.clinic.teleconsultlog.success

import org.simple.clinic.mobius.ViewEffectsHandler
import org.simple.clinic.teleconsultlog.success.TeleConsultSuccessEffect.GoToHomeScreen
import org.simple.clinic.teleconsultlog.success.TeleConsultSuccessEffect.GoToPrescriptionScreen

class TeleConsultSuccessViewEffectHandler(
    private val uiActions: TeleConsultSuccessScreenUiActions
) : ViewEffectsHandler<TeleConsultSuccessViewEffect> {

  override fun handle(viewEffect: TeleConsultSuccessViewEffect) {
    when (viewEffect) {
      GoToHomeScreen -> uiActions.goToHomeScreen()
      is GoToPrescriptionScreen -> uiActions.goToPrescriptionScreen(viewEffect.patientUuid, viewEffect.teleconsultRecordId)
    }
  }
}
