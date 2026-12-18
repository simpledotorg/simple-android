package org.simple.clinic.selectcountry.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.appconfig.Country
import org.simple.clinic.appconfig.displayname.CountryDisplayNameFetcher
import org.simple.clinic.common.ui.components.OutlinedButton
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

      Card(
          modifier = Modifier
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_44),
                  end = dimensionResource(R.dimen.spacing_16),
                  bottom = dimensionResource(R.dimen.spacing_24)
              )
              .fillMaxWidth()
              .weight(1f, fill = false),
          shape = RoundedCornerShape(2.dp)
      ) {
        when (content) {
          SelectCountryContent.Progress -> ProgressContent()
          is SelectCountryContent.Countries -> CountriesContent(
              items = content.items,
              onCountryClick = onCountryClick
          )

          is SelectCountryContent.Error -> ErrorContent(
              message = stringResource(content.message),
              onRetryClick = onRetryClick
          )
        }
      }
    }
  }
}

@Composable
private fun ProgressContent() {
  Box(
      modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = dimensionResource(R.dimen.spacing_128)),
      contentAlignment = Alignment.Center
  ) {
    CircularProgressIndicator(modifier = Modifier.testTag(SELECT_COUNTRY_PROGRESS_TEST_TAG))
  }
}

@Composable
private fun CountriesContent(
    items: List<SelectableCountryItem>,
    onCountryClick: (Country) -> Unit,
) {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = dimensionResource(R.dimen.spacing_128)),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier
            .padding(
                top = dimensionResource(R.dimen.spacing_24),
                bottom = dimensionResource(R.dimen.spacing_12)
            )
            .semantics { testTagsAsResourceId = true }
            .testTag(SELECT_COUNTRY_TITLE_TEST_TAG),
        text = stringResource(R.string.selectcountry_title),
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .selectableGroup()
            .testTag(SELECT_COUNTRY_LIST_TEST_TAG),
        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.spacing_8))
    ) {
      items(items = items, key = { it.country.isoCountryCode }) { item ->
        SelectableCountryListItem(
            name = item.displayName,
            selected = item.isCountryChosenByUser,
            showDivider = item.showDivider,
            onClick = { onCountryClick(item.country) }
        )
      }
    }
  }
}

@Composable
private fun SelectableCountryListItem(
    name: String,
    selected: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(
                start = 20.dp,
                top = dimensionResource(R.dimen.spacing_16),
                end = dimensionResource(R.dimen.spacing_16),
                bottom = dimensionResource(R.dimen.spacing_16)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
      RadioButton(
          selected = selected,
          onClick = null,
          colors = RadioButtonDefaults.colors(selectedColor = colorResource(R.color.simple_light_blue_500))
      )
      Spacer(modifier = Modifier.width(20.dp))
      Text(
          text = name,
          style = SimpleTheme.typography.material.body1,
          color = SimpleTheme.colors.material.onSurface
      )
    }

    Box(
        modifier = Modifier
            .padding(horizontal = dimensionResource(R.dimen.spacing_16))
            .fillMaxWidth()
            .height(1.dp)
            .background(if (showDivider) SimpleTheme.colors.onSurface11 else Color.Transparent)
    )
  }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetryClick: () -> Unit,
) {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = dimensionResource(R.dimen.spacing_128))
          .testTag(SELECT_COUNTRY_ERROR_TEST_TAG),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        text = message,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.onSurface67
    )

    OutlinedButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_40),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_40)
            )
            .testTag(SELECT_COUNTRY_RETRY_TEST_TAG),
        onClick = onRetryClick
    ) {
      Text(text = stringResource(R.string.selectcountry_retry).uppercase())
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

@Preview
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
