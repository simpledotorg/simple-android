package org.simple.clinic.selectcountry.adapter

import org.simple.clinic.appconfig.Country
import org.simple.clinic.appconfig.displayname.CountryDisplayNameFetcher

data class SelectableCountryItem(
    val country: Country,
    val isCountryChosenByUser: Boolean,
    val showDivider: Boolean,
    private val countryDisplayNameFetcher: CountryDisplayNameFetcher
) {

  val displayName: String
    get() = countryDisplayNameFetcher.displayNameForCountry(country)

  companion object {
    fun from(
        countries: List<Country>,
        chosenCountry: Country?,
        countryDisplayNameFetcher: CountryDisplayNameFetcher
    ): List<SelectableCountryItem> {
      return countries
          .mapIndexed { index, country ->
            val isLastCountryInList = index == countries.lastIndex
            val hasUserChosenCountry = country == chosenCountry

            SelectableCountryItem(
                country = country,
                isCountryChosenByUser = hasUserChosenCountry,
                showDivider = !isLastCountryInList,
                countryDisplayNameFetcher = countryDisplayNameFetcher
            )
          }
    }
  }
}
