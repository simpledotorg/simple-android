package org.simple.clinic.teleconsultlog.prescription

import org.simple.clinic.mobius.ViewEffectsHandler

class TeleconsultPrescriptionViewEffectHandler(
    private val uiActions: TeleconsultPrescriptionUiActions
) : ViewEffectsHandler<TeleconsultPrescriptionViewEffect> {

  override fun handle(viewEffect: TeleconsultPrescriptionViewEffect) {
    when (viewEffect) {
      GoBack -> uiActions.goBackToPreviousScreen()
      ShowSignatureRequiredError -> uiActions.showSignatureRequiredError()
      is OpenSharePrescriptionScreen -> uiActions.openSharePrescriptionScreen(viewEffect.patientUuid, viewEffect.medicalInstructions)
      ShowMedicinesRequiredError -> uiActions.showMedicinesRequiredError()
    }
  }
}
