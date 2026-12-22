package org.simple.clinic.mobius.compose

import android.os.Parcelable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.spotify.mobius.Connection
import com.spotify.mobius.Init
import com.spotify.mobius.Update
import com.spotify.mobius.android.MobiusAndroid
import com.spotify.mobius.rx2.RxMobius
import io.reactivex.Observable
import io.reactivex.ObservableTransformer

@Composable
fun <M : Parcelable, E : Any, F : Any> MobiusLoopEffect(
    defaultModel: M,
    init: Init<M, F>,
    update: Update<M, E, F>,
    createEffectHandler: () -> ObservableTransformer<F, E>,
    events: Observable<E>,
    onModelUpdate: (M) -> Unit,
    vararg keys: Any?,
) {
  var model by rememberSaveable { mutableStateOf(defaultModel) }
  val currentOnModelUpdate by rememberUpdatedState(onModelUpdate)

  DisposableEffect(*keys) {
    val loop = RxMobius.loop(update, createEffectHandler())
    val controller = MobiusAndroid.controller(loop, model, init)

    controller.connect { output ->
      val eventsDisposable = events.subscribe(output::accept)

      object : Connection<M> {
        override fun accept(value: M) {
          model = value
          currentOnModelUpdate(value)
        }

        override fun dispose() {
          eventsDisposable.dispose()
        }
      }
    }
    controller.start()

    onDispose {
      if (controller.isRunning) {
        controller.stop()
      }
      controller.disconnect()
    }
  }
}
