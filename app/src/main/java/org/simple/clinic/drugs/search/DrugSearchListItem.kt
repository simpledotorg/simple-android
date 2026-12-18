package org.simple.clinic.drugs.search

import androidx.annotation.VisibleForTesting
import androidx.paging.PagingData
import androidx.paging.TerminalSeparatorType.SOURCE_COMPLETE
import androidx.paging.insertSeparators
import androidx.paging.map
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel

sealed class DrugSearchListItem {

  companion object {

    fun from(
        searchResults: PagingData<Drug>,
        searchQuery: String,
        drugFrequencyToLabelMap: Map<DrugFrequency?, DrugFrequencyLabel>
    ): PagingData<DrugSearchListItem> {
      return searchResults
          .map { DrugSearchResult(it, drugFrequencyToLabelMap) }
          .insertSeparators(SOURCE_COMPLETE) { oldItem, newItem ->
            insertSeparators(oldItem, newItem, searchQuery)
          }
    }

    @VisibleForTesting
    fun insertSeparators(
        oldItem: DrugSearchListItem?,
        newItem: DrugSearchListItem?,
        searchQuery: String
    ): DrugSearchListItem? {
      return if (oldItem != null && newItem != null) {
        Divider
      } else if (oldItem == null && newItem == null) {
        NewCustomDrug(name = searchQuery)
      } else if (oldItem == null && newItem != null) {
        TopCornerCapItem
      } else if (oldItem != null && newItem == null) {
        BottomCornerCapItem
      } else {
        null
      }
    }
  }

  data class DrugSearchResult(
      val drug: Drug,
      val drugFrequencyToLabelMap: Map<DrugFrequency?, DrugFrequencyLabel>
  ) : DrugSearchListItem() {

    fun drugName(drugNameSeparator: String): String {
      return buildString {
        append(drug.name)

        if (!drug.dosage.isNullOrBlank()) {
          append("$drugNameSeparator${drug.dosage}")
        }

        if (drug.frequency != null) {
          val frequencyLabel = drugFrequencyToLabelMap[drug.frequency]!!.label
          append("$drugNameSeparator${frequencyLabel}")
        }
      }
    }
  }

  data object Divider : DrugSearchListItem()

  data class NewCustomDrug(val name: String) : DrugSearchListItem()

  data object TopCornerCapItem : DrugSearchListItem()

  data object BottomCornerCapItem : DrugSearchListItem()
}
