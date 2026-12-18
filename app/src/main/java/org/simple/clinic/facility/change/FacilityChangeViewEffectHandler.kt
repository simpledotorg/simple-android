package org.simple.clinic.facility.change

import org.simple.clinic.mobius.ViewEffectsHandler

class FacilityChangeViewEffectHandler(
    private val uiActions: FacilityChangeUiActions
) : ViewEffectsHandler<FacilityChangeViewEffect> {

  override fun handle(viewEffect: FacilityChangeViewEffect) {
    when (viewEffect) {
      is OpenConfirmFacilityChangeSheet -> uiActions.openConfirmationSheet(viewEffect.facility)
      GoBack -> uiActions.goBack()
    }
  }
}
