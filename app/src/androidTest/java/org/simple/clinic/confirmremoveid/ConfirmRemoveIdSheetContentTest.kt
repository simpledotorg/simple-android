package org.simple.clinic.confirmremoveid

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.confirmremoveid.compose.CONFIRM_REMOVE_ID_BACK_TEST_TAG
import org.simple.clinic.confirmremoveid.compose.CONFIRM_REMOVE_ID_REMOVE_TEST_TAG
import org.simple.clinic.confirmremoveid.compose.ConfirmRemoveIdSheetContent

class ConfirmRemoveIdSheetContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun clickingOnBackShouldNotifyTheSheet() {
    var backClicks = 0
    var removeClicks = 0
    setContent(onBackClick = { backClicks++ }, onRemoveClick = { removeClicks++ })

    composeRule.onNodeWithTag(CONFIRM_REMOVE_ID_BACK_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
    assertThat(removeClicks).isEqualTo(0)
  }

  @Test
  fun clickingOnRemoveShouldNotifyTheSheet() {
    var backClicks = 0
    var removeClicks = 0
    setContent(onBackClick = { backClicks++ }, onRemoveClick = { removeClicks++ })

    composeRule.onNodeWithTag(CONFIRM_REMOVE_ID_REMOVE_TEST_TAG).performClick()

    assertThat(removeClicks).isEqualTo(1)
    assertThat(backClicks).isEqualTo(0)
  }

  private fun setContent(
      onBackClick: () -> Unit,
      onRemoveClick: () -> Unit,
  ) {
    composeRule.setContent {
      SimpleTheme {
        ConfirmRemoveIdSheetContent(
            onBackClick = onBackClick,
            onRemoveClick = onRemoveClick
        )
      }
    }
  }
}
