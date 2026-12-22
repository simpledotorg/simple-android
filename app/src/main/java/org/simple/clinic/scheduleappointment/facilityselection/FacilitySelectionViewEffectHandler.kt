package org.simple.clinic.scheduleappointment.facilityselection

import org.simple.clinic.mobius.ViewEffectsHandler

class FacilitySelectionViewEffectHandler(
    private val uiActions: FacilitySelectionUiActions
) : ViewEffectsHandler<FacilitySelectionViewEffect> {

  override fun handle(viewEffect: FacilitySelectionViewEffect) {
    when (viewEffect) {
      is ForwardSelectedFacility -> uiActions.sendSelectedFacility(viewEffect.facility)
    }
  }
}
