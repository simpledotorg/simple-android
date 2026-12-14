package org.simple.clinic.deniedaccess

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.deniedaccess.compose.ACCESS_DENIED_USER_NAME_TEST_TAG
import org.simple.clinic.deniedaccess.compose.AccessDeniedScreenView

class AccessDeniedScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theUserNameAndAccessDeniedMessageShouldBeShown() {
    val title = composeRule.activity.getString(R.string.accessdeniedscreen_title_access_denied)
    val description = composeRule.activity.getString(R.string.accessdeniedscreen_description)

    composeRule.setContent {
      SimpleTheme {
        AccessDeniedScreenView(fullName = "Anish Acharya")
      }
    }

    composeRule.onNodeWithTag(ACCESS_DENIED_USER_NAME_TEST_TAG).assertTextEquals("Anish Acharya")
    composeRule.onNodeWithText(title).assertIsDisplayed()
    composeRule.onNodeWithText(description).assertIsDisplayed()
  }
}
