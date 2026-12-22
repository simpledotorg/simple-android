package org.simple.clinic.drugs.search

import com.google.common.truth.Truth.assertThat
import io.reactivex.schedulers.TestScheduler
import io.reactivex.subjects.PublishSubject
import org.junit.Test
import java.time.Duration
import java.util.concurrent.TimeUnit

class DrugSearchQueryChangesTest {

  private val searchQueryTextChanges = PublishSubject.create<String>()
  private val scheduler = TestScheduler()

  @Test
  fun `a saved search query that is not blank must be restored`() {
    assertThat(restorableSearchQuery("Amlo")).isEqualTo("Amlo")
  }

  @Test
  fun `a saved search query that is blank must not be restored`() {
    assertThat(restorableSearchQuery(null)).isNull()
    assertThat(restorableSearchQuery("")).isNull()
    assertThat(restorableSearchQuery("   ")).isNull()
  }

  @Test
  fun `the restored search query must be searched immediately without waiting for the debounce`() {
    // when
    val testObserver = searchQueryChangedEvents(
        searchQueryTextChanges = searchQueryTextChanges,
        restoredSearchQuery = " Amlo ",
        debounceDuration = Duration.ofMillis(500),
        scheduler = scheduler
    ).test()

    // then
    testObserver
        .assertValues(SearchQueryChanged("Amlo"))
        .assertNotComplete()
  }

  @Test
  fun `typed search queries must be debounced and trimmed after the restored search query`() {
    // given
    val testObserver = searchQueryChangedEvents(
        searchQueryTextChanges = searchQueryTextChanges,
        restoredSearchQuery = "Amlo",
        debounceDuration = Duration.ofMillis(500),
        scheduler = scheduler
    ).test()

    // when
    searchQueryTextChanges.onNext("Amlod")
    scheduler.advanceTimeBy(200, TimeUnit.MILLISECONDS)
    searchQueryTextChanges.onNext("Amlodipine ")
    scheduler.advanceTimeBy(499, TimeUnit.MILLISECONDS)

    // then
    testObserver.assertValues(SearchQueryChanged("Amlo"))

    // when
    scheduler.advanceTimeBy(1, TimeUnit.MILLISECONDS)

    // then
    testObserver
        .assertValues(SearchQueryChanged("Amlo"), SearchQueryChanged("Amlodipine"))
        .assertNotComplete()
  }

  @Test
  fun `nothing must be searched until a search query is typed when there is no restored search query`() {
    // given
    val testObserver = searchQueryChangedEvents(
        searchQueryTextChanges = searchQueryTextChanges,
        restoredSearchQuery = null,
        debounceDuration = Duration.ofMillis(500),
        scheduler = scheduler
    ).test()

    // then
    testObserver.assertNoValues()

    // when
    searchQueryTextChanges.onNext("Telmi")
    scheduler.advanceTimeBy(500, TimeUnit.MILLISECONDS)

    // then
    testObserver
        .assertValues(SearchQueryChanged("Telmi"))
        .assertNotComplete()
  }
}
