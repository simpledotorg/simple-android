package org.simple.clinic.settings.changelanguage

import org.simple.clinic.mobius.ViewEffectsHandler

class ChangeLanguageViewEffectHandler(
    private val uiActions: UiActions
) : ViewEffectsHandler<ChangeLanguageViewEffect> {

  override fun handle(viewEffect: ChangeLanguageViewEffect) {
    when (viewEffect) {
      GoBack -> uiActions.goBackToPreviousScreen()
      RestartActivity -> uiActions.restartActivity()
    }
  }
}
