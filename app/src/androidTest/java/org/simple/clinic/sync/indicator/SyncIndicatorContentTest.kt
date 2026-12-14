package org.simple.clinic.sync.indicator

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.sync.indicator.SyncIndicatorState.ConnectToSync
import org.simple.clinic.sync.indicator.SyncIndicatorState.Synced
import org.simple.clinic.sync.indicator.SyncIndicatorState.Syncing
import org.simple.clinic.sync.indicator.compose.SYNC_INDICATOR_TEST_TAG
import org.simple.clinic.sync.indicator.compose.SyncIndicatorContent
import java.time.Duration

class SyncIndicatorContentTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun whenSyncedJustNowThenShowTheSyncedJustNowText() {
    setContent(syncState = Synced(Duration.ZERO))

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.syncindicator_status_synced_just_now)).assertIsDisplayed()
  }

  @Test
  fun whenSyncedSomeMinutesAgoThenShowTheMinutesSinceTheLastSync() {
    setContent(syncState = Synced(Duration.ofMinutes(12)))

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.syncindicator_status_synced_min_ago, "12")).assertIsDisplayed()
  }

  @Test
  fun clickingOnTheIndicatorShouldNotifyTheCaller() {
    var clicks = 0
    setContent(syncState = ConnectToSync, onClick = { clicks++ })

    composeRule.onNodeWithTag(SYNC_INDICATOR_TEST_TAG).assertIsEnabled().performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun whenSyncingThenTheIndicatorShouldNotBeClickable() {
    setContent(syncState = Syncing)

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.syncindicator_status_syncing)).assertIsDisplayed()
    composeRule.onNodeWithTag(SYNC_INDICATOR_TEST_TAG).assertIsNotEnabled()
  }

  private fun setContent(
      syncState: SyncIndicatorState?,
      onClick: () -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        SyncIndicatorContent(
            syncState = syncState,
            onClick = onClick
        )
      }
    }
  }
}
