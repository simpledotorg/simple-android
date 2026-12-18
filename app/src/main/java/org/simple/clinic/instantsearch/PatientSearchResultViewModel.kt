package org.simple.clinic.instantsearch

import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.PatientAddress
import org.simple.clinic.patient.PatientAgeDetails
import org.simple.clinic.patient.PatientStatus
import org.simple.clinic.patient.businessid.Identifier
import java.util.UUID

data class PatientSearchResultViewModel(
    val uuid: UUID,
    val fullName: String,
    val gender: Gender,
    val ageDetails: PatientAgeDetails,
    val address: PatientAddress,
    val phoneNumber: String?,
    val identifier: Identifier?,
    val assignedFacilityId: UUID?,
    val assignedFacilityName: String?,
    val status: PatientStatus,
    val isEligibleForReassignment: Boolean,
)
