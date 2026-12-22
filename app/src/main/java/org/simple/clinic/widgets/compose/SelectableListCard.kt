package org.simple.clinic.widgets.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.components.RadioButtonRow
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.theme.textPrimary

data class SelectableListCardTestTags(
    val title: String = "",
    val list: String = "",
    val progress: String = "",
    val error: String = "",
    val retry: String = "",
)

@Composable
fun SelectableListCard(
    title: String,
    isLoading: Boolean,
    errorMessage: String?,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    titlePadding: PaddingValues = PaddingValues(top = dimensionResource(R.dimen.spacing_24)),
    listModifier: Modifier = Modifier,
    errorMessagePadding: PaddingValues = PaddingValues(dimensionResource(R.dimen.spacing_0)),
    retryButtonPadding: PaddingValues = PaddingValues(
        start = dimensionResource(R.dimen.spacing_40),
        top = dimensionResource(R.dimen.spacing_24),
        end = dimensionResource(R.dimen.spacing_40)
    ),
    testTags: SelectableListCardTestTags = SelectableListCardTestTags(),
    content: LazyListScope.() -> Unit,
) {
  Card(
      modifier = modifier.fillMaxWidth(),
      shape = SimpleTheme.shapes.small
  ) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(R.dimen.spacing_128)),
        contentAlignment = Alignment.Center
    ) {
      when {
        isLoading -> CircularProgressIndicator(modifier = Modifier.testTag(testTags.progress))
        errorMessage != null -> SelectableListError(
            message = errorMessage,
            onRetryClick = onRetryClick,
            messagePadding = errorMessagePadding,
            retryButtonPadding = retryButtonPadding,
            testTags = testTags
        )

        else -> Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
              modifier = Modifier
                  .padding(titlePadding)
                  .semantics { testTagsAsResourceId = true }
                  .testTag(testTags.title),
              text = title,
              style = SimpleTheme.typography.material.h6,
              color = SimpleTheme.colors.textPrimary
          )

          LazyColumn(
              modifier = listModifier
                  .fillMaxWidth()
                  .weight(1f, fill = false)
                  .selectableGroup()
                  .testTag(testTags.list),
              contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.spacing_8)),
              content = content
          )
        }
      }
    }
  }
}

fun <T> LazyListScope.selectableListItems(
    items: List<T>,
    itemKey: (T) -> Any,
    itemContent: @Composable (T) -> Unit,
) {
  itemsIndexed(items = items, key = { index, item -> "$index-${itemKey(item)}" }) { _, item ->
    itemContent(item)
  }
}

@Composable
fun SelectableListItem(
    text: String,
    selected: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    radioStartPadding: PaddingValues = PaddingValues(start = dimensionResource(R.dimen.spacing_16)),
) {
  Column(modifier = modifier.fillMaxWidth()) {
    RadioButtonRow(
        text = text,
        selected = selected,
        onClick = onClick,
        textColor = SimpleTheme.colors.textPrimary,
        textPadding = PaddingValues(dimensionResource(R.dimen.spacing_16)),
        contentPadding = radioStartPadding
    )

    Box(
        modifier = Modifier
            .padding(horizontal = dimensionResource(R.dimen.spacing_16))
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.spacing_1))
            .background(if (showDivider) SimpleTheme.colors.onSurface11 else Color.Transparent)
    )
  }
}

@Composable
private fun SelectableListError(
    message: String,
    onRetryClick: () -> Unit,
    messagePadding: PaddingValues,
    retryButtonPadding: PaddingValues,
    testTags: SelectableListCardTestTags,
) {
  Column(
      modifier = Modifier
          .fillMaxWidth()
          .testTag(testTags.error),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier.padding(messagePadding),
        text = message,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.onSurface67
    )

    OutlinedButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(retryButtonPadding)
            .testTag(testTags.retry),
        onClick = onRetryClick
    ) {
      Text(text = stringResource(R.string.selectcountry_retry).uppercase())
    }
  }
}

@Preview
@Composable
private fun SelectableListCardPreview() {
  SimpleTheme {
    SelectableListCard(
        title = stringResource(R.string.selectcountry_title),
        isLoading = false,
        errorMessage = null,
        onRetryClick = {}
    ) {
      selectableListItems(items = listOf("India", "Bangladesh", "Ethiopia"), itemKey = { it }) { country ->
        SelectableListItem(
            text = country,
            selected = country == "Bangladesh",
            showDivider = country != "Ethiopia",
            onClick = {}
        )
      }
    }
  }
}

@Preview
@Composable
private fun SelectableListCardLoadingPreview() {
  SimpleTheme {
    SelectableListCard(
        title = stringResource(R.string.selectcountry_title),
        isLoading = true,
        errorMessage = null,
        onRetryClick = {}
    ) {}
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun SelectableListCardErrorPreview() {
  SimpleTheme {
    SelectableListCard(
        title = stringResource(R.string.selectcountry_title),
        isLoading = false,
        errorMessage = stringResource(R.string.selectcountry_networkerror),
        onRetryClick = {}
    ) {}
  }
}
