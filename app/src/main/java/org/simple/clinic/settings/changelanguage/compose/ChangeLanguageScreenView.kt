package org.simple.clinic.settings.changelanguage.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import org.simple.clinic.common.ui.components.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.settings.ProvidedLanguage
import org.simple.clinic.settings.changelanguage.ChangeLanguageListItem
import org.simple.clinic.common.ui.components.RadioButtonRow

const val DONE_BUTTON_TEST_TAG = "CHANGE_LANGUAGE_DONE_BUTTON"
const val BACK_BUTTON_TEST_TAG = "CHANGE_LANGUAGE_BACK_BUTTON"

fun languageItemTestTag(languageCode: String) = "CHANGE_LANGUAGE_ITEM_$languageCode"

@Composable
fun ChangeLanguageScreenView(
    languages: List<ChangeLanguageListItem>,
    isDoneButtonEnabled: Boolean,
    onBackClick: () -> Unit,
    onLanguageClick: (ProvidedLanguage) -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Surface(
      modifier = modifier.fillMaxSize(),
      color = SimpleTheme.colors.material.background
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      TopAppBar(
          backgroundColor = SimpleTheme.colors.material.surface,
          contentColor = SimpleTheme.colors.material.onSurface,
          navigationIcon = {
            IconButton(
                modifier = Modifier.testTag(BACK_BUTTON_TEST_TAG),
                onClick = onBackClick
            ) {
              Icon(
                  painter = painterResource(R.drawable.ic_arrow_back_24dp),
                  contentDescription = null
              )
            }
          },
          title = {
            Text(text = stringResource(R.string.changelanguage_title))
          }
      )

      LazyColumn(
          modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
          contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.spacing_16))
      ) {
        items(
            items = languages,
            key = { it.language.languageCode }
        ) { item ->
          LanguageItem(
              item = item,
              onClick = { onLanguageClick(item.language) }
          )
        }
      }

      FilledButton(
          modifier = Modifier
              .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
              .padding(dimensionResource(R.dimen.spacing_16))
              .fillMaxWidth()
              .testTag(DONE_BUTTON_TEST_TAG),
          enabled = isDoneButtonEnabled,
          icon = {
            Icon(
                painter = painterResource(R.drawable.ic_done_24dp),
                contentDescription = null
            )
          },
          onClick = onDoneClick
      ) {
        Text(text = stringResource(R.string.changelanguage_done).uppercase())
      }
    }
  }
}

@Composable
private fun LanguageItem(
    item: ChangeLanguageListItem,
    onClick: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    RadioButtonRow(
        modifier = Modifier.testTag(languageItemTestTag(item.language.languageCode)),
        text = item.language.displayName,
        selected = item.isLanguageSelectedByUser,
        onClick = onClick,
        textColor = if (item.isLanguageSelectedByUser) {
          SimpleTheme.colors.material.primary
        } else {
          SimpleTheme.colors.onSurface67
        },
        textPadding = PaddingValues(dimensionResource(R.dimen.spacing_16)),
        contentPadding = PaddingValues(start = dimensionResource(R.dimen.spacing_16), end = dimensionResource(R.dimen.spacing_16))
    )
    Divider(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_64), end = dimensionResource(R.dimen.spacing_16)),
        color = SimpleTheme.colors.onSurface11
    )
  }
}

private val previewLanguages = listOf(
    ChangeLanguageListItem(ProvidedLanguage(displayName = "English", languageCode = "en-IN"), isLanguageSelectedByUser = false),
    ChangeLanguageListItem(ProvidedLanguage(displayName = "हिंदी", languageCode = "hi-IN"), isLanguageSelectedByUser = true),
    ChangeLanguageListItem(ProvidedLanguage(displayName = "বাংলা", languageCode = "bn-BD"), isLanguageSelectedByUser = false),
)

@Preview
@Composable
private fun ChangeLanguageScreenViewPreview() {
  SimpleTheme {
    ChangeLanguageScreenView(
        languages = previewLanguages,
        isDoneButtonEnabled = true,
        onBackClick = {},
        onLanguageClick = {},
        onDoneClick = {}
    )
  }
}

@Preview
@Composable
private fun ChangeLanguageScreenViewNoSelectionPreview() {
  SimpleTheme {
    ChangeLanguageScreenView(
        languages = previewLanguages.map { it.copy(isLanguageSelectedByUser = false) },
        isDoneButtonEnabled = false,
        onBackClick = {},
        onLanguageClick = {},
        onDoneClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun ChangeLanguageScreenViewLongTextPreview() {
  SimpleTheme {
    ChangeLanguageScreenView(
        languages = listOf(
            ChangeLanguageListItem(
                ProvidedLanguage(
                    displayName = "A language with a very long display name that does not fit on a single line",
                    languageCode = "xx-XX"
                ),
                isLanguageSelectedByUser = true
            )
        ) + previewLanguages,
        isDoneButtonEnabled = true,
        onBackClick = {},
        onLanguageClick = {},
        onDoneClick = {}
    )
  }
}
