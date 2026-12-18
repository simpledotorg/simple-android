package org.simple.clinic.appupdate.criticalupdatedialog

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.ContactType
import org.simple.clinic.R
import org.simple.clinic.appupdate.criticalupdatedialog.compose.CRITICAL_UPDATE_CONTACT_SUPPORT_TEST_TAG
import org.simple.clinic.appupdate.criticalupdatedialog.compose.CRITICAL_UPDATE_HELP_SECTION_TEST_TAG
import org.simple.clinic.appupdate.criticalupdatedialog.compose.CRITICAL_UPDATE_NOW_TEST_TAG
import org.simple.clinic.appupdate.criticalupdatedialog.compose.CRITICAL_UPDATE_REASON_TEST_TAG
import org.simple.clinic.appupdate.criticalupdatedialog.compose.CriticalAppUpdateDialogView
import org.simple.clinic.appupdate.criticalupdatedialog.compose.CriticalUpdateReason
import org.simple.clinic.appupdate.criticalupdatedialog.compose.SupportContact
import org.simple.clinic.common.ui.theme.SimpleTheme

class CriticalAppUpdateDialogViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private var updateNowClicks = 0
  private var contactSupportClicks = 0

  @Test
  fun theAppStalenessReasonShouldBeShown() {
    val expectedReason = composeRule.activity.getString(R.string.critical_update_required_reason, 6)
    setContent(reason = CriticalUpdateReason.AppStaleness(months = 6))

    composeRule.onNodeWithTag(CRITICAL_UPDATE_REASON_TEST_TAG).assertTextEquals(expectedReason)
  }

  @Test
  fun theSecurityReasonShouldBeShown() {
    val expectedReason = composeRule.activity.getString(R.string.critical_security_update_required_reason)
    setContent(reason = CriticalUpdateReason.Security)

    composeRule.onNodeWithTag(CRITICAL_UPDATE_REASON_TEST_TAG).assertTextEquals(expectedReason)
  }

  @Test
  fun clickingOnUpdateNowShouldNotifyTheDialog() {
    setContent()

    composeRule.onNodeWithTag(CRITICAL_UPDATE_NOW_TEST_TAG).performClick()

    assertThat(updateNowClicks).isEqualTo(1)
  }

  @Test
  fun whenThereIsNoSupportContactThenTheHelpSectionShouldNotBeShown() {
    setContent(supportContact = null)

    composeRule.onNodeWithTag(CRITICAL_UPDATE_HELP_SECTION_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun clickingOnTheSupportContactShouldNotifyTheDialog() {
    setContent(supportContact = SupportContact(displayText = "+91 98765 43210", contactType = ContactType.WhatsApp))

    composeRule.onNodeWithTag(CRITICAL_UPDATE_HELP_SECTION_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(CRITICAL_UPDATE_CONTACT_SUPPORT_TEST_TAG).performClick()

    assertThat(contactSupportClicks).isEqualTo(1)
  }

  private fun setContent(
      reason: CriticalUpdateReason? = CriticalUpdateReason.Security,
      supportContact: SupportContact? = null
  ) {
    composeRule.setContent {
      SimpleTheme {
        CriticalAppUpdateDialogView(
            reason = reason,
            supportContact = supportContact,
            onUpdateNowClick = { updateNowClicks++ },
            onContactSupportClick = { contactSupportClicks++ }
        )
      }
    }
  }
}
