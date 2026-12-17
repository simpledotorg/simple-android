package org.simple.clinic.facilitypicker

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.TestData
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.facility.Facility
import org.simple.clinic.facility.change.FacilityListItem
import org.simple.clinic.facility.change.FacilityListItem.FacilityOption
import org.simple.clinic.facility.change.FacilityListItem.FacilityOption.Address
import org.simple.clinic.facility.change.FacilityListItem.FacilityOption.Name
import org.simple.clinic.facility.change.FacilityListItem.Header
import org.simple.clinic.facilitypicker.compose.FACILITY_PICKER_BACK_TEST_TAG
import org.simple.clinic.facilitypicker.compose.FACILITY_PICKER_PROGRESS_TEST_TAG
import org.simple.clinic.facilitypicker.compose.FACILITY_PICKER_SEARCH_TEST_TAG
import org.simple.clinic.facilitypicker.compose.FacilityPickerContent
import java.util.UUID

class FacilityPickerContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun typingInTheSearchFieldShouldUpdateTheSearchQuery() {
    var searchQuery by mutableStateOf("")
    setContent(
        searchQuery = { searchQuery },
        onSearchQueryChange = { searchQuery = it }
    )

    composeRule.onNodeWithTag(FACILITY_PICKER_SEARCH_TEST_TAG).performTextInput("PHC")

    assertThat(searchQuery).isEqualTo("PHC")
  }

  @Test
  fun clickingOnAFacilityShouldSelectThatFacility() {
    val facility = TestData.facility(
        uuid = UUID.fromString("2b6f8d3a-4c1e-4f7a-9e5d-6a8b0c2d4e01"),
        name = "PHC Obvious",
        streetAddress = null
    )
    var selectedFacility: Facility? = null
    setContent(
        facilityItems = listOf(
            Header.AllFacilities(hasSpacingWithPreviousSection = false),
            facilityOption(facility)
        ),
        onFacilityClick = { selectedFacility = it }
    )

    composeRule.onNodeWithText("PHC Obvious").performClick()

    assertThat(selectedFacility).isEqualTo(facility)
  }

  @Test
  fun headersShouldBeShown() {
    setContent(
        facilityItems = listOf(
            Header.SuggestedFacilities(hasSpacingWithPreviousSection = false),
            facilityOption(TestData.facility(uuid = UUID.fromString("3c7a9e4b-5d2f-4a8b-8f6e-7b9c1d3e5f02"), name = "PHC Bagta")),
            Header.AllFacilities(hasSpacingWithPreviousSection = true)
        )
    )

    val suggested = composeRule.activity.getString(R.string.facilitypicker_header_suggested_facilities).uppercase()
    val all = composeRule.activity.getString(R.string.facilitypicker_header_all_facilities).uppercase()
    composeRule.onNodeWithText(suggested).assertIsDisplayed()
    composeRule.onNodeWithText(all).assertIsDisplayed()
  }

  @Test
  fun aNearbyFacilityShouldBeShownInBothTheSuggestedAndAllSections() {
    val facility = TestData.facility(
        uuid = UUID.fromString("4d8b0f5c-6e3a-4b9c-9a7f-8c0d2e4f6a13"),
        name = "PHC Khardi",
        streetAddress = null
    )
    setContent(
        facilityItems = listOf(
            Header.SuggestedFacilities(hasSpacingWithPreviousSection = false),
            facilityOption(facility),
            Header.AllFacilities(hasSpacingWithPreviousSection = true),
            facilityOption(facility)
        )
    )

    composeRule.onAllNodesWithText("PHC Khardi").assertCountEquals(2)
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(FACILITY_PICKER_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun progressIndicatorShouldBeShownWhenLoading() {
    setContent(showProgress = true)

    composeRule.onNodeWithTag(FACILITY_PICKER_PROGRESS_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun progressIndicatorShouldNotBeShownWhenNotLoading() {
    setContent(showProgress = false)

    composeRule.onNodeWithTag(FACILITY_PICKER_PROGRESS_TEST_TAG).assertDoesNotExist()
  }

  private fun facilityOption(facility: Facility) = FacilityOption(
      facility = facility,
      name = Name.Plain(facility.name),
      address = Address.WithoutStreet(district = facility.district, state = facility.state)
  )

  private fun setContent(
      searchQuery: () -> String = { "" },
      showProgress: Boolean = false,
      facilityItems: List<FacilityListItem> = emptyList(),
      onSearchQueryChange: (String) -> Unit = {},
      onFacilityClick: (Facility) -> Unit = {},
      onBackClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        FacilityPickerContent(
            searchQuery = searchQuery(),
            showProgress = showProgress,
            facilityItems = facilityItems,
            onSearchQueryChange = onSearchQueryChange,
            onFacilityClick = onFacilityClick,
            onBackClick = onBackClick
        )
      }
    }
  }
}
