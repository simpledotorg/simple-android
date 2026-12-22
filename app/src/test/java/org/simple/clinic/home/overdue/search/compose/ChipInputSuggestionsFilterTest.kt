package org.simple.clinic.home.overdue.search.compose

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ChipInputSuggestionsFilterTest {

  private val suggestions = listOf("Babri", "Ram Babu", "Anish", "Rambabu Nagar")

  @Test
  fun `queries shorter than two characters should not show any suggestions`() {
    assertThat(filterChipInputSuggestions(suggestions, "B")).isEmpty()
  }

  @Test
  fun `suggestions that start with the query should be shown`() {
    assertThat(filterChipInputSuggestions(suggestions, "an")).containsExactly("Anish")
  }

  @Test
  fun `suggestions with a word that starts with the query should be shown`() {
    assertThat(filterChipInputSuggestions(suggestions, "Bab")).containsExactly("Babri", "Ram Babu").inOrder()
  }

  @Test
  fun `suggestions that only contain the query in the middle of a word should not be shown`() {
    assertThat(filterChipInputSuggestions(suggestions, "nis")).isEmpty()
  }
}
