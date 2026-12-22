package org.simple.clinic.mobius

import com.spotify.mobius.EventSource
import com.spotify.mobius.disposables.Disposable
import com.spotify.mobius.functions.Consumer
import java.util.concurrent.BlockingDeque
import java.util.concurrent.LinkedBlockingDeque
import java.util.concurrent.atomic.AtomicBoolean

/**
 * This class was repurposed from https://github.com/spotify/mobius-android-sample/blob/5778c008a8b7acb88adf5c2c652bed53de66fd80/todoapp/app/src/main/java/com/example/android/architecture/blueprints/todoapp/tasks/view/DeferredEventSource.java
 **/
class DeferredEventSource<E> : EventSource<E> {

  private val events: BlockingDeque<E> = LinkedBlockingDeque()

  override fun subscribe(eventConsumer: Consumer<E>): Disposable {
    val run = AtomicBoolean(true)
    val deliveryLock = Any()

    val thread = Thread {
      while (run.get()) {
        try {
          val event = events.take()

          synchronized(deliveryLock) {
            if (run.get()) {
              eventConsumer.accept(event)
            } else {
              events.putFirst(event)
            }
          }

        } catch (e: InterruptedException) {
          // Nothing to do here
        }
      }
    }

    thread.start()

    return Disposable {
      synchronized(deliveryLock) {
        run.set(false)
      }
      thread.interrupt()
      if (Thread.currentThread() != thread) {
        thread.join()
      }
    }
  }

  @Synchronized
  fun notify(event: E) {
    events.offer(event)
  }
}
