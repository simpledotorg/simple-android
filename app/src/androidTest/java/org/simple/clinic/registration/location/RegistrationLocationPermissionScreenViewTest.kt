package org.simple.clinic.registration.location

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.registration.location.compose.LOCATION_PERMISSION_ALLOW_ACCESS_TEST_TAG
import org.simple.clinic.registration.location.compose.LOCATION_PERMISSION_BACK_BUTTON_TEST_TAG
import org.simple.clinic.registration.location.compose.LOCATION_PERMISSION_ILLUSTRATION_TEST_TAG
import org.simple.clinic.registration.location.compose.LOCATION_PERMISSION_SKIP_TEST_TAG
import org.simple.clinic.registration.location.compose.RegistrationLocationPermissionScreenView

class RegistrationLocationPermissionScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun thePermissionRationaleShouldBeShown() {
    val title = composeRule.activity.getString(R.string.registrationlocation_permission_rationale_title)

    setContent()

    composeRule.onNodeWithText(title).assertIsDisplayed()
  }

  @Test
  fun clickingOnAllowAccessShouldRequestTheLocationPermission() {
    var allowAccessClicks = 0
    setContent(onAllowAccessClick = { allowAccessClicks++ })

    composeRule.onNodeWithTag(LOCATION_PERMISSION_ALLOW_ACCESS_TEST_TAG).performClick()

    assertThat(allowAccessClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnSkipShouldNotifyTheScreen() {
    var skipClicks = 0
    setContent(onSkipClick = { skipClicks++ })

    composeRule.onNodeWithTag(LOCATION_PERMISSION_SKIP_TEST_TAG).performClick()

    assertThat(skipClicks).isEqualTo(1)
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    var backClicks = 0
    setContent(onBackClick = { backClicks++ })

    composeRule.onNodeWithTag(LOCATION_PERMISSION_BACK_BUTTON_TEST_TAG).performClick()

    assertThat(backClicks).isEqualTo(1)
  }

  @Test
  fun theIllustrationShouldBeCentredInTheScreenAtItsAspectRatio() {
    setContent()

    val rootBounds = composeRule.onRoot().getUnclippedBoundsInRoot()
    val illustrationBounds = composeRule.onNodeWithTag(LOCATION_PERMISSION_ILLUSTRATION_TEST_TAG).getUnclippedBoundsInRoot()

    val rootCentre = (rootBounds.top + rootBounds.bottom) / 2
    val illustrationCentre = (illustrationBounds.top + illustrationBounds.bottom) / 2
    val expectedHeight = illustrationBounds.width * 232 / 360

    assertThat(illustrationCentre.value).isWithin(1f).of(rootCentre.value)
    assertThat(illustrationBounds.height.value).isWithin(1f).of(expectedHeight.value)
    assertThat(illustrationBounds.width).isEqualTo(rootBounds.width)
  }

  private fun setContent(
      onBackClick: () -> Unit = {},
      onSkipClick: () -> Unit = {},
      onAllowAccessClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        RegistrationLocationPermissionScreenView(
            onBackClick = onBackClick,
            onSkipClick = onSkipClick,
            onAllowAccessClick = onAllowAccessClick
        )
      }
    }
  }
}
