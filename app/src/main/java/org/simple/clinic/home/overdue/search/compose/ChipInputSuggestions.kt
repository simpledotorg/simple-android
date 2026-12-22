package org.simple.clinic.home.overdue.search.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val CHIP_INPUT_SUGGESTIONS_TEST_TAG = "CHIP_INPUT_SUGGESTIONS"

private const val SUGGESTIONS_THRESHOLD = 2

@Composable
fun ChipInputSuggestions(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
  Surface(
      modifier = modifier.fillMaxWidth(),
      color = SimpleTheme.colors.material.surface,
      elevation = dimensionResource(R.dimen.spacing_2)
  ) {
    LazyColumn(modifier = Modifier.testTag(CHIP_INPUT_SUGGESTIONS_TEST_TAG)) {
      items(suggestions) { suggestion ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSuggestionClick(suggestion) }
                .padding(dimensionResource(R.dimen.spacing_16)),
            verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
              painter = painterResource(R.drawable.ic_search_24dp),
              contentDescription = null,
              tint = SimpleTheme.colors.material.onBackground
          )
          Text(
              modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_16)),
              text = suggestion,
              style = SimpleTheme.typography.material.body1,
              color = SimpleTheme.colors.material.onBackground
          )
        }
      }
    }
  }
}

fun filterChipInputSuggestions(
    suggestions: List<String>,
    query: String
): List<String> {
  if (query.length < SUGGESTIONS_THRESHOLD) return emptyList()

  val prefix = query.lowercase()

  return suggestions.filter { suggestion ->
    val suggestionText = suggestion.lowercase()

    suggestionText.startsWith(prefix) || suggestionText.split(" ").any { word -> word.startsWith(prefix) }
  }
}

@Preview
@Composable
private fun ChipInputSuggestionsPreview() {
  SimpleTheme {
    ChipInputSuggestions(
        suggestions = listOf("Babri", "Babulal Sharma", "Ram Nagar Babarpur Extension Colony Block C"),
        onSuggestionClick = {}
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun ChipInputSuggestionsBanglaPreview() {
  SimpleTheme {
    ChipInputSuggestions(
        suggestions = listOf("বাবরি", "বাবুলাল শর্মা", "রাম নগর বাবরপুর এক্সটেনশন কলোনি ব্লক সি"),
        onSuggestionClick = {}
    )
  }
}
