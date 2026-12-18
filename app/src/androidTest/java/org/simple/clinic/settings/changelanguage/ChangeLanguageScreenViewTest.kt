package org.simple.clinic.settings.changelanguage

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.settings.ProvidedLanguage
import org.simple.clinic.settings.changelanguage.compose.BACK_BUTTON_TEST_TAG
import org.simple.clinic.settings.changelanguage.compose.ChangeLanguageScreenView
import org.simple.clinic.settings.changelanguage.compose.DONE_BUTTON_TEST_TAG
import org.simple.clinic.settings.changelanguage.compose.languageItemTestTag

class ChangeLanguageScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val english = ProvidedLanguage(displayName = "English", languageCode = "en-IN")
  private val hindi = ProvidedLanguage(displayName = "हिंदी", languageCode = "hi-IN")

  @Test
  fun theSupportedLanguagesShouldBeDisplayed() {
    setContent(languages = ChangeLanguageListItem.from(listOf(english, hindi), null))

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.changelanguage_title)).assertIsDisplayed()
    composeRule.onNodeWithText("English").assertIsDisplayed()
    composeRule.onNodeWithText("हिंदी").assertIsDisplayed()
  }

  @Test
  fun theSelectedLanguageShouldBeMarkedAsSelected() {
    setContent(languages = ChangeLanguageListItem.from(listOf(english, hindi), hindi))

    composeRule.onNodeWithTag(languageItemTestTag(hindi.languageCode)).assertIsSelected()
    composeRule.onNodeWithTag(languageItemTestTag(english.languageCode)).assertIsNotSelected()
  }

  @Test
  fun clickingOnALanguageShouldNotifyTheScreen() {
    var clickedLanguage: ProvidedLanguage? = null
    setContent(
        languages = ChangeLanguageListItem.from(listOf(english, hindi), null),
        onLanguageClick = { clickedLanguage = it }
    )

    composeRule.onNodeWithTag(languageItemTestTag(hindi.languageCode)).performClick()

    assertThat(clickedLanguage).isEqualTo(hindi)
  }

  @Test
  fun theDoneButtonShouldBeDisabledWhenNoLanguageIsSelected() {
    setContent(
        languages = ChangeLanguageListItem.from(listOf(english, hindi), null),
        isDoneButtonEnabled = false
    )

    composeRule.onNodeWithTag(DONE_BUTTON_TEST_TAG).assertIsNotEnabled()
  }

  @Test
  fun clickingOnTheDoneButtonShouldNotifyTheScreen() {
    var doneClicks = 0
    setContent(
        languages = ChangeLanguageListItem.from(listOf(english, hindi), english),
        isDoneButtonEnabled = true,
        onDoneClick = { doneClicks++ }
    )

    composeRule.onNodeWithTag(DONE_BUTTON_TEST_TAG)
        .assertIsEnabled()
        .performClick()

    assertThat(doneClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnTheBackButtonShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(BACK_BUTTON_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  private fun setContent(
      languages: List<ChangeLanguageListItem> = emptyList(),
      isDoneButtonEnabled: Boolean = false,
      onBackClick: () -> Unit = {},
      onLanguageClick: (ProvidedLanguage) -> Unit = {},
      onDoneClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        ChangeLanguageScreenView(
            languages = languages,
            isDoneButtonEnabled = isDoneButtonEnabled,
            onBackClick = onBackClick,
            onLanguageClick = onLanguageClick,
            onDoneClick = onDoneClick
        )
      }
    }
  }
}
