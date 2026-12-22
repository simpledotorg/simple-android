package org.simple.clinic.summary.addphone

import org.simple.clinic.mobius.ViewEffectsHandler

class AddPhoneNumberViewEffectHandler(
    private val uiActions: UiActions
) : ViewEffectsHandler<AddPhoneNumberViewEffect> {

  override fun handle(viewEffect: AddPhoneNumberViewEffect) {
    when (viewEffect) {
      CloseDialog -> uiActions.closeDialog()
    }
  }
}
