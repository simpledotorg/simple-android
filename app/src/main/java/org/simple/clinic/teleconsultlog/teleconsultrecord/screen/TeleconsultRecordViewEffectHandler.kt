package org.simple.clinic.teleconsultlog.teleconsultrecord.screen

import org.simple.clinic.mobius.ViewEffectsHandler

class TeleconsultRecordViewEffectHandler(
    private val uiActions: UiActions
) : ViewEffectsHandler<TeleconsultRecordViewEffect> {

  override fun handle(viewEffect: TeleconsultRecordViewEffect) {
    when (viewEffect) {
      GoBack -> uiActions.goBackToPreviousScreen()
      NavigateToTeleconsultSuccess -> uiActions.navigateToTeleconsultSuccessScreen()
      ShowTeleconsultNotRecordedWarning -> uiActions.showTeleconsultNotRecordedWarning()
    }
  }
}
