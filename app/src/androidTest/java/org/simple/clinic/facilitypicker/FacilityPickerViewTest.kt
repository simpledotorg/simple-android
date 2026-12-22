package org.simple.clinic.facilitypicker

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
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
import org.simple.clinic.facilitypicker.compose.FacilityPickerView
import java.util.UUID

class FacilityPickerViewTest {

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
  fun theAddressShouldIncludeTheStreetWhenThereIsOne() {
    val facility = TestData.facility(
        uuid = UUID.fromString("5e9c1a6d-7f4b-4cad-8b80-9d1e3f5a7b24"),
        name = "PHC Obvious"
    )
    setContent(
        facilityItems = listOf(
            Header.AllFacilities(hasSpacingWithPreviousSection = false),
            FacilityOption(
                facility = facility,
                name = Name.Plain("PHC Obvious"),
                address = Address.WithStreet(street = "Gandhi Road", district = "Bathinda", state = "Punjab")
            )
        )
    )

    composeRule.onNodeWithText("Gandhi Road, Bathinda, Punjab", useUnmergedTree = true).assertIsDisplayed()
  }

  @Test
  fun theAddressShouldOnlyHaveTheDistrictAndStateWhenThereIsNoStreet() {
    val facility = TestData.facility(
        uuid = UUID.fromString("6fad2b7e-8a5c-4dbe-9c91-0e2f4a6b8c35"),
        name = "PHC Obvious"
    )
    setContent(
        facilityItems = listOf(
            Header.AllFacilities(hasSpacingWithPreviousSection = false),
            FacilityOption(
                facility = facility,
                name = Name.Plain("PHC Obvious"),
                address = Address.WithoutStreet(district = "Bathinda", state = "Punjab")
            )
        )
    )

    composeRule.onNodeWithText("Bathinda, Punjab", useUnmergedTree = true).assertIsDisplayed()
  }

  @Test
  fun theMatchingPartOfTheFacilityNameShouldBeHighlighted() {
    val facility = TestData.facility(
        uuid = UUID.fromString("70be3c8f-9b6d-4ecf-8da2-1f3a5b7c9d46"),
        name = "PHC Obvious"
    )
    setContent(
        facilityItems = listOf(
            Header.AllFacilities(hasSpacingWithPreviousSection = false),
            FacilityOption(
                facility = facility,
                name = Name.Highlighted(text = "PHC Obvious", highlightStart = 4, highlightEnd = 7),
                address = Address.WithoutStreet(district = "Bathinda", state = "Punjab")
            )
        )
    )

    val name = composeRule
        .onNodeWithText("PHC Obvious", useUnmergedTree = true)
        .fetchSemanticsNode()
        .config[SemanticsProperties.Text]
        .single()
    val highlight = name.spanStyles.single()
    assertThat(name.text.substring(highlight.start, highlight.end)).isEqualTo("Obv")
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
        FacilityPickerView(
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
