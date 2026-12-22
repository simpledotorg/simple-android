package org.simple.clinic.common.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

class TopAppBarTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val titleTag = "TITLE"

  @Test
  fun the_title_should_start_at_the_toolbar_title_inset_when_there_is_a_navigation_icon() {
    var expectedInset = Dp.Unspecified
    composeRule.setContent {
      expectedInset = dimensionResource(R.dimen.toolbar_title_inset_with_navigation)
      TopAppBarWithTitle(navigationIcon = { BackButton() })
    }

    composeRule.onNodeWithTag(titleTag).assertLeftPositionInRootIsEqualTo(expectedInset)
  }

  @Test
  fun the_title_should_start_at_the_toolbar_title_inset_when_there_is_no_navigation_icon() {
    var expectedInset = Dp.Unspecified
    composeRule.setContent {
      expectedInset = dimensionResource(R.dimen.toolbar_title_inset_with_navigation)
      TopAppBarWithTitle(navigationIcon = {})
    }

    composeRule.onNodeWithTag(titleTag).assertLeftPositionInRootIsEqualTo(expectedInset)
  }

  @Test
  fun the_title_should_start_at_a_custom_title_start_inset() {
    var expectedInset = Dp.Unspecified
    composeRule.setContent {
      expectedInset = dimensionResource(R.dimen.spacing_56)
      TopAppBarWithTitle(
          navigationIcon = { BackButton() },
          titleStartInset = expectedInset
      )
    }

    composeRule.onNodeWithTag(titleTag).assertLeftPositionInRootIsEqualTo(expectedInset)
  }

  @Composable
  private fun TopAppBarWithTitle(
      navigationIcon: @Composable () -> Unit,
      titleStartInset: Dp? = null,
  ) {
    SimpleTheme {
      if (titleStartInset != null) {
        TopAppBar(
            navigationIcon = navigationIcon,
            title = { Text(text = "Title", modifier = Modifier.testTag(titleTag)) },
            titleStartInset = titleStartInset
        )
      } else {
        TopAppBar(
            navigationIcon = navigationIcon,
            title = { Text(text = "Title", modifier = Modifier.testTag(titleTag)) }
        )
      }
    }
  }

  @Composable
  private fun BackButton() {
    IconButton(onClick = {}) {
      Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = null)
    }
  }
}
