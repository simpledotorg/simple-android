package org.simple.clinic.bp.history.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import kotlinx.coroutines.flow.flowOf
import org.simple.clinic.R
import org.simple.clinic.bp.BloodPressureMeasurement
import org.simple.clinic.bp.BloodPressureReading
import org.simple.clinic.bp.history.adapter.BloodPressureHistoryListItem
import org.simple.clinic.bp.history.adapter.BloodPressureHistoryListItem.BloodPressureHistoryItem
import org.simple.clinic.bp.history.adapter.BloodPressureHistoryListItem.NewBpButton
import org.simple.clinic.common.ui.components.TextButton
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.SyncStatus
import java.time.Instant
import java.util.UUID

const val BP_HISTORY_BACK_TEST_TAG = "BP_HISTORY_BACK"
const val BP_HISTORY_LIST_TEST_TAG = "BP_HISTORY_LIST"
const val BP_HISTORY_NEW_BP_TEST_TAG = "BP_HISTORY_NEW_BP"

fun bpHistoryItemTestTag(uuid: UUID) = "BP_HISTORY_ITEM_$uuid"

@Composable
fun BloodPressureHistoryScreenView(
    title: String,
    bloodPressures: LazyPagingItems<BloodPressureHistoryListItem>,
    onBackClick: () -> Unit,
    onNewBpClick: () -> Unit,
    onBloodPressureClick: (BloodPressureMeasurement) -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(BP_HISTORY_BACK_TEST_TAG),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null
            )
          }
        },
        title = {
          Text(
              text = title,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
        }
    )

    Card(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_8)),
        shape = RoundedCornerShape(2.dp),
        backgroundColor = SimpleTheme.colors.material.surface,
        elevation = 1.dp
    ) {
      BloodPressureHistoryList(
          bloodPressures = bloodPressures,
          onNewBpClick = onNewBpClick,
          onBloodPressureClick = onBloodPressureClick
      )
    }
  }
}

@Composable
private fun BloodPressureHistoryList(
    bloodPressures: LazyPagingItems<BloodPressureHistoryListItem>,
    onNewBpClick: () -> Unit,
    onBloodPressureClick: (BloodPressureMeasurement) -> Unit,
) {
  LazyColumn(
      modifier = Modifier
          .fillMaxSize()
          .testTag(BP_HISTORY_LIST_TEST_TAG)
  ) {
    items(
        count = bloodPressures.itemCount,
        key = bloodPressures.itemKey(::itemKey),
        contentType = bloodPressures.itemContentType { it::class.simpleName }
    ) { index ->
      when (val item = bloodPressures[index]) {
        NewBpButton -> NewBpButtonItem(onClick = onNewBpClick)
        is BloodPressureHistoryItem -> BloodPressureHistoryItemRow(
            item = item,
            onClick = { onBloodPressureClick(item.measurement) }
        )
        null -> Unit
      }

      if (index < bloodPressures.itemCount - 1) {
        Divider(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_8)))
      }
    }
  }
}

private fun itemKey(item: BloodPressureHistoryListItem): Any = when (item) {
  NewBpButton -> "new_bp_button"
  is BloodPressureHistoryItem -> item.measurement.uuid.toString()
}

@Composable
private fun NewBpButtonItem(onClick: () -> Unit) {
  Row(modifier = Modifier.fillMaxWidth()) {
    TextButton(
        modifier = Modifier.testTag(BP_HISTORY_NEW_BP_TEST_TAG),
        leadingIcon = {
          Icon(
              painter = painterResource(R.drawable.ic_add_circle_blue1_24dp),
              contentDescription = null
          )
        },
        onClick = onClick
    ) {
      Text(text = stringResource(R.string.bloodpressurehistory_add_bp_button).uppercase())
    }
  }
}

@Composable
private fun BloodPressureHistoryItemRow(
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
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )

    if (item.isBpHigh) {
      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))

      Text(
          text = stringResource(R.string.bloodpressure_level_high),
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.material.error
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
    val dateTimeStyle = if (item.bpTime != null) {
      SimpleTheme.typography.material.caption
    } else {
      SimpleTheme.typography.material.body2
    }

    Text(
        modifier = Modifier.weight(1f),
        text = dateTime,
        style = dateTimeStyle,
        color = SimpleTheme.colors.onSurface67,
        textAlign = TextAlign.End
    )
  }
}

private fun previewMeasurement(
    uuid: String,
    systolic: Int,
    diastolic: Int,
) = BloodPressureMeasurement(
    uuid = UUID.fromString(uuid),
    reading = BloodPressureReading(systolic = systolic, diastolic = diastolic),
    syncStatus = SyncStatus.DONE,
    userUuid = UUID.fromString("4e3442df-ffa4-4a66-9d5f-672d3135c460"),
    facilityUuid = UUID.fromString("faec54dc-1c5d-4768-83c5-80e7f272f8fe"),
    patientUuid = UUID.fromString("0b2c1a6e-3f6e-4b8a-9a52-d1c7c3f0e1a2"),
    createdAt = Instant.parse("2026-12-14T10:00:00Z"),
    updatedAt = Instant.parse("2026-12-14T10:00:00Z"),
    deletedAt = null,
    recordedAt = Instant.parse("2026-12-14T10:00:00Z")
)

private val previewItems = listOf(
    NewBpButton,
    BloodPressureHistoryItem(
        measurement = previewMeasurement("2d1f6c1a-1b8f-4e4e-9d0e-2e7b8a4c6f10", 160, 100),
        isBpEditable = true,
        isBpHigh = true,
        bpDate = "14-Dec-2026",
        bpTime = "10:00 AM"
    ),
    BloodPressureHistoryItem(
        measurement = previewMeasurement("6a5b4c3d-2e1f-4a0b-9c8d-7e6f5a4b3c21", 120, 80),
        isBpEditable = false,
        isBpHigh = false,
        bpDate = "10-Aug-2026",
        bpTime = null
    )
)

@Preview
@Composable
private fun BloodPressureHistoryScreenViewPreview() {
  val bloodPressures = flowOf(PagingData.from(previewItems)).collectAsLazyPagingItems()

  SimpleTheme {
    BloodPressureHistoryScreenView(
        title = "Anish Acharya, M, 43",
        bloodPressures = bloodPressures,
        onBackClick = {},
        onNewBpClick = {},
        onBloodPressureClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun BloodPressureHistoryScreenViewLongTextPreview() {
  val bloodPressures = flowOf(PagingData.from(previewItems)).collectAsLazyPagingItems()

  SimpleTheme {
    BloodPressureHistoryScreenView(
        title = "Mohammad Abdul Rahman Chowdhury Siddiqui, M, 43",
        bloodPressures = bloodPressures,
        onBackClick = {},
        onNewBpClick = {},
        onBloodPressureClick = {}
    )
  }
}
