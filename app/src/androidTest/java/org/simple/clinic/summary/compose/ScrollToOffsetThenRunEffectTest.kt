package org.simple.clinic.summary.compose

import androidx.activity.ComponentActivity
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ScrollToOffsetThenRunEffectTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val scrollContainerTag = "scroll_to_offset_then_run_container"

  private var pendingAction by mutableStateOf<(() -> Unit)?>(null)
  private lateinit var scrollState: ScrollState
  private var targetOffset = 0

  @Before
  fun setUp() {
    composeRule.mainClock.autoAdvance = false
    composeRule.setContent {
      scrollState = rememberScrollState()
      targetOffset = with(LocalDensity.current) { 1000.dp.roundToPx() }

      ScrollToOffsetThenRunEffect(
          scrollState = scrollState,
          targetOffset = { targetOffset },
          pendingAction = pendingAction,
          onActionFinished = { action ->
            if (pendingAction === action) {
              pendingAction = null
            }
          }
      )

      Column(
          modifier = Modifier
              .fillMaxSize()
              .testTag(scrollContainerTag)
              .verticalScroll(scrollState)
      ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4000.dp)
        )
      }
    }
    composeRule.waitForIdle()
  }

  @Test
  fun theActionShouldRunExactlyOnceAfterTheScrollEnds() {
    var runs = 0

    composeRule.runOnIdle { pendingAction = { runs++ } }
    advanceFrames(3)

    composeRule.runOnIdle {
      assertThat(scrollState.isScrollInProgress).isTrue()
      assertThat(scrollState.value).isLessThan(targetOffset)
      assertThat(runs).isEqualTo(0)
    }

    composeRule.mainClock.advanceTimeBy(5_000)

    composeRule.runOnIdle {
      assertThat(scrollState.isScrollInProgress).isFalse()
      assertThat(scrollState.value).isEqualTo(targetOffset)
      assertThat(runs).isEqualTo(1)
      assertThat(pendingAction).isNull()
    }

    composeRule.mainClock.advanceTimeBy(5_000)

    composeRule.runOnIdle { assertThat(runs).isEqualTo(1) }
  }

  @Test
  fun theActionShouldStillRunWhenTheScrollIsInterruptedByATouch() {
    var runs = 0

    composeRule.runOnIdle { pendingAction = { runs++ } }
    advanceFrames(3)
    composeRule.runOnIdle {
      assertThat(scrollState.isScrollInProgress).isTrue()
      assertThat(runs).isEqualTo(0)
    }

    composeRule.onNodeWithTag(scrollContainerTag).performTouchInput {
      down(center)
      moveBy(Offset(0f, 200f))
      up()
    }
    composeRule.mainClock.advanceTimeBy(5_000)

    composeRule.runOnIdle {
      assertThat(scrollState.value).isLessThan(targetOffset)
      assertThat(runs).isEqualTo(1)
      assertThat(pendingAction).isNull()
    }
  }

  @Test
  fun replacingAPendingActionBeforeTheScrollEndsShouldRunOnlyTheNewAction() {
    var firstRuns = 0
    var secondRuns = 0

    composeRule.runOnIdle { pendingAction = { firstRuns++ } }
    advanceFrames(3)
    composeRule.runOnIdle {
      assertThat(scrollState.isScrollInProgress).isTrue()
      pendingAction = { secondRuns++ }
    }
    composeRule.mainClock.advanceTimeBy(5_000)

    composeRule.runOnIdle {
      assertThat(scrollState.value).isEqualTo(targetOffset)
      assertThat(firstRuns).isEqualTo(0)
      assertThat(secondRuns).isEqualTo(1)
      assertThat(pendingAction).isNull()
    }
  }

  private fun advanceFrames(count: Int) {
    repeat(count) { composeRule.mainClock.advanceTimeByFrame() }
  }
}
