package org.simple.clinic.monthlyreports.list.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.zIndex
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.monthlyreports.compose.MonthlyReportsToolbar
import org.simple.clinic.monthlyreports.list.MonthlyReportItem
import org.simple.clinic.patient.SyncStatus
import org.simple.clinic.questionnaire.MonthlyScreeningReports
import org.simple.clinic.questionnaireresponse.QuestionnaireResponse
import org.simple.clinic.storage.Timestamps
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID

const val MONTHLY_REPORTS_LIST_TEST_TAG = "MONTHLY_REPORTS_LIST"

fun monthlyReportItemTestTag(uuid: UUID) = "MONTHLY_REPORT_ITEM_$uuid"

@Composable
fun MonthlyReportsScreenView(
    title: String,
    facilityName: String,
    reports: List<MonthlyReportItem>,
    onBackClick: () -> Unit,
    onReportClick: (QuestionnaireResponse) -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    MonthlyReportsToolbar(
        modifier = Modifier.zIndex(1f),
        title = title,
        facilityName = facilityName,
        titleMaxLines = 2,
        onBackClick = onBackClick
    )

    LazyColumn(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .testTag(MONTHLY_REPORTS_LIST_TEST_TAG)
    ) {
      items(
          items = reports,
          key = { it.questionnaireResponse.uuid }
      ) { item ->
        MonthlyReportListItem(
            item = item,
            onClick = { onReportClick(item.questionnaireResponse) }
        )
      }
    }
  }
}

@Composable
private fun MonthlyReportListItem(
    item: MonthlyReportItem,
    onClick: () -> Unit,
) {
  val isSubmitted = item.isSubmitted
  val verticalPadding = dimensionResource(R.dimen.monthly_screening_report_item_container_vertical_padding)

  Column(
      modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onClick)
          .testTag(monthlyReportItemTestTag(item.questionnaireResponse.uuid))
          .padding(horizontal = dimensionResource(R.dimen.monthly_screening_report_item_container_horizontal_padding))
          .padding(top = verticalPadding)
  ) {
    Row(modifier = Modifier.fillMaxWidth()) {
      Image(
          painter = painterResource(
              if (isSubmitted) R.drawable.ic_form_submitted
              else R.drawable.ic_form_not_submitted
          ),
          contentDescription = null
      )

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

      Column(modifier = Modifier.weight(1f)) {
        Text(
            text = stringResource(R.string.reports_report, item.month),
            style = SimpleTheme.typography.material.subtitle1.copy(
                lineHeight = TextUnit.Unspecified,
                platformStyle = PlatformTextStyle(includeFontPadding = true)
            ),
            color = SimpleTheme.colors.material.primary
        )
        Text(
            text = stringResource(
                if (isSubmitted) R.string.reports_submitted
                else R.string.reports_submit_report
            ),
            style = SimpleTheme.typography.material.body2,
            color = if (isSubmitted) colorResource(R.color.simple_green_500) else SimpleTheme.colors.onSurface67
        )
      }

      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

      Icon(
          modifier = Modifier.align(Alignment.CenterVertically),
          painter = painterResource(R.drawable.ic_chevron_right_24px),
          contentDescription = null,
          tint = SimpleTheme.colors.onSurface67
      )
    }

    Divider(
        modifier = Modifier.padding(top = verticalPadding),
        color = SimpleTheme.colors.onSurface11
    )
  }
}

private fun previewReport(
    monthDate: String,
    isSubmitted: Boolean
): MonthlyReportItem {
  val response = QuestionnaireResponse(
      uuid = UUID.nameUUIDFromBytes(monthDate.toByteArray()),
      questionnaireId = UUID.fromString("84801306-d28e-4755-b027-8e6f80e67daa"),
      questionnaireType = MonthlyScreeningReports,
      facilityId = UUID.fromString("7ac2d657-6868-441c-9c0c-5c4a5dba87d7"),
      lastUpdatedByUserId = null,
      content = mapOf("month_date" to monthDate, "submitted" to isSubmitted),
      timestamps = Timestamps(Instant.EPOCH, Instant.EPOCH, null),
      syncStatus = SyncStatus.DONE
  )

  return MonthlyReportItem(response, DateTimeFormatter.ofPattern("MMM yyyy"))
}

@Preview
@Composable
private fun MonthlyReportsScreenViewPreview() {
  SimpleTheme {
    MonthlyReportsScreenView(
        title = stringResource(R.string.monthly_screening_reports),
        facilityName = "DH Arigar Anna",
        reports = listOf(
            previewReport("2022-10-01", isSubmitted = false),
            previewReport("2022-09-01", isSubmitted = true),
            previewReport("2022-08-01", isSubmitted = true)
        ),
        onBackClick = {},
        onReportClick = {}
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun MonthlyReportsScreenViewLongTextPreview() {
  SimpleTheme {
    MonthlyReportsScreenView(
        title = stringResource(R.string.monthly_supplies_reports),
        facilityName = "Community Health Centre with a very long facility name, Bathinda",
        reports = listOf(
            previewReport("2022-10-01", isSubmitted = false),
            previewReport("2022-09-01", isSubmitted = true)
        ),
        onBackClick = {},
        onReportClick = {}
    )
  }
}
