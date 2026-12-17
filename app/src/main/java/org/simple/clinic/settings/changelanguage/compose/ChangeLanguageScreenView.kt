package org.simple.clinic.settings.changelanguage.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.settings.ProvidedLanguage
import org.simple.clinic.settings.changelanguage.ChangeLanguageListItem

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
          windowInsets = WindowInsets.statusBars,
          backgroundColor = SimpleTheme.colors.material.surface,
          contentColor = SimpleTheme.colors.material.onSurface,
          navigationIcon = {
            IconButton(
                modifier = Modifier.testTag(BACK_BUTTON_TEST_TAG),
                onClick = onBackClick
            ) {
              Icon(
                  painter = painterResource(R.drawable.ic_arrow_back_24dp),
                  contentDescription = null,
                  tint = SimpleTheme.colors.material.onSurface
              )
            }
          },
          title = {
            Text(
                text = stringResource(R.string.changelanguage_title),
                style = SimpleTheme.typography.material.h6
            )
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = item.isLanguageSelectedByUser,
                role = Role.RadioButton,
                onClick = onClick
            )
            .testTag(languageItemTestTag(item.language.languageCode))
            .padding(start = 20.dp, end = dimensionResource(R.dimen.spacing_16)),
        verticalAlignment = Alignment.CenterVertically
    ) {
      RadioButton(
          selected = item.isLanguageSelectedByUser,
          onClick = null,
          colors = RadioButtonDefaults.colors(selectedColor = SimpleTheme.colors.material.primary)
      )
      Spacer(modifier = Modifier.width(20.dp))
      Text(
          modifier = Modifier
              .weight(1f)
              .padding(vertical = dimensionResource(R.dimen.spacing_16)),
          text = item.language.displayName,
          style = SimpleTheme.typography.material.body1,
          color = if (item.isLanguageSelectedByUser) {
            SimpleTheme.colors.material.primary
          } else {
            SimpleTheme.colors.onSurface67
          }
      )
    }
    Divider(
        modifier = Modifier.padding(start = 64.dp, end = dimensionResource(R.dimen.spacing_16)),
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

@Preview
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
