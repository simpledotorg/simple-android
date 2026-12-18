package org.simple.clinic.monthlyreports.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val MONTHLY_REPORTS_TOOLBAR_BACK_TEST_TAG = "MONTHLY_REPORTS_TOOLBAR_BACK"

@Composable
fun MonthlyReportsToolbar(
    title: String,
    facilityName: String,
    titleMaxLines: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Surface(
      modifier = modifier.fillMaxWidth(),
      color = SimpleTheme.colors.toolbarPrimary,
      contentColor = SimpleTheme.colors.onToolbarPrimary,
      elevation = dimensionResource(R.dimen.elevation_toolbar)
  ) {
    Row(modifier = Modifier.statusBarsPadding()) {
      IconButton(
          modifier = Modifier.testTag(MONTHLY_REPORTS_TOOLBAR_BACK_TEST_TAG),
          onClick = onBackClick
      ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back_24dp),
            contentDescription = stringResource(R.string.patientsummary_contentdescription_up_button),
            tint = SimpleTheme.colors.onToolbarPrimary
        )
      }

      Column(
          modifier = Modifier
              .weight(1f)
              .padding(bottom = dimensionResource(R.dimen.spacing_16))
      ) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.spacing_8))
                .padding(
                    start = dimensionResource(R.dimen.spacing_8),
                    end = dimensionResource(R.dimen.spacing_16)
                ),
            text = title,
            maxLines = titleMaxLines,
            overflow = TextOverflow.Clip,
            style = SimpleTheme.typography.material.h6,
            color = SimpleTheme.colors.onToolbarPrimary
        )

        Row(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.spacing_4))
                .padding(
                    start = dimensionResource(R.dimen.spacing_8),
                    end = dimensionResource(R.dimen.spacing_16)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
              modifier = Modifier.size(16.dp),
              painter = painterResource(R.drawable.ic_location_16dp),
              contentDescription = null,
              tint = SimpleTheme.colors.onToolbarPrimary72
          )
          Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
          Text(
              text = facilityName,
              style = SimpleTheme.typography.material.body2,
              color = SimpleTheme.colors.onToolbarPrimary72
          )
        }
      }
    }
  }
}

@Preview
@Composable
private fun MonthlyReportsToolbarPreview() {
  SimpleTheme {
    MonthlyReportsToolbar(
        title = "Monthly screening reports",
        facilityName = "DH Arigar Anna",
        titleMaxLines = 2,
        onBackClick = {}
    )
  }
}

@Preview
@Composable
private fun MonthlyReportsToolbarLongTextPreview() {
  SimpleTheme {
    MonthlyReportsToolbar(
        title = "মাসিক স্ক্রিনিং রিপোর্ট যা অনেক দীর্ঘ এবং দুই লাইনের বেশি জায়গা নিতে পারে এমন একটি শিরোনাম",
        facilityName = "Community Health Centre Very Long Facility Name, District Hospital Bathinda",
        titleMaxLines = 2,
        onBackClick = {}
    )
  }
}
