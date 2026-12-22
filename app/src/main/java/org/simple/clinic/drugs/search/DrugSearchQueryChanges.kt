package org.simple.clinic.drugs.search

import io.reactivex.Observable
import io.reactivex.Scheduler
import java.time.Duration
import java.util.concurrent.TimeUnit

fun restorableSearchQuery(savedSearchQuery: String?): String? {
  return savedSearchQuery?.takeIf { it.isNotBlank() }
}

fun searchQueryChangedEvents(
    searchQueryTextChanges: Observable<String>,
    restoredSearchQuery: String?,
    debounceDuration: Duration,
    scheduler: Scheduler
): Observable<SearchQueryChanged> {
  val debouncedTextChanges = searchQueryTextChanges.debounce(debounceDuration.toMillis(), TimeUnit.MILLISECONDS, scheduler)
  val textChanges = if (restoredSearchQuery != null) debouncedTextChanges.startWith(restoredSearchQuery) else debouncedTextChanges

  return textChanges.map { searchQuery -> SearchQueryChanged(searchQuery.trim()) }
}
