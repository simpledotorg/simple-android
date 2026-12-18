package org.simple.clinic.home.overdue.search.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val CHIP_INPUT_TEXT_FIELD_TEST_TAG = "CHIP_INPUT_TEXT_FIELD"
const val CHIP_INPUT_CHIP_TEST_TAG = "CHIP_INPUT_CHIP"
const val CHIP_INPUT_CHIP_REMOVE_TEST_TAG = "CHIP_INPUT_CHIP_REMOVE"
const val CHIP_INPUT_SUGGESTIONS_TEST_TAG = "CHIP_INPUT_SUGGESTIONS"

private const val MAX_ITEMS_IN_EACH_ROW = 3
private const val SUGGESTIONS_THRESHOLD = 2

@Composable
fun ChipInputAutoCompleteTextField(
    inputs: List<String>,
    query: TextFieldValue,
    hint: String,
    allowedCharacters: String,
    onQueryChange: (TextFieldValue) -> Unit,
    onInputsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val accentColor = colorResource(org.simple.clinic.common.R.color.simple_light_blue_500)

  FlowRow(
      modifier = modifier
          .fillMaxWidth()
          .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null
          ) {
            focusRequester.requestFocus()
            keyboardController?.show()
          }
          .padding(vertical = dimensionResource(R.dimen.spacing_8)),
      horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_8)),
      verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_8)),
      itemVerticalAlignment = Alignment.CenterVertically,
      maxItemsInEachRow = MAX_ITEMS_IN_EACH_ROW
  ) {
    inputs.forEachIndexed { index, input ->
      InputChip(
          text = input,
          onRemoveClick = { onInputsChange(inputs.filterIndexed { inputIndex, _ -> inputIndex != index }) }
      )
    }

    BasicTextField(
        modifier = Modifier
            .weight(1f)
            .padding(horizontal = dimensionResource(R.dimen.spacing_4))
            .focusRequester(focusRequester)
            .onPreviewKeyEvent { keyEvent ->
              val canRemoveLastChip = keyEvent.key == Key.Backspace &&
                  keyEvent.type == KeyEventType.KeyDown &&
                  query.text.isBlank()

              if (canRemoveLastChip && inputs.isNotEmpty()) {
                onInputsChange(inputs.dropLast(1))
              }

              canRemoveLastChip
            }
            .semantics { contentDescription = hint }
            .testTag(CHIP_INPUT_TEXT_FIELD_TEST_TAG),
        value = query,
        onValueChange = { newValue ->
          val filteredText = newValue.text.filter { it in allowedCharacters }
          onQueryChange(
              if (filteredText == newValue.text) newValue
              else TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
          )
        },
        singleLine = true,
        textStyle = SimpleTheme.typography.body0.copy(color = SimpleTheme.colors.material.onSurface),
        cursorBrush = SolidColor(accentColor),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = {
              if (query.text.isNotBlank()) {
                onInputsChange(inputs + query.text)
                onQueryChange(TextFieldValue(""))
              }
            }
        ),
        decorationBox = { innerTextField ->
          Box {
            if (inputs.isEmpty() && query.text.isEmpty()) {
              Text(
                  text = hint,
                  style = SimpleTheme.typography.body0,
                  color = SimpleTheme.colors.onSurface67,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
              )
            }
            innerTextField()
          }
        }
    )
  }
}

@Composable
private fun InputChip(
    text: String,
    onRemoveClick: () -> Unit,
) {
  val chipColor = colorResource(org.simple.clinic.common.R.color.simple_light_blue_500)
  val onChipColor = Color.White

  Row(
      modifier = Modifier
          .height(32.dp)
          .background(color = chipColor, shape = CircleShape)
          .padding(start = dimensionResource(R.dimen.spacing_12), end = dimensionResource(R.dimen.spacing_8))
          .semantics(mergeDescendants = true) {}
          .testTag(CHIP_INPUT_CHIP_TEST_TAG),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
        modifier = Modifier.weight(1f, fill = false),
        text = text,
        style = SimpleTheme.typography.material.body2,
        color = onChipColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
    Box(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
    Icon(
        modifier = Modifier
            .size(18.dp)
            .clickable(onClick = onRemoveClick)
            .testTag(CHIP_INPUT_CHIP_REMOVE_TEST_TAG),
        imageVector = Icons.Filled.Cancel,
        contentDescription = null,
        tint = onChipColor
    )
  }
}

@Composable
fun ChipInputSuggestions(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
  Surface(
      modifier = modifier.fillMaxWidth(),
      color = Color.White,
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
private fun ChipInputAutoCompleteTextFieldEmptyPreview() {
  SimpleTheme {
    Surface {
      ChipInputAutoCompleteTextField(
          inputs = emptyList(),
          query = TextFieldValue(""),
          hint = stringResource(R.string.overdue_search_hint),
          allowedCharacters = stringResource(R.string.instantsearch_allowed_characters),
          onQueryChange = {},
          onInputsChange = {}
      )
    }
  }
}

@Preview
@Composable
private fun ChipInputAutoCompleteTextFieldWithInputsPreview() {
  SimpleTheme {
    Surface {
      ChipInputAutoCompleteTextField(
          inputs = listOf("Babri", "Ramesh"),
          query = TextFieldValue("Ani"),
          hint = stringResource(R.string.overdue_search_hint),
          allowedCharacters = stringResource(R.string.instantsearch_allowed_characters),
          onQueryChange = {},
          onInputsChange = {}
      )
    }
  }
}

@Preview
@Composable
private fun ChipInputAutoCompleteTextFieldLongTextPreview() {
  SimpleTheme {
    Surface {
      ChipInputAutoCompleteTextField(
          inputs = listOf(
              "Ramchandra Shivaji Bhosale Deshmukh",
              "Bahadurgarh Kalan Uttar Paschim Gram Panchayat",
              "Rani"
          ),
          query = TextFieldValue(""),
          hint = stringResource(R.string.overdue_search_hint),
          allowedCharacters = stringResource(R.string.instantsearch_allowed_characters),
          onQueryChange = {},
          onInputsChange = {}
      )
    }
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
