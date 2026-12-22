package org.simple.clinic.scanid

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.scanid.compose.SCAN_ID_BACK_BUTTON_TEST_TAG
import org.simple.clinic.scanid.compose.SCAN_ID_ENTERED_CODE_CONTAINER_TEST_TAG
import org.simple.clinic.scanid.compose.SCAN_ID_ENTERED_CODE_ERROR_TEST_TAG
import org.simple.clinic.scanid.compose.SCAN_ID_ENTERED_CODE_TEST_TAG
import org.simple.clinic.scanid.compose.SCAN_ID_SCAN_ERROR_TEST_TAG
import org.simple.clinic.scanid.compose.SCAN_ID_SEARCHING_TEST_TAG
import org.simple.clinic.scanid.compose.SCAN_ID_VIEW_FINDER_TEST_TAG
import org.simple.clinic.scanid.compose.ScanSimpleIdScreenView

class ScanSimpleIdScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theTitleShouldBeShown() {
    val title = composeRule.activity.getString(R.string.scansimpleid_bp_passport_title)

    setContent(title = title)

    composeRule.onNodeWithText(title).assertIsDisplayed()
  }

  @Test
  fun clickingOnBackShouldNotifyTheScreen() {
    var clicks = 0
    setContent(onBackClick = { clicks++ })

    composeRule.onNodeWithTag(SCAN_ID_BACK_BUTTON_TEST_TAG).performClick()

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun typingACodeShouldUpdateTheEnteredCode() {
    var enteredCode by mutableStateOf(TextFieldValue(""))
    setContent(
        enteredCode = { enteredCode },
        onEnteredCodeChange = { enteredCode = it }
    )

    composeRule.onNodeWithTag(SCAN_ID_ENTERED_CODE_TEST_TAG).performTextInput("1234567")

    assertThat(enteredCode.text).isEqualTo("1234567")
  }

  @Test
  fun nonDigitCharactersShouldBeDroppedFromTheEnteredCode() {
    var enteredCode by mutableStateOf(TextFieldValue(""))
    setContent(
        enteredCode = { enteredCode },
        onEnteredCodeChange = { enteredCode = it }
    )

    composeRule.onNodeWithTag(SCAN_ID_ENTERED_CODE_TEST_TAG).performTextInput("123 45-67")

    assertThat(enteredCode.text).isEqualTo("1234567")
  }

  @Test
  fun pressingTheImeSearchActionShouldSearchTheEnteredCode() {
    var searches = 0
    setContent(onEnteredCodeSearch = { searches++ })

    composeRule.onNodeWithTag(SCAN_ID_ENTERED_CODE_TEST_TAG).performImeAction()

    assertThat(searches).isEqualTo(1)
  }

  @Test
  fun theEnteredCodeValidationErrorShouldBeShownWhenPresent() {
    val errorMessage = composeRule.activity.getString(R.string.scansimpleid_enteredcode_error_empty)

    setContent(enteredCodeErrorMessage = errorMessage)

    composeRule.onNodeWithTag(SCAN_ID_ENTERED_CODE_ERROR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(errorMessage).assertIsDisplayed()
  }

  @Test
  fun theEnteredCodeValidationErrorShouldNotBeShownWhenAbsent() {
    setContent(enteredCodeErrorMessage = null)

    composeRule.onNodeWithTag(SCAN_ID_ENTERED_CODE_ERROR_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theScanErrorShouldBeShownWhenTheQrCodeIsInvalid() {
    setContent(showScanError = true)

    composeRule.onNodeWithTag(SCAN_ID_SCAN_ERROR_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.scansimpleid_invalid_qr_code)).assertIsDisplayed()
  }

  @Test
  fun whenSearchingThenShowTheProgress() {
    setContent(showSearching = true)

    composeRule.onNodeWithTag(SCAN_ID_SEARCHING_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun whenTheQrCodeScannerIsHiddenThenHideTheViewFinderAndTheCameraPreview() {
    var isPreviewVisible: Boolean? = null
    setContent(showQrCodeScanner = false, cameraPreviewVisibility = { isPreviewVisible = it })

    composeRule.onNodeWithTag(SCAN_ID_VIEW_FINDER_TEST_TAG).assertDoesNotExist()
    assertThat(isPreviewVisible).isFalse()
  }

  @Test
  fun whenTheQrCodeScannerIsShownThenShowTheViewFinderAndTheCameraPreview() {
    var isPreviewVisible: Boolean? = null
    setContent(showQrCodeScanner = true, cameraPreviewVisibility = { isPreviewVisible = it })

    composeRule.onNodeWithTag(SCAN_ID_VIEW_FINDER_TEST_TAG).assertIsDisplayed()
    assertThat(isPreviewVisible).isTrue()
  }

  @Test
  fun whenTheEnteredCodeContainerIsHiddenThenDoNotShowIt() {
    setContent(showEnteredCodeContainer = false)

    composeRule.onNodeWithTag(SCAN_ID_ENTERED_CODE_CONTAINER_TEST_TAG).assertDoesNotExist()
    composeRule.onNodeWithTag(SCAN_ID_ENTERED_CODE_TEST_TAG).assertDoesNotExist()
  }

  private fun setContent(
      title: String = "BP Passport",
      enteredCode: () -> TextFieldValue = { TextFieldValue("") },
      showQrCodeScanner: Boolean = true,
      showSearching: Boolean = false,
      showScanError: Boolean = false,
      showEnteredCodeContainer: Boolean = true,
      enteredCodeErrorMessage: String? = null,
      onBackClick: () -> Unit = {},
      onEnteredCodeChange: (TextFieldValue) -> Unit = {},
      onEnteredCodeSearch: () -> Unit = {},
      cameraPreviewVisibility: (Boolean) -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        ScanSimpleIdScreenView(
            title = title,
            enteredCode = enteredCode(),
            showQrCodeScanner = showQrCodeScanner,
            showSearching = showSearching,
            showScanError = showScanError,
            showEnteredCodeContainer = showEnteredCodeContainer,
            enteredCodeErrorMessage = enteredCodeErrorMessage,
            onBackClick = onBackClick,
            onEnteredCodeChange = onEnteredCodeChange,
            onEnteredCodeSearch = onEnteredCodeSearch,
            cameraPreview = { cameraPreviewVisibility(it) }
        )
      }
    }
  }
}
