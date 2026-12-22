package org.simple.clinic.bloodsugar.history.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import kotlinx.coroutines.flow.flowOf
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.BloodSugarMeasurement
import org.simple.clinic.bloodsugar.BloodSugarReading
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.Fasting
import org.simple.clinic.bloodsugar.HbA1c
import org.simple.clinic.bloodsugar.Random
import org.simple.clinic.bloodsugar.history.adapter.BloodSugarHistoryListItem
import org.simple.clinic.bloodsugar.history.adapter.BloodSugarHistoryListItem.BloodSugarHistoryItem
import org.simple.clinic.bloodsugar.history.adapter.BloodSugarHistoryListItem.NewBloodSugarButton
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.SyncStatus
import org.simple.clinic.storage.Timestamps
import java.time.Instant
import java.util.UUID
import org.simple.clinic.common.ui.components.TextButton

const val BLOOD_SUGAR_HISTORY_BACK_TEST_TAG = "BLOOD_SUGAR_HISTORY_BACK"
const val BLOOD_SUGAR_HISTORY_LIST_TEST_TAG = "BLOOD_SUGAR_HISTORY_LIST"
const val NEW_BLOOD_SUGAR_BUTTON_TEST_TAG = "NEW_BLOOD_SUGAR_BUTTON"

fun bloodSugarHistoryItemTestTag(uuid: UUID) = "BLOOD_SUGAR_HISTORY_ITEM_$uuid"

@Composable
fun BloodSugarHistoryScreenView(
    title: String,
    bloodSugars: LazyPagingItems<BloodSugarHistoryListItem>,
    onBackClick: () -> Unit,
    onNewBloodSugarClick: () -> Unit,
    onBloodSugarClick: (BloodSugarMeasurement) -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(BLOOD_SUGAR_HISTORY_BACK_TEST_TAG),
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
            .fillMaxWidth()
            .weight(1f)
            .padding(dimensionResource(R.dimen.spacing_8)),
        shape = SimpleTheme.shapes.small,
        backgroundColor = SimpleTheme.colors.material.surface
    ) {
      LazyColumn(
          modifier = Modifier
              .fillMaxSize()
              .testTag(BLOOD_SUGAR_HISTORY_LIST_TEST_TAG)
      ) {
        items(
            count = bloodSugars.itemCount,
            key = bloodSugars.itemKey(::itemKey),
            contentType = bloodSugars.itemContentType { it::class.simpleName }
        ) { index ->
          Column {
            when (val item = bloodSugars[index]) {
              NewBloodSugarButton -> NewBloodSugarButton(onClick = onNewBloodSugarClick)
              is BloodSugarHistoryItem -> BloodSugarHistoryItem(
                  modifier = Modifier.testTag(bloodSugarHistoryItemTestTag(item.measurement.uuid)),
                  reading = item.measurement.reading,
                  unitPreference = item.bloodSugarUnitPreference,
                  date = item.bloodSugarDate,
                  time = item.bloodSugarTime,
                  isEditable = item.isBloodSugarEditable,
                  onClick = { onBloodSugarClick(item.measurement) }
              )

              null -> Unit
            }

            if (index != bloodSugars.itemCount - 1) {
              Divider(
                  modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_8)),
                  color = SimpleTheme.colors.onSurface11,
                  thickness = dimensionResource(R.dimen.spacing_1)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NewBloodSugarButton(onClick: () -> Unit) {
  TextButton(
      modifier = Modifier.testTag(NEW_BLOOD_SUGAR_BUTTON_TEST_TAG),
      onClick = onClick
  ) {
    Icon(
        painter = painterResource(R.drawable.ic_add_circle_blue1_24dp),
        contentDescription = null
    )

    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))

    Text(text = stringResource(R.string.bloodsugarhistory_add_blood_sugar_button).uppercase())
  }
}

private fun itemKey(item: BloodSugarHistoryListItem): Any = when (item) {
  NewBloodSugarButton -> "new_blood_sugar_button"
  is BloodSugarHistoryItem -> item.measurement.uuid
}

@Preview
@Composable
private fun BloodSugarHistoryScreenViewPreview() {
  SimpleTheme {
    BloodSugarHistoryScreenView(
        title = "Anish Acharya, M, 43",
        bloodSugars = flowOf(PagingData.from(previewItems())).collectAsLazyPagingItems(),
        onBackClick = {},
        onNewBloodSugarClick = {},
        onBloodSugarClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun BloodSugarHistoryScreenViewLongTextPreview() {
  SimpleTheme {
    BloodSugarHistoryScreenView(
        title = "Anish Acharya Chandrasekhar Venkataraman Subramaniam, M, 43",
        bloodSugars = flowOf(PagingData.from(previewItems())).collectAsLazyPagingItems(),
        onBackClick = {},
        onNewBloodSugarClick = {},
        onBloodSugarClick = {}
    )
  }
}

private fun previewItems(): List<BloodSugarHistoryListItem> {
  return listOf(
      NewBloodSugarButton,
      previewItem(
          uuid = UUID.fromString("b8f0e1c4-27c3-4d0e-9a58-9f4b1b3b4c01"),
          reading = BloodSugarReading(value = "350", type = Fasting),
          time = "10:30 AM",
          isEditable = true
      ),
      previewItem(
          uuid = UUID.fromString("2c1f0d5e-8b1a-4f3a-8a2d-6b7c9e0f1a02"),
          reading = BloodSugarReading(value = "120", type = Random),
          time = null,
          isEditable = false
      ),
      previewItem(
          uuid = UUID.fromString("7d3e2f1a-4b5c-4d6e-9f0a-1b2c3d4e5f03"),
          reading = BloodSugarReading(value = "6.5", type = HbA1c),
          time = null,
          isEditable = false
      )
  )
}

private fun previewItem(
    uuid: UUID,
    reading: BloodSugarReading,
    time: String?,
    isEditable: Boolean,
): BloodSugarHistoryItem {
  val instant = Instant.parse("2019-08-10T10:30:00Z")

  return BloodSugarHistoryItem(
      measurement = BloodSugarMeasurement(
          uuid = uuid,
          reading = reading,
          recordedAt = instant,
          patientUuid = UUID.fromString("0f3c2b1a-9e8d-4c7b-a6f5-e4d3c2b1a004"),
          userUuid = UUID.fromString("1a2b3c4d-5e6f-4a7b-8c9d-0e1f2a3b4c05"),
          facilityUuid = UUID.fromString("9e8d7c6b-5a4f-4e3d-2c1b-0a9f8e7d6c06"),
          timestamps = Timestamps(createdAt = instant, updatedAt = instant, deletedAt = null),
          syncStatus = SyncStatus.DONE
      ),
      bloodSugarDate = "10-Aug-2019",
      bloodSugarTime = time,
      isBloodSugarEditable = isEditable,
      bloodSugarUnitPreference = BloodSugarUnitPreference.Mg
  )
}
