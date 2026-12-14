package org.simple.clinic.instantsearch

import androidx.annotation.VisibleForTesting
import androidx.paging.PagingData
import androidx.paging.TerminalSeparatorType.SOURCE_COMPLETE
import androidx.paging.insertSeparators
import androidx.paging.map
import org.simple.clinic.facility.Facility
import org.simple.clinic.patient.Answer
import org.simple.clinic.patient.PatientSearchResult
import java.util.UUID

sealed class InstantSearchResultsItemType {

  companion object {

    fun from(
        patientSearchResults: PagingData<PatientSearchResult>,
        currentFacility: Facility,
        searchQuery: String?,
        isPatientReassignmentFeatureEnabled: Boolean,
    ): PagingData<InstantSearchResultsItemType> {
      return patientSearchResults
          .map { SearchResult.forSearchResult(it, currentFacility.uuid, searchQuery, isPatientReassignmentFeatureEnabled) }
          .insertSeparators(SOURCE_COMPLETE) { before, after -> insertHeaders(before, after, currentFacility) }
    }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    fun insertHeaders(
        beforeSearchResult: SearchResult?,
        afterSearchResult: SearchResult?,
        currentFacility: Facility
    ): InstantSearchResultsItemType? {
      return when {
        shouldAddAssignedFacility(beforeSearchResult, afterSearchResult) -> AssignedFacilityHeader(facilityName = currentFacility.name)
        shouldAddNearbyFacilityHeader(beforeSearchResult, afterSearchResult) -> NearbyFacilitiesHeader
        else -> null
      }
    }

    private fun shouldAddAssignedFacility(beforeSearchResult: SearchResult?, afterSearchResult: SearchResult?) =
        beforeSearchResult == null && afterSearchResult != null && afterSearchResult.isAtCurrentFacility

    private fun shouldAddNearbyFacilityHeader(beforeSearchResult: SearchResult?, afterSearchResult: SearchResult?) =
        isFirstSearchResultNotAtCurrentFacility(beforeSearchResult, afterSearchResult) || shouldAddNearbyFacilityHeaderInBetweenSearchResults(beforeSearchResult, afterSearchResult)

    private fun isFirstSearchResultNotAtCurrentFacility(beforeSearchResult: SearchResult?, afterSearchResult: SearchResult?) =
        beforeSearchResult == null && afterSearchResult != null && !afterSearchResult.isAtCurrentFacility

    private fun shouldAddNearbyFacilityHeaderInBetweenSearchResults(beforeSearchResult: SearchResult?, afterSearchResult: SearchResult?) =
        beforeSearchResult != null && afterSearchResult != null && beforeSearchResult.isAtCurrentFacility && !afterSearchResult.isAtCurrentFacility
  }

  data class AssignedFacilityHeader(val facilityName: String) : InstantSearchResultsItemType()

  data object NearbyFacilitiesHeader : InstantSearchResultsItemType()

  data class SearchResult(
      val searchResultViewModel: PatientSearchResultViewModel,
      val currentFacilityId: UUID,
      val searchQuery: String?
  ) : InstantSearchResultsItemType() {

    companion object {
      fun forSearchResult(
          searchResult: PatientSearchResult,
          currentFacilityId: UUID,
          searchQuery: String?,
          isPatientReassignmentFeatureEnabled: Boolean,
      ): SearchResult {
        return SearchResult(
            searchResultViewModel = mapPatientSearchResultToViewModel(searchResult, isPatientReassignmentFeatureEnabled),
            currentFacilityId = currentFacilityId,
            searchQuery = searchQuery
        )
      }

      private fun mapPatientSearchResultToViewModel(
          searchResult: PatientSearchResult,
          isPatientReassignmentFeatureEnabled: Boolean,
      ): PatientSearchResultViewModel {
        return PatientSearchResultViewModel(
            uuid = searchResult.uuid,
            fullName = searchResult.fullName,
            gender = searchResult.gender,
            ageDetails = searchResult.ageDetails,
            address = searchResult.address,
            phoneNumber = searchResult.phoneNumber,
            identifier = searchResult.identifier,
            assignedFacilityId = searchResult.assignedFacilityId,
            assignedFacilityName = searchResult.assignedFacilityName,
            status = searchResult.status,
            isEligibleForReassignment = searchResult.eligibleForReassignment == Answer.Yes && isPatientReassignmentFeatureEnabled,
        )
      }
    }

    val isAtCurrentFacility
      get() = searchResultViewModel.assignedFacilityId == currentFacilityId
  }
}
