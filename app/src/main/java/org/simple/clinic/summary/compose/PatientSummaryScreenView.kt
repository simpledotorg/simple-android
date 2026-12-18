package org.simple.clinic.summary.compose

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleGreenTheme
import org.simple.clinic.common.ui.theme.SimpleTheme

const val PATIENT_SUMMARY_PROGRESS_TEST_TAG = "PATIENT_SUMMARY_PROGRESS"
const val PATIENT_SUMMARY_CONTENT_TEST_TAG = "PATIENT_SUMMARY_CONTENT"
const val PATIENT_SUMMARY_REGISTERED_FACILITY_TEST_TAG = "PATIENT_SUMMARY_REGISTERED_FACILITY"
const val PATIENT_SUMMARY_DONE_BUTTON_TEST_TAG = "PATIENT_SUMMARY_DONE_BUTTON"
const val PATIENT_SUMMARY_TELECONSULT_BUTTON_TEST_TAG = "PATIENT_SUMMARY_TELECONSULT_BUTTON"
const val PATIENT_SUMMARY_LOG_TELECONSULT_BUTTON_TEST_TAG = "PATIENT_SUMMARY_LOG_TELECONSULT_BUTTON"

private val BUTTON_FRAME_PADDING = 12.dp
private val REGISTERED_FACILITY_TOP_PADDING = 2.dp

@Composable
fun PatientSummaryScreenView(
    isLoading: Boolean,
    registeredFacilityNameAndDate: String?,
    showDoneButtonFrame: Boolean,
    showTeleconsultButton: Boolean,
    showLogTeleconsultButtonFrame: Boolean,
    onDoneClick: () -> Unit,
    onTeleconsultClick: () -> Unit,
    onLogTeleconsultClick: () -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    toolbar: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
  Column(modifier = modifier.fillMaxSize()) {
    toolbar()

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
    ) {
      Column(
          modifier = Modifier
              .fillMaxSize()
              .placedOnlyIf(!isLoading)
              .testTag(PATIENT_SUMMARY_CONTENT_TEST_TAG)
              .verticalScroll(scrollState)
      ) {
        content()

        if (registeredFacilityNameAndDate != null) {
          RegisteredFacility(registeredFacilityNameAndDate = registeredFacilityNameAndDate)
        }
      }

      if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .testTag(PATIENT_SUMMARY_PROGRESS_TEST_TAG)
        )
      }
    }

    if (showDoneButtonFrame || showLogTeleconsultButtonFrame) {
      Box(modifier = Modifier.fillMaxWidth()) {
        if (showDoneButtonFrame) {
          DoneButtonFrame(
              showTeleconsultButton = showTeleconsultButton,
              onDoneClick = onDoneClick,
              onTeleconsultClick = onTeleconsultClick
          )
        }

        if (showLogTeleconsultButtonFrame) {
          LogTeleconsultButtonFrame(onLogTeleconsultClick = onLogTeleconsultClick)
        }
      }
    }
  }
}

@Composable
private fun RegisteredFacility(registeredFacilityNameAndDate: String) {
  Text(
      modifier = Modifier
          .fillMaxWidth()
          .padding(top = dimensionResource(R.dimen.spacing_24)),
      text = stringResource(R.string.patientsummary_registered_faciliy_title),
      textAlign = TextAlign.Center,
      style = SimpleTheme.typography.subtitle1Medium
  )

  Text(
      modifier = Modifier
          .fillMaxWidth()
          .padding(
              top = REGISTERED_FACILITY_TOP_PADDING,
              bottom = dimensionResource(R.dimen.spacing_24)
          )
          .testTag(PATIENT_SUMMARY_REGISTERED_FACILITY_TEST_TAG),
      text = registeredFacilityNameAndDate,
      textAlign = TextAlign.Center,
      style = MaterialTheme.typography.body1,
      color = SimpleTheme.colors.material.onSurface
  )
}

@Composable
private fun DoneButtonFrame(
    showTeleconsultButton: Boolean,
    onDoneClick: () -> Unit,
    onTeleconsultClick: () -> Unit,
) {
  Row(
      modifier = Modifier
          .fillMaxWidth()
          .background(SimpleTheme.colors.material.primaryVariant)
          .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
          .padding(BUTTON_FRAME_PADDING)
  ) {
    if (showTeleconsultButton) {
      SimpleGreenTheme {
        FilledButton(
            modifier = Modifier
                .weight(1f)
                .padding(end = dimensionResource(R.dimen.spacing_8))
                .testTag(PATIENT_SUMMARY_TELECONSULT_BUTTON_TEST_TAG),
            onClick = onTeleconsultClick
        ) {
          Text(text = stringResource(R.string.patientsummary_teleconsult).uppercase())
        }
      }
    }

    FilledButton(
        modifier = Modifier
            .weight(1f)
            .padding(start = if (showTeleconsultButton) dimensionResource(R.dimen.spacing_8) else 0.dp)
            .testTag(PATIENT_SUMMARY_DONE_BUTTON_TEST_TAG),
        icon = {
          Icon(
              painter = painterResource(R.drawable.ic_done_24dp),
              contentDescription = null
          )
        },
        onClick = onDoneClick
    ) {
      Text(text = stringResource(R.string.patientsummary_finish_saving_patient).uppercase())
    }
  }
}

@Composable
private fun LogTeleconsultButtonFrame(onLogTeleconsultClick: () -> Unit) {
  Box(
      modifier = Modifier
          .fillMaxWidth()
          .background(colorResource(org.simple.clinic.common.R.color.simple_green_100))
          .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
          .padding(BUTTON_FRAME_PADDING)
  ) {
    SimpleGreenTheme {
      FilledButton(
          modifier = Modifier
              .fillMaxWidth()
              .testTag(PATIENT_SUMMARY_LOG_TELECONSULT_BUTTON_TEST_TAG),
          onClick = onLogTeleconsultClick
      ) {
        Text(text = stringResource(R.string.patientsummary_log_teleconsult).uppercase())
      }
    }
  }
}

private fun Modifier.placedOnlyIf(placed: Boolean): Modifier = layout { measurable, constraints ->
  val placeable = measurable.measure(constraints)
  layout(placeable.width, placeable.height) {
    if (placed) {
      placeable.place(0, 0)
    }
  }
}

@Preview
@Composable
private fun PatientSummaryScreenViewPreview() {
  SimpleTheme {
    PatientSummaryScreenView(
        isLoading = false,
        registeredFacilityNameAndDate = "20-Sep-2019 at DH Bhatinda",
        showDoneButtonFrame = true,
        showTeleconsultButton = true,
        showLogTeleconsultButtonFrame = false,
        onDoneClick = {},
        onTeleconsultClick = {},
        onLogTeleconsultClick = {}
    ) {}
  }
}

@Preview
@Composable
private fun PatientSummaryScreenViewLoadingPreview() {
  SimpleTheme {
    PatientSummaryScreenView(
        isLoading = true,
        registeredFacilityNameAndDate = null,
        showDoneButtonFrame = true,
        showTeleconsultButton = false,
        showLogTeleconsultButtonFrame = false,
        onDoneClick = {},
        onTeleconsultClick = {},
        onLogTeleconsultClick = {}
    ) {}
  }
}

@Preview(locale = "bn")
@Composable
private fun PatientSummaryScreenViewLongTextPreview() {
  SimpleTheme {
    PatientSummaryScreenView(
        isLoading = false,
        registeredFacilityNameAndDate = "20-September-2019 at Community Health Centre Khardi, Shahapur Taluka, Thane District",
        showDoneButtonFrame = false,
        showTeleconsultButton = false,
        showLogTeleconsultButtonFrame = true,
        onDoneClick = {},
        onTeleconsultClick = {},
        onLogTeleconsultClick = {}
    ) {}
  }
}
