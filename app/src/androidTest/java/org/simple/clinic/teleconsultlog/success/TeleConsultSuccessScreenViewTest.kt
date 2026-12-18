package org.simple.clinic.teleconsultlog.success

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.success.compose.TELECONSULT_SUCCESS_BACK_TEST_TAG
import org.simple.clinic.teleconsultlog.success.compose.TELECONSULT_SUCCESS_NO_TEST_TAG
import org.simple.clinic.teleconsultlog.success.compose.TELECONSULT_SUCCESS_TITLE_TEST_TAG
import org.simple.clinic.teleconsultlog.success.compose.TELECONSULT_SUCCESS_YES_TEST_TAG
import org.simple.clinic.teleconsultlog.success.compose.TeleConsultSuccessScreenView

class TeleConsultSuccessScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun thePatientAndMessagesShouldBeShown() {
    setContent()

    composeRule.onNodeWithTag(TELECONSULT_SUCCESS_TITLE_TEST_TAG).assertTextEquals("Anish Acharya, M, 43")
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.screen_teleconsult_success_teleconsult_recorded)).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.screen_teleconsult_success_add_prescription)).assertIsDisplayed()
  }

  @Test
  fun clickingOnTheButtonsShouldNotify() {
    val clicks = mutableListOf<String>()
    setContent(
        onBackClick = { clicks.add("back") },
        onYesClick = { clicks.add("yes") },
        onNoClick = { clicks.add("no") }
    )

    composeRule.onNodeWithTag(TELECONSULT_SUCCESS_YES_TEST_TAG).performClick()
    composeRule.onNodeWithTag(TELECONSULT_SUCCESS_NO_TEST_TAG).performClick()
    composeRule.onNodeWithTag(TELECONSULT_SUCCESS_BACK_TEST_TAG).performClick()

    assertThat(clicks).containsExactly("yes", "no", "back").inOrder()
  }

  private fun setContent(
      onBackClick: () -> Unit = {},
      onYesClick: () -> Unit = {},
      onNoClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        TeleConsultSuccessScreenView(
            title = "Anish Acharya, M, 43",
            onBackClick = onBackClick,
            onYesClick = onYesClick,
            onNoClick = onNoClick
        )
      }
    }
  }
}
