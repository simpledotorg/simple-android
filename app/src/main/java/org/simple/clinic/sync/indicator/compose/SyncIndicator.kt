package org.simple.clinic.sync.indicator.compose

import android.annotation.SuppressLint
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.sync.SyncInterval
import org.simple.clinic.sync.indicator.SyncIndicatorEffectHandler
import org.simple.clinic.sync.indicator.SyncIndicatorEvent
import org.simple.clinic.sync.indicator.SyncIndicatorInit
import org.simple.clinic.sync.indicator.SyncIndicatorModel
import org.simple.clinic.sync.indicator.SyncIndicatorState
import org.simple.clinic.sync.indicator.SyncIndicatorState.ConnectToSync
import org.simple.clinic.sync.indicator.SyncIndicatorState.SyncPending
import org.simple.clinic.sync.indicator.SyncIndicatorState.Synced
import org.simple.clinic.sync.indicator.SyncIndicatorState.Syncing
import org.simple.clinic.sync.indicator.SyncIndicatorUi
import org.simple.clinic.sync.indicator.SyncIndicatorUiActions
import org.simple.clinic.sync.indicator.SyncIndicatorUiRenderer
import org.simple.clinic.sync.indicator.SyncIndicatorUpdate
import org.simple.clinic.sync.indicator.SyncIndicatorViewClicked
import org.simple.clinic.util.ResolvedError
import org.simple.clinic.widgets.UiEvent
import java.time.Duration

const val SYNC_INDICATOR_TEST_TAG = "SYNC_INDICATOR"

@Composable
fun SyncIndicator(
    effectHandlerFactory: SyncIndicatorEffectHandler.Factory,
    syncInterval: SyncInterval,
    onShowErrorDialog: (ResolvedError) -> Unit,
    modifier: Modifier = Modifier,
) {
  val viewClicks = remember { PublishSubject.create<UiEvent>() }
  val state = remember { SyncIndicatorViewState() }
  val uiRenderer = remember { SyncIndicatorUiRenderer(state) }
  val events = remember {
    viewClicks
        .compose(ReportAnalyticsEvents())
        .cast<SyncIndicatorEvent>()
  }
  val currentOnShowErrorDialog by rememberUpdatedState(onShowErrorDialog)

  MobiusLoopEffect(
      defaultModel = SyncIndicatorModel.create(),
      init = SyncIndicatorInit(),
      update = SyncIndicatorUpdate(syncInterval),
      createEffectHandler = {
        val uiActions = object : SyncIndicatorUiActions {
          override fun showErrorDialog(errorType: ResolvedError) {
            currentOnShowErrorDialog(errorType)
          }
        }
        effectHandlerFactory.create(uiActions).build()
      },
      events = events,
      onModelUpdate = uiRenderer::render,
      effectHandlerFactory, syncInterval
  )

  SyncIndicatorContent(
      modifier = modifier,
      syncState = state.syncState,
      onClick = { viewClicks.onNext(SyncIndicatorViewClicked) }
  )
}

private class SyncIndicatorViewState : SyncIndicatorUi {

  var syncState by mutableStateOf<SyncIndicatorState?>(null)
    private set

  override fun updateState(syncState: SyncIndicatorState) {
    this.syncState = syncState
  }
}

@SuppressLint("StringFormatMatches")
@Composable
fun SyncIndicatorContent(
    syncState: SyncIndicatorState?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .testTag(SYNC_INDICATOR_TEST_TAG)
          .clickable(enabled = syncState != Syncing, onClick = onClick)
          .animateContentSize(animationSpec = tween(easing = FastOutSlowInEasing)),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    if (syncState != null) {
      val (iconRes, text) = when (syncState) {
        ConnectToSync -> R.drawable.ic_sync_failed to stringResource(R.string.syncindicator_status_failed)
        is Synced -> {
          val durationToMinsAgo = syncState.durationSince.toMinutes().toInt()
          val text = if (durationToMinsAgo == 0) {
            stringResource(R.string.syncindicator_status_synced_just_now)
          } else {
            stringResource(R.string.syncindicator_status_synced_min_ago, "$durationToMinsAgo")
          }
          R.drawable.ic_sync_completed to text
        }
        SyncPending -> R.drawable.ic_sync_pending to stringResource(R.string.syncindicator_status_pending)
        Syncing -> R.drawable.ic_syncing to stringResource(R.string.syncindicator_status_syncing)
      }

      Image(
          painter = painterResource(iconRes),
          contentDescription = null
      )
      Text(
          modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_4)),
          text = text,
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.onSurface67
      )
    }
  }
}

@Preview
@Composable
private fun SyncIndicatorSyncedPreview() {
  SimpleTheme {
    SyncIndicatorContent(
        syncState = Synced(Duration.ofMinutes(12)),
        onClick = {}
    )
  }
}

@Preview
@Composable
private fun SyncIndicatorSyncingPreview() {
  SimpleTheme {
    SyncIndicatorContent(
        syncState = Syncing,
        onClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun SyncIndicatorLongTextPreview() {
  SimpleTheme {
    SyncIndicatorContent(
        syncState = Synced(Duration.ofMinutes(1440)),
        onClick = {}
    )
  }
}
