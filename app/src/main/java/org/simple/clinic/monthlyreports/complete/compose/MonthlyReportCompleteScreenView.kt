package org.simple.clinic.monthlyreports.complete.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.theme.textPrimary
import androidx.compose.foundation.layout.PaddingValues
import org.simple.clinic.common.ui.components.FilledButtonWithFrame

const val MONTHLY_REPORT_COMPLETE_DONE_BUTTON_TEST_TAG = "MONTHLY_REPORT_COMPLETE_DONE_BUTTON"
const val MONTHLY_REPORT_COMPLETE_SUBMITTED_TEXT_TEST_TAG = "MONTHLY_REPORT_COMPLETE_SUBMITTED_TEXT"

@Composable
fun MonthlyReportCompleteScreenView(
    submittedMonth: String?,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Box(
      modifier = modifier
          .fillMaxSize()
          .background(colorResource(R.color.white))
  ) {
    Column(
        modifier = Modifier.align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Image(
          painter = painterResource(R.drawable.ic_check_circle),
          contentDescription = null
      )

      Text(
          text = stringResource(R.string.reports_complete),
          style = SimpleTheme.typography.material.h6,
          color = SimpleTheme.colors.textPrimary
      )

      Text(
          modifier = Modifier
              .padding(top = dimensionResource(R.dimen.spacing_4))
              .testTag(MONTHLY_REPORT_COMPLETE_SUBMITTED_TEXT_TEST_TAG),
          text = submittedMonth?.let { stringResource(R.string.reports_submitted_with_date, it) }.orEmpty(),
          style = SimpleTheme.typography.material.body1,
          color = SimpleTheme.colors.onSurface67
      )
    }

    FilledButtonWithFrame(
        modifier = Modifier.align(Alignment.BottomCenter),
        testTag = MONTHLY_REPORT_COMPLETE_DONE_BUTTON_TEST_TAG,
        contentPadding = PaddingValues(dimensionResource(R.dimen.spacing_20)),
        onClick = onDoneClick
    ) {
      Text(text = stringResource(R.string.reports_done).uppercase())
    }
  }
}

@Preview
@Composable
private fun MonthlyReportCompleteScreenViewPreview() {
  SimpleTheme {
    MonthlyReportCompleteScreenView(
        submittedMonth = "October 2022",
        onDoneClick = {}
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun MonthlyReportCompleteScreenViewLongTextPreview() {
  SimpleTheme {
    MonthlyReportCompleteScreenView(
        submittedMonth = "অক্টোবর ২০২২",
        onDoneClick = {}
    )
  }
}
