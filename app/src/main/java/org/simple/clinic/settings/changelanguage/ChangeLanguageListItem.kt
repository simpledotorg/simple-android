package org.simple.clinic.settings.changelanguage

import org.simple.clinic.settings.Language
import org.simple.clinic.settings.ProvidedLanguage

data class ChangeLanguageListItem(
    val language: ProvidedLanguage,
    val isLanguageSelectedByUser: Boolean
) {

  companion object {
    fun from(languages: List<Language>, selectedLanguage: Language?): List<ChangeLanguageListItem> {
      return languages
          .filterIsInstance<ProvidedLanguage>()
          .map { language ->
            val isLanguageSelectedByUser = language == selectedLanguage

            ChangeLanguageListItem(language, isLanguageSelectedByUser = isLanguageSelectedByUser)
          }
    }
  }
}
