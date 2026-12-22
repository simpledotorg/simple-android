package org.simple.clinic.patientattribute.entry

import org.simple.clinic.mobius.ViewEffectsHandler

class BMIEntryViewEffectHandler(
    private val ui: BMIEntryUi
) : ViewEffectsHandler<BMIEntryViewEffect> {

  override fun handle(viewEffect: BMIEntryViewEffect) {
    when (viewEffect) {
      is CloseSheet -> ui.closeSheet(viewEffect.bmiReading)
      ChangeFocusToHeight -> ui.changeFocusToHeight()
      ChangeFocusToWeight -> ui.changeFocusToWeight()
    }
  }
}
