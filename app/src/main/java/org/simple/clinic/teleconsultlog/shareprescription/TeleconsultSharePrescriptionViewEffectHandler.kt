package org.simple.clinic.teleconsultlog.shareprescription

import org.simple.clinic.mobius.ViewEffectsHandler

class TeleconsultSharePrescriptionViewEffectHandler(
    private val uiActions: TeleconsultSharePrescriptionUiActions
) : ViewEffectsHandler<TeleconsultSharePrescriptionViewEffect> {

  override fun handle(viewEffect: TeleconsultSharePrescriptionViewEffect) {
    when (viewEffect) {
      is SetSignature -> uiActions.setSignatureBitmap(viewEffect.bitmap)
      is SetMedicalRegistrationId -> uiActions.setMedicalRegistrationId(viewEffect.medicalRegistrationId)
      GoToHomeScreen -> uiActions.openHomeScreen()
      is OpenSharingDialog -> uiActions.sharePrescriptionAsImage(viewEffect.imageUri)
      GoBack -> uiActions.goToPreviousScreen()
      ShowImageSavedToast -> uiActions.showImageSavedToast()
    }
  }
}
