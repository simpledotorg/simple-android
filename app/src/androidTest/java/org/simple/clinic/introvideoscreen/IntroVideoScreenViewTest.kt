package org.simple.clinic.introvideoscreen

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.introvideoscreen.compose.INTRO_VIDEO_SKIP_TEST_TAG
import org.simple.clinic.introvideoscreen.compose.INTRO_VIDEO_THUMBNAIL_TEST_TAG
import org.simple.clinic.introvideoscreen.compose.INTRO_VIDEO_WATCH_VIDEO_TEST_TAG
import org.simple.clinic.introvideoscreen.compose.IntroVideoScreenView

class IntroVideoScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private var videoClicks = 0
  private var skipClicks = 0

  @Test
  fun theVideoDurationShouldBeShown() {
    val duration = composeRule.activity.getString(R.string.simple_video_duration, "5:07")
    setContent()

    composeRule.onNodeWithText(duration).assertIsDisplayed()
  }

  @Test
  fun clickingOnTheVideoThumbnailShouldOpenTheVideo() {
    setContent()

    composeRule.onNodeWithTag(INTRO_VIDEO_THUMBNAIL_TEST_TAG).performClick()

    assertThat(videoClicks).isEqualTo(1)
    assertThat(skipClicks).isEqualTo(0)
  }

  @Test
  fun clickingOnWatchVideoShouldOpenTheVideo() {
    setContent()

    composeRule.onNodeWithTag(INTRO_VIDEO_WATCH_VIDEO_TEST_TAG).performClick()

    assertThat(videoClicks).isEqualTo(1)
    assertThat(skipClicks).isEqualTo(0)
  }

  @Test
  fun clickingOnSkipShouldNotifyTheScreen() {
    setContent()

    composeRule.onNodeWithTag(INTRO_VIDEO_SKIP_TEST_TAG).performClick()

    assertThat(skipClicks).isEqualTo(1)
    assertThat(videoClicks).isEqualTo(0)
  }

  private fun setContent() {
    composeRule.setContent {
      SimpleTheme {
        IntroVideoScreenView(
            videoDuration = "5:07",
            onVideoClick = { videoClicks++ },
            onSkipClick = { skipClicks++ }
        )
      }
    }
  }
}
