package org.simple.clinic.selectcountry

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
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
import org.simple.clinic.TestData
import org.simple.clinic.appconfig.Country
import org.simple.clinic.appconfig.displayname.CountryDisplayNameFetcher
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.selectcountry.adapter.SelectableCountryItem
import org.simple.clinic.selectcountry.compose.SELECT_COUNTRY_ERROR_TEST_TAG
import org.simple.clinic.selectcountry.compose.SELECT_COUNTRY_PROGRESS_TEST_TAG
import org.simple.clinic.selectcountry.compose.SELECT_COUNTRY_RETRY_TEST_TAG
import org.simple.clinic.selectcountry.compose.SelectCountryContent
import org.simple.clinic.selectcountry.compose.SelectCountryScreenView

class SelectCountryScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val india = TestData.country(isoCountryCode = "IN", displayName = "India", isdCode = "91")
  private val bangladesh = TestData.country(isoCountryCode = "BD", displayName = "Bangladesh", isdCode = "880")

  private val displayNameFetcher = object : CountryDisplayNameFetcher {
    override fun displayNameForCountry(country: Country) = country.displayName
  }

  private var chosenCountry: Country? = null
  private var retryClicks = 0

  @Test
  fun whenFetchingCountriesThenTheProgressShouldBeShown() {
    setContent(SelectCountryContent.Progress)

    composeRule.onNodeWithTag(SELECT_COUNTRY_PROGRESS_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun theCountriesShouldBeShownWithTheChosenCountrySelected() {
    setContent(SelectCountryContent.Countries(SelectableCountryItem.from(listOf(india, bangladesh), bangladesh, displayNameFetcher)))

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.selectcountry_title)).assertIsDisplayed()
    composeRule.onNodeWithText("India").assertIsNotSelected()
    composeRule.onNodeWithText("Bangladesh").assertIsSelected()
  }

  @Test
  fun theTitleShouldBeExposedAsAResourceIdForMaestro() {
    setContent(SelectCountryContent.Countries(SelectableCountryItem.from(listOf(india, bangladesh), null, displayNameFetcher)))

    composeRule
        .onNodeWithTag("select_country_title")
        .assertIsDisplayed()
        .assert(SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true))
  }

  @Test
  fun clickingOnACountryShouldChooseThatCountry() {
    setContent(SelectCountryContent.Countries(SelectableCountryItem.from(listOf(india, bangladesh), null, displayNameFetcher)))

    composeRule.onNodeWithText("Bangladesh").performClick()

    assertThat(chosenCountry).isEqualTo(bangladesh)
  }

  @Test
  fun whenThereIsAnErrorThenTheErrorMessageShouldBeShown() {
    setContent(SelectCountryContent.Error(R.string.selectcountry_networkerror))

    composeRule.onNodeWithTag(SELECT_COUNTRY_ERROR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.selectcountry_networkerror)).assertIsDisplayed()
  }

  @Test
  fun clickingOnRetryShouldNotifyTheScreen() {
    setContent(SelectCountryContent.Error(R.string.selectcountry_servererror))

    composeRule.onNodeWithTag(SELECT_COUNTRY_RETRY_TEST_TAG).performClick()

    assertThat(retryClicks).isEqualTo(1)
  }

  private fun setContent(content: SelectCountryContent) {
    composeRule.setContent {
      SimpleTheme {
        SelectCountryScreenView(
            content = content,
            onCountryClick = { chosenCountry = it },
            onRetryClick = { retryClicks++ }
        )
      }
    }
  }
}
