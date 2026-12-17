package org.simple.clinic.facility.change.confirm

import org.simple.clinic.mobius.ViewEffectsHandler

class ConfirmFacilityChangeViewEffectHandler(
    private val uiActions: ConfirmFacilityChangeUiActions
) : ViewEffectsHandler<ConfirmFacilityChangeViewEffect> {

  override fun handle(viewEffect: ConfirmFacilityChangeViewEffect) {
    when (viewEffect) {
      CloseSheet -> uiActions.closeSheet()
    }
  }
}
