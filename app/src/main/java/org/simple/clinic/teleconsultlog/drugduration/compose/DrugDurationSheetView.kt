package org.simple.clinic.teleconsultlog.drugduration.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.MeasurementTextField
import org.simple.clinic.common.ui.theme.SimpleTheme

const val DRUG_DURATION_TITLE_TEST_TAG = "DRUG_DURATION_TITLE"
const val DRUG_DURATION_FIELD_TEST_TAG = "DRUG_DURATION_FIELD"
const val DRUG_DURATION_ERROR_TEST_TAG = "DRUG_DURATION_ERROR"

private const val DIGITS = "0123456789"

@Composable
fun DrugDurationSheetView(
    title: String,
    duration: TextFieldValue,
    error: String?,
    onDurationChange: (TextFieldValue) -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
    keyboardController?.show()
  }

  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(
              top = dimensionResource(R.dimen.spacing_24),
              bottom = dimensionResource(R.dimen.spacing_32)
          ),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(DRUG_DURATION_TITLE_TEST_TAG),
        text = title,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    val label = stringResource(R.string.drugDurationLabel)

    MeasurementTextField(
        modifier = Modifier
            .padding(top = dimensionResource(R.dimen.spacing_16))
            .focusRequester(focusRequester)
            .testTag(DRUG_DURATION_FIELD_TEST_TAG)
            .semantics { contentDescription = label },
        value = duration,
        onValueChange = { onDurationChange(filterDigits(it)) },
        keyboardActions = KeyboardActions(onDone = { onDoneClick() })
    )

    Text(
        text = label,
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.material.primary
    )

    if (error != null) {
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(top = dimensionResource(R.dimen.spacing_8))
              .testTag(DRUG_DURATION_ERROR_TEST_TAG),
          text = error,
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.material.error
      )
    }
  }
}

private fun filterDigits(value: TextFieldValue): TextFieldValue {
  val filteredText = value.text.filter { it in DIGITS }

  return if (filteredText == value.text) {
    value
  } else {
    TextFieldValue(text = filteredText, selection = TextRange(filteredText.length))
  }
}

@Preview
@Composable
private fun DrugDurationSheetViewPreview() {
  SimpleTheme {
    Surface {
      DrugDurationSheetView(
          title = "Amlodipine 10 mg",
          duration = TextFieldValue("30"),
          error = null,
          onDurationChange = {},
          onDoneClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun DrugDurationSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      DrugDurationSheetView(
          title = "Hydrochlorothiazide with Telmisartan and Amlodipine 12.5 mg + 40 mg + 5 mg",
          duration = TextFieldValue("1000"),
          error = stringResource(R.string.drug_duration_max_error, "1000"),
          onDurationChange = {},
          onDoneClick = {}
      )
    }
  }
}
