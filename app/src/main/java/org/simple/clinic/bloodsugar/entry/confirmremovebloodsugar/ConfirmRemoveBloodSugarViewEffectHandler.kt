package org.simple.clinic.bloodsugar.entry.confirmremovebloodsugar

import org.simple.clinic.mobius.ViewEffectsHandler

class ConfirmRemoveBloodSugarViewEffectHandler(
    private val uiActions: ConfirmRemoveBloodSugarUiActions
) : ViewEffectsHandler<ConfirmRemoveBloodSugarViewEffect> {

  override fun handle(viewEffect: ConfirmRemoveBloodSugarViewEffect) {
    when (viewEffect) {
      CloseConfirmRemoveBloodSugarDialog -> uiActions.closeDialog()
    }
  }
}
