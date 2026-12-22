package org.simple.clinic.home.report.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val NO_REPORT_TEST_TAG = "REPORTS_NO_REPORT"

@Composable
fun ReportsScreenView(
    showWebView: Boolean,
    showNoReport: Boolean,
    modifier: Modifier = Modifier,
    webView: @Composable (visible: Boolean) -> Unit = {},
) {
  Box(modifier = modifier.fillMaxSize()) {
    webView(showWebView)

    if (showNoReport) {
      Column(
          modifier = Modifier
              .fillMaxSize()
              .testTag(NO_REPORT_TEST_TAG),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
      ) {
        Image(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = dimensionResource(R.dimen.spacing_32)),
            painter = painterResource(R.drawable.illustration_reports),
            contentDescription = null,
            contentScale = ContentScale.FillWidth
        )

        Text(
            text = stringResource(R.string.reports_come_back_later),
            style = SimpleTheme.typography.material.h6,
            color = SimpleTheme.colors.onSurface67
        )

        Text(
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.spacing_32),
                top = dimensionResource(R.dimen.spacing_12),
                end = dimensionResource(R.dimen.spacing_32)
            ),
            text = stringResource(R.string.reports_you_will_be_able_to_see),
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.subtitle1,
            color = SimpleTheme.colors.onSurface67
        )
      }
    }
  }
}

@Preview
@Composable
private fun ReportsScreenViewNoReportPreview() {
  SimpleTheme {
    ReportsScreenView(
        showWebView = false,
        showNoReport = true
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun ReportsScreenViewNoReportLongTextPreview() {
  SimpleTheme {
    ReportsScreenView(
        showWebView = false,
        showNoReport = true
    )
  }
}
