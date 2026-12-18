package org.simple.clinic.bp.history.adapter

import androidx.paging.PagingData
import androidx.paging.insertSeparators
import org.simple.clinic.bp.BloodPressureMeasurement

sealed interface BloodPressureHistoryListItem {

  companion object {
    fun from(history: PagingData<BloodPressureHistoryListItem>) = history
        .insertSeparators { previous: BloodPressureHistoryListItem?, next: BloodPressureHistoryListItem? ->
          if (previous == null && next != null) {
            NewBpButton
          } else {
            null
          }
        }
  }

  data object NewBpButton : BloodPressureHistoryListItem

  data class BloodPressureHistoryItem(
      val measurement: BloodPressureMeasurement,
      val isBpEditable: Boolean,
      val isBpHigh: Boolean,
      val bpDate: String,
      val bpTime: String?
  ) : BloodPressureHistoryListItem
}
