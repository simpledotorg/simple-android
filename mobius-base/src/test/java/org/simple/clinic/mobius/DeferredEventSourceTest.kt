package org.simple.clinic.mobius

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

class DeferredEventSourceTest {

  private val timeoutSeconds = 5L

  @Test
  fun `events should be delivered in the order they were notified`() {
    val eventSource = DeferredEventSource<Int>()
    val received = LinkedBlockingQueue<Int>()
    val disposable = eventSource.subscribe { received.put(it) }

    (1..10).forEach(eventSource::notify)

    assertThat(takeEvents(received, 10)).containsExactlyElementsIn(1..10).inOrder()
    disposable.dispose()
  }

  @Test
  fun `events notified while there is no subscriber should be delivered to the next subscriber`() {
    val eventSource = DeferredEventSource<Int>()
    eventSource.subscribe { }.dispose()

    eventSource.notify(1)
    eventSource.notify(2)

    val received = LinkedBlockingQueue<Int>()
    val disposable = eventSource.subscribe { received.put(it) }

    assertThat(takeEvents(received, 2)).containsExactly(1, 2).inOrder()
    disposable.dispose()
  }

  @Test
  fun `disposing should wait for the delivery thread to stop`() {
    val eventSource = DeferredEventSource<Int>()
    val deliveryThreads = LinkedBlockingQueue<Thread>()
    val disposable = eventSource.subscribe { deliveryThreads.put(Thread.currentThread()) }
    eventSource.notify(1)
    val deliveryThread = deliveryThreads.poll(timeoutSeconds, TimeUnit.SECONDS)!!

    disposable.dispose()

    assertThat(deliveryThread.isAlive).isFalse()
  }

  private fun takeEvents(queue: LinkedBlockingQueue<Int>, count: Int): List<Int> {
    return (1..count).map {
      queue.poll(timeoutSeconds, TimeUnit.SECONDS) ?: error("Expected $count events")
    }
  }
}
