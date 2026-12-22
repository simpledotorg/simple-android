package org.simple.clinic.mobius.compose

import android.os.Parcel
import android.os.Parcelable
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.google.common.truth.Truth.assertThat
import com.spotify.mobius.First.first
import com.spotify.mobius.Init
import com.spotify.mobius.Next.next
import com.spotify.mobius.Update
import io.reactivex.Observable
import io.reactivex.ObservableTransformer
import io.reactivex.subjects.PublishSubject
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

class MobiusLoopEffectTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val events = PublishSubject.create<CounterEvent>()
  private val models = CopyOnWriteArrayList<CounterModel>()
  private val initEffects = AtomicInteger(0)
  private val effectHandlerDisposals = AtomicInteger(0)

  private val init = Init<CounterModel, CounterEffect> { model -> first(model, setOf(CounterEffect.Started)) }

  private val update = Update<CounterModel, CounterEvent, CounterEffect> { model, event ->
    when (event) {
      CounterEvent.Increment -> next(model.copy(count = model.count + 1))
    }
  }

  private fun createEffectHandler() = ObservableTransformer<CounterEffect, CounterEvent> { effects ->
    effects
        .doOnNext { initEffects.incrementAndGet() }
        .doOnDispose { effectHandlerDisposals.incrementAndGet() }
        .flatMap { Observable.empty<CounterEvent>() }
  }

  @Test
  fun theLoopShouldStartWithTheDefaultModelAndRunTheInitEffects() {
    composeRule.setContent { CounterLoop() }

    composeRule.waitUntil { models.isNotEmpty() && initEffects.get() == 1 }
    assertThat(models.first()).isEqualTo(CounterModel(count = 0))
  }

  @Test
  fun eventsShouldUpdateTheModel() {
    composeRule.setContent { CounterLoop() }
    composeRule.waitUntil { models.isNotEmpty() }

    events.onNext(CounterEvent.Increment)
    events.onNext(CounterEvent.Increment)

    composeRule.waitUntil { models.last() == CounterModel(count = 2) }
  }

  @Test
  fun theModelShouldBeRestoredAfterRecreation() {
    val restorationTester = StateRestorationTester(composeRule)
    restorationTester.setContent { CounterLoop() }
    composeRule.waitUntil { models.isNotEmpty() }
    events.onNext(CounterEvent.Increment)
    events.onNext(CounterEvent.Increment)
    composeRule.waitUntil { models.last() == CounterModel(count = 2) }

    models.clear()
    restorationTester.emulateSavedInstanceStateRestore()

    composeRule.waitUntil { models.isNotEmpty() && initEffects.get() == 2 }
    assertThat(models.first()).isEqualTo(CounterModel(count = 2))
  }

  @Test
  fun leavingTheCompositionShouldStopTheLoop() {
    var showLoop by mutableStateOf(true)
    composeRule.setContent {
      if (showLoop) {
        CounterLoop()
      }
    }
    composeRule.waitUntil { models.isNotEmpty() && events.hasObservers() }

    showLoop = false
    composeRule.waitForIdle()
    models.clear()
    events.onNext(CounterEvent.Increment)
    composeRule.waitForIdle()

    assertThat(events.hasObservers()).isFalse()
    assertThat(effectHandlerDisposals.get()).isEqualTo(1)
    assertThat(models).isEmpty()
  }

  @Composable
  private fun CounterLoop() {
    MobiusLoopEffect(
        defaultModel = CounterModel(count = 0),
        init = init,
        update = update,
        createEffectHandler = ::createEffectHandler,
        events = events,
        onModelUpdate = { models.add(it) }
    )
  }

  private enum class CounterEvent {
    Increment
  }

  private enum class CounterEffect {
    Started
  }

  private data class CounterModel(val count: Int) : Parcelable {

    override fun describeContents(): Int = 0

    override fun writeToParcel(dest: Parcel, flags: Int) {
      dest.writeInt(count)
    }

    companion object CREATOR : Parcelable.Creator<CounterModel> {

      override fun createFromParcel(source: Parcel): CounterModel = CounterModel(source.readInt())

      override fun newArray(size: Int): Array<CounterModel?> = arrayOfNulls(size)
    }
  }
}
