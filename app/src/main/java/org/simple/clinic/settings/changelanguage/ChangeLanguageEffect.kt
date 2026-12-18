package org.simple.clinic.settings.changelanguage

import org.simple.clinic.settings.Language

sealed class ChangeLanguageEffect

data object LoadCurrentLanguageEffect : ChangeLanguageEffect()

data object LoadSupportedLanguagesEffect : ChangeLanguageEffect()

data class UpdateCurrentLanguageEffect(val newLanguage: Language) : ChangeLanguageEffect()

sealed class ChangeLanguageViewEffect : ChangeLanguageEffect()

data object GoBack : ChangeLanguageViewEffect()

data object RestartActivity : ChangeLanguageViewEffect()

data object TriggerSync : ChangeLanguageEffect()
