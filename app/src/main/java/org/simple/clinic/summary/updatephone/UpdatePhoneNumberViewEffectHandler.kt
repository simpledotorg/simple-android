package org.simple.clinic.summary.updatephone

import org.simple.clinic.mobius.ViewEffectsHandler

class UpdatePhoneNumberViewEffectHandler(
    private val uiActions: UpdatePhoneNumberUiActions
) : ViewEffectsHandler<UpdatePhoneNumberViewEffect> {

  override fun handle(viewEffect: UpdatePhoneNumberViewEffect) {
    when (viewEffect) {
      is PrefillPhoneNumber -> uiActions.preFillPhoneNumber(viewEffect.phoneNumber)
      ShowBlankPhoneNumberError -> uiActions.showBlankPhoneNumberError()
      is ShowPhoneNumberTooShortError -> uiActions.showPhoneNumberTooShortError(viewEffect.minimumAllowedNumberLength)
      CloseDialog -> uiActions.closeDialog()
    }
  }
}
