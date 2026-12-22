package org.simple.clinic.home.patients

import androidx.activity.ComponentActivity
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.home.patients.compose.APP_UPDATE_CARD_TEST_TAG
import org.simple.clinic.home.patients.compose.DISMISS_APPROVED_STATUS_BUTTON_TEST_TAG
import org.simple.clinic.home.patients.compose.DRUG_STOCK_REMINDER_CARD_TEST_TAG
import org.simple.clinic.home.patients.compose.ENTER_CODE_BUTTON_TEST_TAG
import org.simple.clinic.home.patients.compose.ENTER_DRUG_STOCK_BUTTON_TEST_TAG
import org.simple.clinic.home.patients.compose.HOME_ILLUSTRATION_TEST_TAG
import org.simple.clinic.home.patients.compose.PatientsTabHomeCard
import org.simple.clinic.home.patients.compose.PatientsTabScreenView
import org.simple.clinic.home.patients.compose.PatientsTabUserStatus
import org.simple.clinic.home.patients.compose.SCAN_SIMPLE_CARD_BUTTON_TEST_TAG
import org.simple.clinic.home.patients.compose.SEARCH_PATIENTS_BUTTON_TEST_TAG
import org.simple.clinic.home.patients.compose.UPDATE_NOW_BUTTON_TEST_TAG
import org.simple.clinic.home.patients.compose.USER_STATUS_AWAITING_APPROVAL_TEST_TAG

class PatientsTabScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun clickingOnSearchPatientsShouldNotifyTheScreen() {
    var clicks = 0
    setContent(onSearchPatientsClick = { clicks++ })

    composeRule.onNodeWithTag(SEARCH_PATIENTS_BUTTON_TEST_TAG).performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun clickingOnScanSimpleCardShouldNotifyTheScreen() {
    var clicks = 0
    setContent(onScanSimpleCardClick = { clicks++ })

    composeRule.onNodeWithTag(SCAN_SIMPLE_CARD_BUTTON_TEST_TAG).performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun whenTheIllustrationIsShownThenTheCardsShouldNotBeShown() {
    setContent(homeCard = { PatientsTabHomeCard.Illustration(R.drawable.illustration_homescreen_default) })

    composeRule.onNodeWithTag(HOME_ILLUSTRATION_TEST_TAG).assertExists()
    composeRule.onNodeWithTag(APP_UPDATE_CARD_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(DRUG_STOCK_REMINDER_CARD_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theIllustrationSpaceShouldBeReservedBeforeTheHomeCardIsLoaded() {
    var homeCard by mutableStateOf<PatientsTabHomeCard?>(null)
    setContent(homeCard = { homeCard })

    composeRule.onNodeWithTag(HOME_ILLUSTRATION_TEST_TAG).assertDoesNotExist()
    val syncIndicatorTopBeforeLoad = composeRule.onNodeWithText("Sync indicator").getUnclippedBoundsInRoot().top

    homeCard = PatientsTabHomeCard.Illustration(R.drawable.illustration_homescreen_default)

    composeRule.onNodeWithTag(HOME_ILLUSTRATION_TEST_TAG).assertExists()
    val syncIndicatorTopAfterLoad = composeRule.onNodeWithText("Sync indicator").getUnclippedBoundsInRoot().top
    assertThat(syncIndicatorTopAfterLoad).isEqualTo(syncIndicatorTopBeforeLoad)
  }

  @Test
  fun clickingOnUpdateNowInTheAppUpdateCardShouldNotifyTheScreen() {
    var clicks = 0
    setContent(
        homeCard = { PatientsTabHomeCard.CriticalAppUpdate },
        appStalenessInMonths = 3,
        onUpdateNowClick = { clicks++ }
    )

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.update_required_reason, 3)).assertExists()
    composeRule.onNodeWithTag(UPDATE_NOW_BUTTON_TEST_TAG).performScrollTo().performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun clickingOnEnterDrugStockShouldNotifyTheScreen() {
    var clicks = 0
    setContent(
        homeCard = { PatientsTabHomeCard.DrugStockReminder("November 2026") },
        onEnterDrugStockClick = { clicks++ }
    )

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.drug_stock_reminder_card_content, "November 2026")).assertExists()
    composeRule.onNodeWithTag(ENTER_DRUG_STOCK_BUTTON_TEST_TAG).performScrollTo().performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun whenTheUserIsAwaitingApprovalThenShowTheAwaitingApprovalStatus() {
    setContent(userStatus = PatientsTabUserStatus.AwaitingApproval)

    composeRule.onNodeWithTag(USER_STATUS_AWAITING_APPROVAL_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun clickingOnDismissInTheApprovedStatusShouldNotifyTheScreen() {
    var clicks = 0
    setContent(
        userStatus = PatientsTabUserStatus.Approved,
        onDismissApprovedStatusClick = { clicks++ }
    )

    composeRule.onNodeWithTag(DISMISS_APPROVED_STATUS_BUTTON_TEST_TAG).performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun clickingOnEnterCodeShouldNotifyTheScreen() {
    var clicks = 0
    setContent(
        userStatus = PatientsTabUserStatus.AwaitingSmsVerification,
        onEnterCodeClick = { clicks++ }
    )

    composeRule.onNodeWithTag(ENTER_CODE_BUTTON_TEST_TAG).performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun theEnterCodeButtonShouldBeExposedAsAResourceIdForMaestro() {
    setContent(userStatus = PatientsTabUserStatus.AwaitingSmsVerification)

    composeRule
        .onNodeWithTag("enterCodeButton")
        .assertIsDisplayed()
        .assert(SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true))
  }

  @Test
  fun whenTheSyncIndicatorIsHiddenThenItShouldNotBeShown() {
    setContent(showSyncIndicator = false)

    composeRule.onNodeWithText("Sync indicator").assertDoesNotExist()
  }

  private fun setContent(
      homeCard: () -> PatientsTabHomeCard? = { null },
      appStalenessInMonths: Int? = null,
      showSyncIndicator: Boolean = true,
      userStatus: PatientsTabUserStatus = PatientsTabUserStatus.Hidden,
      onSearchPatientsClick: () -> Unit = {},
      onScanSimpleCardClick: () -> Unit = {},
      onUpdateNowClick: () -> Unit = {},
      onEnterDrugStockClick: () -> Unit = {},
      onDismissApprovedStatusClick: () -> Unit = {},
      onEnterCodeClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        PatientsTabScreenView(
            homeCard = homeCard(),
            appStalenessInMonths = appStalenessInMonths,
            showSyncIndicator = showSyncIndicator,
            userStatus = userStatus,
            onSearchPatientsClick = onSearchPatientsClick,
            onScanSimpleCardClick = onScanSimpleCardClick,
            onUpdateNowClick = onUpdateNowClick,
            onEnterDrugStockClick = onEnterDrugStockClick,
            onDismissApprovedStatusClick = onDismissApprovedStatusClick,
            onEnterCodeClick = onEnterCodeClick,
            syncIndicator = { Text("Sync indicator") }
        )
      }
    }
  }
}
