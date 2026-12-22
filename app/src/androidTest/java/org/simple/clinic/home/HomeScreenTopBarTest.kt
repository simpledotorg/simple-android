package org.simple.clinic.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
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
import org.simple.clinic.home.compose.FACILITY_SELECT_BUTTON_TEST_TAG
import org.simple.clinic.home.compose.HELP_BUTTON_TEST_TAG
import org.simple.clinic.home.compose.HomeScreenTopBar
import org.simple.clinic.home.compose.OVERDUE_COUNT_BADGE_TEST_TAG
import org.simple.clinic.home.compose.SETTINGS_BUTTON_TEST_TAG
import org.simple.clinic.home.compose.homeTabTestTag
import java.text.NumberFormat
import java.util.Locale

class HomeScreenTopBarTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theFacilityNameShouldBeShown() {
    setContent(facilityName = "CHC Bagta")

    composeRule.onNodeWithText("CHC Bagta").assertIsDisplayed()
  }

  @Test
  fun clickingOnTheFacilityShouldNotifyTheScreen() {
    var clicks = 0
    setContent(onFacilityClick = { clicks++ })

    composeRule.onNodeWithTag(FACILITY_SELECT_BUTTON_TEST_TAG).performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun clickingOnHelpAndSettingsShouldNotifyTheScreen() {
    var helpClicks = 0
    var settingsClicks = 0
    setContent(
        onHelpClick = { helpClicks++ },
        onSettingsClick = { settingsClicks++ }
    )

    composeRule.onNodeWithTag(HELP_BUTTON_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SETTINGS_BUTTON_TEST_TAG).performClick()

    assertThat(helpClicks).isEqualTo(1)
    assertThat(settingsClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnATabShouldNotifyTheScreen() {
    var clickedTab: Int? = null
    setContent(onTabClick = { clickedTab = it })

    composeRule.onNodeWithTag(homeTabTestTag(2)).performClick()

    assertThat(clickedTab).isEqualTo(2)
  }

  @Test
  fun theSelectedTabShouldBeMarkedAsSelected() {
    setContent(selectedTabIndex = 1)

    composeRule.onNodeWithTag(homeTabTestTag(1)).assertIsSelected()
  }

  @Test
  fun whenThereAreOverdueAppointmentsThenShowTheCountBadge() {
    setContent(badgeCount = 12)

    composeRule.onNodeWithTag(OVERDUE_COUNT_BADGE_TEST_TAG, useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("12").assertIsDisplayed()
  }

  @Test
  fun whenThereAreNoOverdueAppointmentsThenTheBadgeShouldNotBeShown() {
    setContent(badgeCount = null)

    composeRule.onNodeWithTag(OVERDUE_COUNT_BADGE_TEST_TAG, useUnmergedTree = true).assertDoesNotExist()
  }

  @Test
  fun whenThereAreMoreThan9999OverdueAppointmentsThenTheBadgeShouldBeCapped() {
    val locale = Locale.getDefault(Locale.Category.FORMAT)
    setContent(badgeCount = 123456)

    composeRule.onNodeWithText(String.format(locale, "%d+", 9999)).assertIsDisplayed()
    composeRule.onNodeWithText(NumberFormat.getInstance(locale).format(123456)).assertDoesNotExist()
  }

  @Test
  fun when9999OverdueAppointmentsThenTheFullCountShouldBeShown() {
    val locale = Locale.getDefault(Locale.Category.FORMAT)
    setContent(badgeCount = 9999)

    composeRule.onNodeWithText(NumberFormat.getInstance(locale).format(9999)).assertIsDisplayed()
    composeRule.onNodeWithText(String.format(locale, "%d+", 9999)).assertDoesNotExist()
  }

  private fun setContent(
      facilityName: String = "CHC Bagta",
      selectedTabIndex: Int = 0,
      badgeCount: Int? = null,
      onFacilityClick: () -> Unit = {},
      onHelpClick: () -> Unit = {},
      onSettingsClick: () -> Unit = {},
      onTabClick: (Int) -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        HomeScreenTopBar(
            facilityName = facilityName,
            tabTitles = listOf(R.string.tab_patient, R.string.tab_overdue, R.string.tab_progress),
            selectedTabIndex = selectedTabIndex,
            badgedTabIndex = 1,
            badgeCount = badgeCount,
            onFacilityClick = onFacilityClick,
            onHelpClick = onHelpClick,
            onSettingsClick = onSettingsClick,
            onTabClick = onTabClick
        )
      }
    }
  }
}
