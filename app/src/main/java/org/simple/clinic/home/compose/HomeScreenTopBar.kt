package org.simple.clinic.home.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Badge
import androidx.compose.material.BadgedBox
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.TabRowDefaults
import androidx.compose.material.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import java.text.NumberFormat
import java.util.Locale
import org.simple.clinic.common.ui.components.TextButton
import androidx.compose.foundation.layout.defaultMinSize

const val FACILITY_SELECT_BUTTON_TEST_TAG = "HOME_FACILITY_SELECT_BUTTON"
const val HELP_BUTTON_TEST_TAG = "HOME_HELP_BUTTON"
const val SETTINGS_BUTTON_TEST_TAG = "HOME_SETTINGS_BUTTON"
const val OVERDUE_COUNT_BADGE_TEST_TAG = "HOME_OVERDUE_COUNT_BADGE"

fun homeTabTestTag(index: Int) = "HOME_TAB_$index"

private const val BADGE_MAX_NUMBER = 9999
private const val UNSELECTED_TAB_ALPHA = 0.6f

@Composable
fun HomeScreenTopBar(
    facilityName: String,
    tabTitles: List<Int>,
    selectedTabIndex: Int,
    badgedTabIndex: Int,
    badgeCount: Int?,
    onFacilityClick: () -> Unit,
    onHelpClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTabClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
  val toolbarColor = SimpleTheme.colors.toolbarPrimary
  val onToolbarColor = SimpleTheme.colors.onToolbarPrimary

  Column(
      modifier = modifier
          .fillMaxWidth()
          .background(toolbarColor)
          .statusBarsPadding()
  ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = dimensionResource(R.dimen.spacing_16)),
        verticalAlignment = Alignment.CenterVertically
    ) {
      Image(
          painter = painterResource(R.drawable.ic_icons_logo),
          contentDescription = null
      )

      Box(modifier = Modifier.weight(1f)) {
        TextButton(
            modifier = Modifier
                .defaultMinSize(minHeight = ButtonDefaults.MinHeight)
                .testTag(FACILITY_SELECT_BUTTON_TEST_TAG),
            colors = ButtonDefaults.textButtonColors(contentColor = onToolbarColor),
            onClick = onFacilityClick
        ) {
          Text(
              modifier = Modifier.weight(1f, fill = false),
              text = facilityName,
              style = SimpleTheme.typography.material.h6,
              textAlign = TextAlign.Start,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_4)))
          Icon(
              painter = painterResource(R.drawable.ic_keyboard_arrow_down_24dp),
              contentDescription = null,
              tint = onToolbarColor
          )
        }
      }

      val helpButtonShape = RoundedCornerShape(dimensionResource(R.dimen.spacing_4))
      Box(
          modifier = Modifier
              .padding(end = dimensionResource(R.dimen.spacing_16))
              .heightIn(min = dimensionResource(R.dimen.spacing_24))
              .testTag(HELP_BUTTON_TEST_TAG)
              .clip(helpButtonShape)
              .background(colorResource(org.simple.clinic.common.R.color.black_24), helpButtonShape)
              .clickable(role = Role.Button, onClick = onHelpClick)
              .padding(
                  PaddingValues(
                      horizontal = dimensionResource(R.dimen.spacing_8),
                      vertical = dimensionResource(R.dimen.spacing_4)
                  )
              ),
          contentAlignment = Alignment.Center
      ) {
        Text(
            text = stringResource(R.string.home_help).uppercase(),
            style = SimpleTheme.typography.material.button,
            color = onToolbarColor
        )
      }

      IconButton(
          modifier = Modifier.testTag(SETTINGS_BUTTON_TEST_TAG),
          onClick = onSettingsClick
      ) {
        Icon(
            painter = painterResource(R.drawable.ic_settings_24dp),
            contentDescription = stringResource(R.string.home_settings),
            tint = onToolbarColor
        )
      }
    }

    TabRow(
        selectedTabIndex = selectedTabIndex,
        backgroundColor = toolbarColor,
        contentColor = onToolbarColor,
        divider = {},
        indicator = { tabPositions ->
          TabRowDefaults.Indicator(
              modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
              height = dimensionResource(R.dimen.spacing_4),
              color = SimpleTheme.colors.material.error
          )
        }
    ) {
      tabTitles.forEachIndexed { index, title ->
        Tab(
            modifier = Modifier.testTag(homeTabTestTag(index)),
            selected = index == selectedTabIndex,
            selectedContentColor = onToolbarColor,
            unselectedContentColor = onToolbarColor.copy(alpha = UNSELECTED_TAB_ALPHA),
            onClick = { onTabClick(index) },
            text = {
              val titleText = stringResource(title).uppercase()
              if (index == badgedTabIndex && badgeCount != null) {
                BadgedBox(
                    badge = {
                      Badge(modifier = Modifier.testTag(OVERDUE_COUNT_BADGE_TEST_TAG)) {
                        Text(text = badgeText(badgeCount))
                      }
                    }
                ) {
                  Text(text = titleText, maxLines = 1)
                }
              } else {
                Text(text = titleText, maxLines = 1)
              }
            }
        )
      }
    }
  }
}

private fun badgeText(count: Int): String {
  val locale = Locale.getDefault(Locale.Category.FORMAT)
  return if (count > BADGE_MAX_NUMBER) {
    String.format(locale, "%d+", BADGE_MAX_NUMBER)
  } else {
    NumberFormat.getInstance(locale).format(count)
  }
}

@Preview
@Composable
private fun HomeScreenTopBarPreview() {
  SimpleTheme {
    HomeScreenTopBar(
        facilityName = "CHC Bagta",
        tabTitles = listOf(R.string.tab_patient, R.string.tab_overdue, R.string.tab_progress),
        selectedTabIndex = 0,
        badgedTabIndex = 1,
        badgeCount = 12,
        onFacilityClick = {},
        onHelpClick = {},
        onSettingsClick = {},
        onTabClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun HomeScreenTopBarLongTextPreview() {
  SimpleTheme {
    HomeScreenTopBar(
        facilityName = "Community Health Centre Bagta Rural District Hospital",
        tabTitles = listOf(R.string.tab_patient, R.string.tab_overdue, R.string.tab_progress),
        selectedTabIndex = 1,
        badgedTabIndex = 1,
        badgeCount = 123456,
        onFacilityClick = {},
        onHelpClick = {},
        onSettingsClick = {},
        onTabClick = {}
    )
  }
}
