package org.simple.clinic.selectstate

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.TestData
import org.simple.clinic.appconfig.State
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.selectstate.compose.SELECT_STATE_ERROR_TEST_TAG
import org.simple.clinic.selectstate.compose.SELECT_STATE_LIST_TEST_TAG
import org.simple.clinic.selectstate.compose.SELECT_STATE_PROGRESS_TEST_TAG
import org.simple.clinic.selectstate.compose.SELECT_STATE_RETRY_TEST_TAG
import org.simple.clinic.selectstate.compose.SelectStateScreenView

class SelectStateScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val andhraPradesh = TestData.state(displayName = "Andhra Pradesh")
  private val kerala = TestData.state(displayName = "Kerala")

  private var selectedState: State? = null
  private var retryClicks = 0

  @Test
  fun whenFetchingStatesThenTheProgressShouldBeShown() {
    setContent(showProgress = true)

    composeRule.onNodeWithTag(SELECT_STATE_PROGRESS_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithTag(SELECT_STATE_LIST_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(SELECT_STATE_ERROR_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theStatesShouldBeShownWithTheSelectedStateSelected() {
    setContent(states = SelectableStateItem.from(listOf(andhraPradesh, kerala), kerala))

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.select_state_title)).assertIsDisplayed()
    composeRule.onNodeWithText("Andhra Pradesh").assertIsNotSelected()
    composeRule.onNodeWithText("Kerala").assertIsSelected()
  }

  @Test
  fun theTitleShouldBeExposedAsAResourceIdForMaestro() {
    setContent(states = SelectableStateItem.from(listOf(andhraPradesh, kerala), null))

    composeRule
        .onNodeWithTag("select_state_title")
        .assertIsDisplayed()
        .assert(SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true))
  }

  @Test
  fun clickingOnAStateShouldSelectThatState() {
    setContent(states = SelectableStateItem.from(listOf(andhraPradesh, kerala), null))

    composeRule.onNodeWithText("Andhra Pradesh").performClick()

    assertThat(selectedState).isEqualTo(andhraPradesh)
  }

  @Test
  fun whenThereIsAnErrorThenTheErrorMessageShouldBeShown() {
    setContent(errorMessage = R.string.select_state_networkerror)

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.select_state_networkerror)).assertIsDisplayed()
  }

  @Test
  fun clickingOnRetryShouldNotifyTheScreen() {
    setContent(errorMessage = R.string.select_state_genericerror)

    composeRule.onNodeWithTag(SELECT_STATE_RETRY_TEST_TAG).performClick()

    assertThat(retryClicks).isEqualTo(1)
  }

  private fun setContent(
      showProgress: Boolean = false,
      states: List<SelectableStateItem>? = null,
      errorMessage: Int? = null
  ) {
    composeRule.setContent {
      SimpleTheme {
        SelectStateScreenView(
            showProgress = showProgress,
            states = states,
            errorMessage = errorMessage,
            onStateClick = { selectedState = it },
            onRetryClick = { retryClicks++ }
        )
      }
    }
  }
}
