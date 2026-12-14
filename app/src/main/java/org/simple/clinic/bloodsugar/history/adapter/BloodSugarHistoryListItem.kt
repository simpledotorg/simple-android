package org.simple.clinic.bloodsugar.history.adapter

import androidx.paging.PagingData
import androidx.paging.insertSeparators
import org.simple.clinic.bloodsugar.BloodSugarMeasurement
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference

sealed interface BloodSugarHistoryListItem {

  companion object {
    fun from(history: PagingData<BloodSugarHistoryListItem>) = history
        .insertSeparators { previous: BloodSugarHistoryListItem?, next: BloodSugarHistoryListItem? ->
          if (previous == null && next != null) {
            NewBloodSugarButton
          } else {
            null
          }
        }
  }

  data object NewBloodSugarButton : BloodSugarHistoryListItem

  data class BloodSugarHistoryItem(
      val measurement: BloodSugarMeasurement,
      val bloodSugarDate: String,
      val bloodSugarTime: String?,
      val isBloodSugarEditable: Boolean,
      val bloodSugarUnitPreference: BloodSugarUnitPreference
  ) : BloodSugarHistoryListItem
}
