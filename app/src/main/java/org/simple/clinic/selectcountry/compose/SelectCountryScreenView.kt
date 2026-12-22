package org.simple.clinic.selectcountry.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.appconfig.Country
import org.simple.clinic.appconfig.displayname.CountryDisplayNameFetcher
import org.simple.clinic.widgets.compose.SelectableListCard
import org.simple.clinic.widgets.compose.SelectableListCardTestTags
import org.simple.clinic.widgets.compose.SelectableListItem
import org.simple.clinic.widgets.compose.selectableListItems
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.selectcountry.adapter.SelectableCountryItem

const val SELECT_COUNTRY_PROGRESS_TEST_TAG = "SELECT_COUNTRY_PROGRESS"
const val SELECT_COUNTRY_LIST_TEST_TAG = "SELECT_COUNTRY_LIST"
const val SELECT_COUNTRY_ERROR_TEST_TAG = "SELECT_COUNTRY_ERROR"
const val SELECT_COUNTRY_RETRY_TEST_TAG = "SELECT_COUNTRY_RETRY"
const val SELECT_COUNTRY_TITLE_TEST_TAG = "select_country_title"

sealed interface SelectCountryContent {

  data object Progress : SelectCountryContent

  data class Countries(val items: List<SelectableCountryItem>) : SelectCountryContent

  data class Error(@StringRes val message: Int) : SelectCountryContent
}

@Composable
fun SelectCountryScreenView(
    content: SelectCountryContent,
    onCountryClick: (Country) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.spacing_192))
            .background(SimpleTheme.colors.toolbarPrimary)
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Image(
          modifier = Modifier
              .statusBarsPadding()
              .padding(top = dimensionResource(R.dimen.spacing_40)),
          painter = painterResource(R.drawable.logo_large),
          contentDescription = stringResource(R.string.selectcountry_logo_contentdescription)
      )

      SelectableListCard(
          modifier = Modifier
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_44),
                  end = dimensionResource(R.dimen.spacing_16),
                  bottom = dimensionResource(R.dimen.spacing_24)
              )
              .weight(1f, fill = false),
          title = stringResource(R.string.selectcountry_title),
          isLoading = content is SelectCountryContent.Progress,
          errorMessage = (content as? SelectCountryContent.Error)?.let { stringResource(it.message) },
          onRetryClick = onRetryClick,
          titlePadding = PaddingValues(
              top = dimensionResource(R.dimen.spacing_24),
              bottom = dimensionResource(R.dimen.spacing_12)
          ),
          testTags = SelectableListCardTestTags(
              title = SELECT_COUNTRY_TITLE_TEST_TAG,
              list = SELECT_COUNTRY_LIST_TEST_TAG,
              progress = SELECT_COUNTRY_PROGRESS_TEST_TAG,
              error = SELECT_COUNTRY_ERROR_TEST_TAG,
              retry = SELECT_COUNTRY_RETRY_TEST_TAG
          )
      ) {
        val items = (content as? SelectCountryContent.Countries)?.items.orEmpty()
        selectableListItems(items = items, itemKey = { it.country.isoCountryCode }) { item ->
          SelectableListItem(
              text = item.displayName,
              selected = item.isCountryChosenByUser,
              showDivider = item.showDivider,
              onClick = { onCountryClick(item.country) }
          )
        }
      }
    }
  }
}

private val previewDisplayNameFetcher = object : CountryDisplayNameFetcher {
  override fun displayNameForCountry(country: Country) = country.displayName
}

private fun previewCountry(
    isoCountryCode: String,
    displayName: String,
    isdCode: String
) = Country(
    isoCountryCode = isoCountryCode,
    displayName = displayName,
    isdCode = isdCode,
    deployments = emptyList()
)

@Preview
@Composable
private fun SelectCountryScreenViewProgressPreview() {
  SimpleTheme {
    SelectCountryScreenView(
        content = SelectCountryContent.Progress,
        onCountryClick = {},
        onRetryClick = {}
    )
  }
}

@Preview
@Composable
private fun SelectCountryScreenViewCountriesPreview() {
  val countries = listOf(
      previewCountry("IN", "India", "91"),
      previewCountry("BD", "Bangladesh", "880"),
      previewCountry("ET", "Ethiopia", "251")
  )

  SimpleTheme {
    SelectCountryScreenView(
        content = SelectCountryContent.Countries(
            SelectableCountryItem.from(countries, countries[1], previewDisplayNameFetcher)
        ),
        onCountryClick = {},
        onRetryClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun SelectCountryScreenViewLongTextPreview() {
  val countries = listOf(
      previewCountry("BD", "গণপ্রজাতন্ত্রী বাংলাদেশ সরকারের স্বাস্থ্য অধিদপ্তর", "880"),
      previewCountry("LK", "Democratic Socialist Republic of Sri Lanka", "94")
  )

  SimpleTheme {
    SelectCountryScreenView(
        content = SelectCountryContent.Countries(
            SelectableCountryItem.from(countries, null, previewDisplayNameFetcher)
        ),
        onCountryClick = {},
        onRetryClick = {}
    )
  }
}

@Preview
@Composable
private fun SelectCountryScreenViewErrorPreview() {
  SimpleTheme {
    SelectCountryScreenView(
        content = SelectCountryContent.Error(R.string.selectcountry_servererror),
        onCountryClick = {},
        onRetryClick = {}
    )
  }
}
