package org.simple.clinic.summary.compose

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive

@Composable
internal fun ScrollToOffsetThenRunEffect(
    scrollState: ScrollState,
    targetOffset: () -> Int,
    pendingAction: (() -> Unit)?,
    onActionFinished: (action: () -> Unit) -> Unit,
) {
  val currentTargetOffset by rememberUpdatedState(targetOffset)
  val currentOnActionFinished by rememberUpdatedState(onActionFinished)

  LaunchedEffect(pendingAction) {
    if (pendingAction != null) {
      try {
        try {
          scrollState.animateScrollTo(currentTargetOffset())
        } catch (e: CancellationException) {
          ensureActive()
        }
        pendingAction()
      } finally {
        currentOnActionFinished(pendingAction)
      }
    }
  }
}
