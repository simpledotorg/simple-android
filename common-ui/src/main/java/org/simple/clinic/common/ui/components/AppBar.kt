package org.simple.clinic.common.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.AppBarDefaults
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import androidx.compose.material.TopAppBar as MaterialTopAppBar

@Composable
fun TopAppBar(
    navigationIcon: @Composable () -> Unit,
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
    backgroundColor: Color = SimpleTheme.colors.toolbarPrimary,
    contentColor: Color = SimpleTheme.colors.onToolbarPrimary,
    elevation: Dp = AppBarDefaults.TopAppBarElevation,
    titleStartInset: Dp = dimensionResource(R.dimen.toolbar_title_inset_with_navigation),
) {
  val navigationSlotWidth = titleStartInset - dimensionResource(R.dimen.spacing_4)

  MaterialTopAppBar(
      modifier = modifier,
      windowInsets = WindowInsets.statusBars,
      backgroundColor = backgroundColor,
      contentColor = contentColor,
      elevation = elevation
  ) {
    CompositionLocalProvider(LocalContentAlpha provides 1.0f) {
      Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
            modifier = Modifier.widthIn(min = navigationSlotWidth),
            contentAlignment = Alignment.CenterStart
        ) {
          navigationIcon()
        }
        Box(modifier = Modifier.weight(1f)) {
          ProvideTextStyle(value = SimpleTheme.typography.material.h6) {
            title()
          }
        }

        if (actions != null) {
          Row(
              Modifier.fillMaxHeight(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically,
              content = actions
          )
        }
      }
    }
  }
}

@Preview
@Composable
private fun TopAppBarPreview() {
  SimpleTheme {
    TopAppBar(
        navigationIcon = {
          IconButton(onClick = { /*no-op*/ }) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = null)
          }
        },
        title = {
          Text(text = "Title")
        },
    )
  }
}

@Preview
@Composable
private fun TopAppBarWithActionsPreview() {
  SimpleTheme {
    TopAppBar(
        navigationIcon = {
          IconButton(onClick = { /*no-op*/ }) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = null)
          }
        },
        title = {
          Text(text = "Title")
        },
        actions = {
          IconButton(onClick = { /*no-op*/ }) {
            Icon(imageVector = Icons.Filled.Search, contentDescription = null)
          }
          IconButton(onClick = { /*no-op*/ }) {
            Icon(imageVector = Icons.Filled.MoreVert, contentDescription = null)
          }
        }
    )
  }
}

@Preview
@Composable
private fun TopAppBarWithSurfaceColorsPreview() {
  SimpleTheme {
    TopAppBar(
        navigationIcon = {
          IconButton(onClick = { /*no-op*/ }) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = null)
          }
        },
        title = {
          Text(text = "Title")
        },
        backgroundColor = SimpleTheme.colors.material.surface,
        contentColor = SimpleTheme.colors.material.onSurface
    )
  }
}
