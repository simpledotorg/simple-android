package org.simple.clinic.widgets.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.SearchTextField
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun SearchTopAppBar(
    onBackClick: () -> Unit,
    showProgress: Boolean,
    modifier: Modifier = Modifier,
    backButtonTestTag: String = "",
    progressTestTag: String = "",
    actions: (@Composable RowScope.() -> Unit)? = null,
    field: @Composable BoxScope.() -> Unit,
) {
  val barHeight = dimensionResource(R.dimen.spacing_56)

  Surface(
      modifier = modifier,
      color = SimpleTheme.colors.material.surface,
      elevation = dimensionResource(R.dimen.elevation_search_toolbar)
  ) {
    Column(modifier = Modifier.statusBarsPadding()) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = barHeight)
      ) {
        Box(
            modifier = Modifier.size(barHeight),
            contentAlignment = Alignment.Center
        ) {
          IconButton(
              modifier = Modifier.testTag(backButtonTestTag),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null,
                tint = SimpleTheme.colors.material.onSurface
            )
          }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = barHeight),
            contentAlignment = Alignment.CenterStart,
            content = field
        )

        if (actions != null) {
          Row(
              modifier = Modifier.height(barHeight),
              verticalAlignment = Alignment.CenterVertically,
              content = actions
          )
        }
      }

      if (showProgress) {
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(progressTestTag),
            color = colorResource(org.simple.clinic.common.R.color.simple_light_blue_500)
        )
      }
    }
  }
}

@Preview
@Composable
private fun SearchTopAppBarPreview() {
  SimpleTheme {
    SearchTopAppBar(
        onBackClick = {},
        showProgress = false
    ) {
      SearchTextField(
          value = TextFieldValue(""),
          onValueChange = {},
          hint = stringResource(R.string.instantsearch_hint)
      )
    }
  }
}

@Preview
@Composable
private fun SearchTopAppBarInProgressPreview() {
  SimpleTheme {
    SearchTopAppBar(
        onBackClick = {},
        showProgress = true,
        actions = {
          IconButton(onClick = {}) {
            Icon(
                painter = painterResource(R.drawable.ic_qr_code_scanner),
                contentDescription = null,
                tint = colorResource(org.simple.clinic.common.R.color.simple_light_blue_500)
            )
          }
        }
    ) {
      SearchTextField(
          value = TextFieldValue("Anish"),
          onValueChange = {},
          hint = stringResource(R.string.instantsearch_hint)
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun SearchTopAppBarLongTextPreview() {
  SimpleTheme {
    SearchTopAppBar(
        onBackClick = {},
        showProgress = false
    ) {
      SearchTextField(
          value = TextFieldValue(""),
          onValueChange = {},
          hint = stringResource(R.string.instantsearch_hint)
      )
    }
  }
}
