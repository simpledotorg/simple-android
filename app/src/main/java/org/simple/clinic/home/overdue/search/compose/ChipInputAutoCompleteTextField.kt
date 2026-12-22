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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val CHIP_INPUT_TEXT_FIELD_TEST_TAG = "CHIP_INPUT_TEXT_FIELD"
const val CHIP_INPUT_CHIP_TEST_TAG = "CHIP_INPUT_CHIP"
const val CHIP_INPUT_CHIP_REMOVE_TEST_TAG = "CHIP_INPUT_CHIP_REMOVE"

private const val MAX_ITEMS_IN_EACH_ROW = 3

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
  val accentColor = SimpleTheme.colors.material.primary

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
            .widthIn(min = dimensionResource(R.dimen.spacing_128))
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
  val chipColor = SimpleTheme.colors.material.primary
  val onChipColor = SimpleTheme.colors.material.onPrimary

  Row(
      modifier = Modifier
          .height(dimensionResource(R.dimen.spacing_32))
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
            .size(dimensionResource(R.dimen.spacing_18))
            .clickable(onClick = onRemoveClick)
            .testTag(CHIP_INPUT_CHIP_REMOVE_TEST_TAG),
        imageVector = Icons.Filled.Cancel,
        contentDescription = stringResource(R.string.overdue_search_remove_chip_content_description, text),
        tint = onChipColor
    )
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

@Preview(locale = "bn")
@Composable
private fun ChipInputAutoCompleteTextFieldBanglaPreview() {
  SimpleTheme {
    Surface {
      ChipInputAutoCompleteTextField(
          inputs = listOf("রামচন্দ্র শিবাজী ভোঁসলে দেশমুখ", "বাহাদুরগড় কালান"),
          query = TextFieldValue(""),
          hint = stringResource(R.string.overdue_search_hint),
          allowedCharacters = stringResource(R.string.instantsearch_allowed_characters),
          onQueryChange = {},
          onInputsChange = {}
      )
    }
  }
}

@Preview(locale = "bn")
@Composable
private fun ChipInputAutoCompleteTextFieldBanglaHintPreview() {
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
