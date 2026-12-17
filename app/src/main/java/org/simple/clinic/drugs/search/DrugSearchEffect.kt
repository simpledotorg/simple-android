package org.simple.clinic.drugs.search

import androidx.paging.PagingData
import java.util.UUID

sealed class DrugSearchEffect

data class SearchDrugs(val searchQuery: String) : DrugSearchEffect()

sealed class DrugSearchViewEffect : DrugSearchEffect()

data class SetDrugsSearchResults(val searchResults: PagingData<Drug>) : DrugSearchViewEffect()

data class OpenCustomDrugEntrySheetFromDrugList(
    val drugUuid: UUID,
    val patientUuid: UUID
) : DrugSearchViewEffect()

data class OpenCustomDrugEntrySheetFromDrugName(
    val drugName: String,
    val patientUuid: UUID
) : DrugSearchViewEffect()
