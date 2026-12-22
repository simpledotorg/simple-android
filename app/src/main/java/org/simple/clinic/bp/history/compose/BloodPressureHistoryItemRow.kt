package org.simple.clinic.bp.history.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import org.simple.clinic.R
import org.simple.clinic.bp.BloodPressureMeasurement
import org.simple.clinic.bp.BloodPressureReading
import org.simple.clinic.bp.history.adapter.BloodPressureHistoryListItem.BloodPressureHistoryItem
import org.simple.clinic.common.ui.components.ErrorText
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.SyncStatus
import java.time.Instant
import java.util.UUID

@Composable
fun BloodPressureHistoryItemRow(
    item: BloodPressureHistoryItem,
    onClick: () -> Unit,
) {
  val reading = item.measurement.reading

  Row(
      modifier = Modifier
          .fillMaxWidth()
          .then(if (item.isBpEditable) Modifier.clickable(onClick = onClick) else Modifier)
          .padding(
              horizontal = dimensionResource(R.dimen.spacing_12),
              vertical = dimensionResource(R.dimen.spacing_8)
          )
          .testTag(bpHistoryItemTestTag(item.measurement.uuid)),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Image(
        modifier = Modifier.size(dimensionResource(R.dimen.spacing_16)),
        painter = painterResource(if (item.isBpHigh) R.drawable.bp_reading_high else R.drawable.bp_reading_normal),
        contentDescription = null
    )

    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_12)))

    Text(
        text = "${reading.systolic} / ${reading.diastolic}",
        style = SimpleTheme.typography.material.body1.withTextViewMetrics(),
        color = SimpleTheme.colors.material.onSurface
    )

    if (item.isBpHigh) {
      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))

      ErrorText(
          text = stringResource(R.string.bloodpressure_level_high)
      )
    }

    if (item.isBpEditable) {
      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))

      Text(
          text = stringResource(R.string.patientsummary_edit).uppercase(),
          style = SimpleTheme.typography.material.button,
          color = SimpleTheme.colors.material.primary
      )
    }

    val dateTime = if (item.bpTime != null) {
      stringResource(R.string.bloodpressurehistory_bp_time_date, item.bpDate, item.bpTime)
    } else {
      item.bpDate
    }
    val captionStyle = SimpleTheme.typography.material.caption.toSpanStyle()
    val dateTimeText = if (item.bpTime != null) {
      buildAnnotatedString { withStyle(captionStyle) { append(dateTime) } }
    } else {
      AnnotatedString(dateTime)
    }

    Text(
        modifier = Modifier.weight(1f),
        text = dateTimeText,
        style = SimpleTheme.typography.material.body2.withTextViewMetrics(),
        color = SimpleTheme.colors.onSurface67,
        textAlign = TextAlign.End
    )
  }
}

private fun TextStyle.withTextViewMetrics(): TextStyle = copy(
    lineHeight = TextUnit.Unspecified,
    platformStyle = PlatformTextStyle(includeFontPadding = true)
)

private fun previewItem(
    systolic: Int,
    diastolic: Int,
    isBpEditable: Boolean,
    isBpHigh: Boolean,
    bpTime: String?
) = BloodPressureHistoryItem(
    measurement = BloodPressureMeasurement(
        uuid = UUID.fromString("2d1f6c1a-1b8f-4e4e-9d0e-2e7b8a4c6f10"),
        reading = BloodPressureReading(systolic = systolic, diastolic = diastolic),
        syncStatus = SyncStatus.DONE,
        userUuid = UUID.fromString("4e3442df-ffa4-4a66-9d5f-672d3135c460"),
        facilityUuid = UUID.fromString("faec54dc-1c5d-4768-83c5-80e7f272f8fe"),
        patientUuid = UUID.fromString("0b2c1a6e-3f6e-4b8a-9a52-d1c7c3f0e1a2"),
        createdAt = Instant.parse("2026-12-14T10:00:00Z"),
        updatedAt = Instant.parse("2026-12-14T10:00:00Z"),
        deletedAt = null,
        recordedAt = Instant.parse("2026-12-14T10:00:00Z")
    ),
    isBpEditable = isBpEditable,
    isBpHigh = isBpHigh,
    bpDate = "14-Dec-2026",
    bpTime = bpTime
)

@Preview
@Composable
private fun BloodPressureHistoryItemRowPreview() {
  SimpleTheme {
    Surface {
      Column {
        BloodPressureHistoryItemRow(
            item = previewItem(systolic = 160, diastolic = 100, isBpEditable = true, isBpHigh = true, bpTime = "10:00 AM"),
            onClick = {}
        )
        BloodPressureHistoryItemRow(
            item = previewItem(systolic = 120, diastolic = 80, isBpEditable = false, isBpHigh = false, bpTime = null),
            onClick = {}
        )
      }
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun BloodPressureHistoryItemRowLongTextPreview() {
  SimpleTheme {
    Surface {
      BloodPressureHistoryItemRow(
          item = previewItem(systolic = 160, diastolic = 100, isBpEditable = true, isBpHigh = true, bpTime = "10:00 AM"),
          onClick = {}
      )
    }
  }
}
