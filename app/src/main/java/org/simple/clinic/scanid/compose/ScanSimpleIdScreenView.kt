package org.simple.clinic.scanid.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.components.focusUnderline
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.ErrorText

const val SCAN_ID_BACK_BUTTON_TEST_TAG = "SCAN_ID_BACK_BUTTON"
const val SCAN_ID_VIEW_FINDER_TEST_TAG = "SCAN_ID_VIEW_FINDER"
const val SCAN_ID_SEARCHING_TEST_TAG = "SCAN_ID_SEARCHING"
const val SCAN_ID_ENTERED_CODE_CONTAINER_TEST_TAG = "SCAN_ID_ENTERED_CODE_CONTAINER"
const val SCAN_ID_ENTERED_CODE_TEST_TAG = "SCAN_ID_ENTERED_CODE"
const val SCAN_ID_SCAN_ERROR_TEST_TAG = "SCAN_ID_SCAN_ERROR"
const val SCAN_ID_ENTERED_CODE_ERROR_TEST_TAG = "SCAN_ID_ENTERED_CODE_ERROR"

@Composable
fun ScanSimpleIdScreenView(
    title: String,
    enteredCode: TextFieldValue,
    showQrCodeScanner: Boolean,
    showSearching: Boolean,
    showScanError: Boolean,
    showEnteredCodeContainer: Boolean,
    enteredCodeErrorMessage: String?,
    onBackClick: () -> Unit,
    onEnteredCodeChange: (TextFieldValue) -> Unit,
    onEnteredCodeSearch: () -> Unit,
    modifier: Modifier = Modifier,
    cameraPreview: @Composable (visible: Boolean) -> Unit = {},
) {
  Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
      TopAppBar(
          modifier = Modifier.zIndex(1f),
          navigationIcon = {
            IconButton(
                modifier = Modifier.testTag(SCAN_ID_BACK_BUTTON_TEST_TAG),
                onClick = onBackClick
            ) {
              Icon(
                  painter = painterResource(R.drawable.ic_arrow_back_24dp),
                  contentDescription = null
              )
            }
          },
          title = {
            Text(text = title)
          }
      )

      Box(
          modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .clipToBounds()
      ) {
        cameraPreview(showQrCodeScanner)
      }
    }

    if (showQrCodeScanner) {
      Image(
          modifier = Modifier
              .align(Alignment.Center)
              .testTag(SCAN_ID_VIEW_FINDER_TEST_TAG),
          painter = painterResource(R.drawable.ic_scan_qr_viewfinder),
          contentDescription = null
      )
    }

    if (showEnteredCodeContainer) {
      EnteredCodeCard(
          modifier = Modifier
              .align(Alignment.BottomCenter)
              .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_16),
                  bottom = dimensionResource(R.dimen.spacing_16)
              ),
          enteredCode = enteredCode,
          showScanError = showScanError,
          enteredCodeErrorMessage = enteredCodeErrorMessage,
          onEnteredCodeChange = onEnteredCodeChange,
          onEnteredCodeSearch = onEnteredCodeSearch
      )
    }

    if (showSearching) {
      Box(
          modifier = Modifier
              .fillMaxSize()
              .background(colorResource(R.color.scrim_color))
              .testTag(SCAN_ID_SEARCHING_TEST_TAG),
          contentAlignment = Alignment.Center
      ) {
        CircularProgressIndicator()
      }
    }
  }
}

@Composable
private fun EnteredCodeCard(
    enteredCode: TextFieldValue,
    showScanError: Boolean,
    enteredCodeErrorMessage: String?,
    onEnteredCodeChange: (TextFieldValue) -> Unit,
    onEnteredCodeSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Card(
      modifier = modifier
          .fillMaxWidth()
          .testTag(SCAN_ID_ENTERED_CODE_CONTAINER_TEST_TAG),
      shape = SimpleTheme.shapes.small,
      backgroundColor = SimpleTheme.colors.material.surface
  ) {
    Column(
        modifier = Modifier.padding(
            top = dimensionResource(R.dimen.spacing_16),
            bottom = dimensionResource(R.dimen.spacing_16)
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      if (showScanError) {
        ErrorText(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimensionResource(R.dimen.spacing_8),
                    end = dimensionResource(R.dimen.spacing_8),
                    bottom = dimensionResource(R.dimen.spacing_16)
                )
                .testTag(SCAN_ID_SCAN_ERROR_TEST_TAG),
            text = stringResource(R.string.scansimpleid_invalid_qr_code),
            textAlign = TextAlign.Center
        )
      }

      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = dimensionResource(R.dimen.spacing_8)),
          text = stringResource(R.string.scansimpleid_type_number),
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.material.onSurface,
          textAlign = TextAlign.Center
      )

      EnteredCodeTextField(
          enteredCode = enteredCode,
          onEnteredCodeChange = onEnteredCodeChange,
          onEnteredCodeSearch = onEnteredCodeSearch
      )

      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  horizontal = dimensionResource(R.dimen.spacing_8),
                  vertical = dimensionResource(R.dimen.spacing_4)
              ),
          text = stringResource(R.string.scansimpleid_bp_passport_or_national_health_id),
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.material.onSurface,
          textAlign = TextAlign.Center
      )

      if (enteredCodeErrorMessage != null) {
        ErrorText(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.spacing_8),
                    vertical = dimensionResource(R.dimen.spacing_4)
                )
                .testTag(SCAN_ID_ENTERED_CODE_ERROR_TEST_TAG),
            text = enteredCodeErrorMessage,
            textAlign = TextAlign.Center
        )
      }
    }
  }
}

@Composable
private fun EnteredCodeTextField(
    enteredCode: TextFieldValue,
    onEnteredCodeChange: (TextFieldValue) -> Unit,
    onEnteredCodeSearch: () -> Unit,
) {
  val hint = stringResource(R.string.scansimpleid_hint_short_code)
  val interactionSource = remember { MutableInteractionSource() }
  val isFocused by interactionSource.collectIsFocusedAsState()
  val textStyle = SimpleTheme.typography.material.h6.copy(
      color = SimpleTheme.colors.material.onSurface,
      textAlign = TextAlign.Center
  )
  val horizontalPadding = dimensionResource(R.dimen.spacing_16)
  val textMeasurer = rememberTextMeasurer()
  val hintWidth = with(LocalDensity.current) {
    textMeasurer.measure(text = hint, style = textStyle, maxLines = 1).size.width.toDp()
  }

  BasicTextField(
      modifier = Modifier
          .width(hintWidth + horizontalPadding * 2)
          .semantics { contentDescription = hint }
          .testTag(SCAN_ID_ENTERED_CODE_TEST_TAG),
      value = enteredCode,
      onValueChange = { newValue ->
        val filteredText = newValue.text.filter { it in '0'..'9' }
        onEnteredCodeChange(
            if (filteredText == newValue.text) newValue
            else TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
        )
      },
      singleLine = true,
      textStyle = textStyle,
      cursorBrush = SolidColor(SimpleTheme.colors.material.primary),
      keyboardOptions = KeyboardOptions(
          keyboardType = KeyboardType.Number,
          imeAction = ImeAction.Search
      ),
      keyboardActions = KeyboardActions(onSearch = { onEnteredCodeSearch() }),
      interactionSource = interactionSource,
      decorationBox = { innerTextField ->
        Box(
            modifier = Modifier
                .focusUnderline(isFocused)
                .padding(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = dimensionResource(R.dimen.spacing_16),
                    bottom = dimensionResource(R.dimen.spacing_4)
                ),
            contentAlignment = Alignment.Center
        ) {
          if (enteredCode.text.isEmpty()) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = hint,
                style = textStyle,
                color = SimpleTheme.colors.onSurface67
            )
          }
          innerTextField()
        }
      }
  )
}

@Preview
@Composable
private fun ScanSimpleIdScreenViewPreview() {
  SimpleTheme {
    ScanSimpleIdScreenView(
        title = stringResource(R.string.scansimpleid_bp_passport_or_national_health_id),
        enteredCode = TextFieldValue(""),
        showQrCodeScanner = true,
        showSearching = false,
        showScanError = false,
        showEnteredCodeContainer = true,
        enteredCodeErrorMessage = null,
        onBackClick = {},
        onEnteredCodeChange = {},
        onEnteredCodeSearch = {}
    )
  }
}

@Preview
@Composable
private fun ScanSimpleIdScreenViewErrorPreview() {
  SimpleTheme {
    ScanSimpleIdScreenView(
        title = stringResource(R.string.scansimpleid_bp_passport_or_national_health_id),
        enteredCode = TextFieldValue("12345"),
        showQrCodeScanner = false,
        showSearching = false,
        showScanError = true,
        showEnteredCodeContainer = true,
        enteredCodeErrorMessage = stringResource(R.string.scansimpleid_enteredcode_error_not_required_length),
        onBackClick = {},
        onEnteredCodeChange = {},
        onEnteredCodeSearch = {}
    )
  }
}

@Preview
@Composable
private fun ScanSimpleIdScreenViewSearchingPreview() {
  SimpleTheme {
    ScanSimpleIdScreenView(
        title = stringResource(R.string.scansimpleid_bp_passport_title),
        enteredCode = TextFieldValue("1234567"),
        showQrCodeScanner = true,
        showSearching = true,
        showScanError = false,
        showEnteredCodeContainer = true,
        enteredCodeErrorMessage = null,
        onBackClick = {},
        onEnteredCodeChange = {},
        onEnteredCodeSearch = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun ScanSimpleIdScreenViewLongTextPreview() {
  SimpleTheme {
    ScanSimpleIdScreenView(
        title = "বিপি পাসপোর্ট অথবা জাতীয় স্বাস্থ্য পরিচয়পত্র স্ক্যান করুন এবং রোগী খুঁজুন",
        enteredCode = TextFieldValue("1234567"),
        showQrCodeScanner = false,
        showSearching = false,
        showScanError = true,
        showEnteredCodeContainer = true,
        enteredCodeErrorMessage = "একটি বৈধ বিপি পাসপোর্ট নম্বর অথবা জাতীয় স্বাস্থ্য পরিচয়পত্র নম্বর লিখুন যা সঠিক দৈর্ঘ্যের",
        onBackClick = {},
        onEnteredCodeChange = {},
        onEnteredCodeSearch = {}
    )
  }
}
