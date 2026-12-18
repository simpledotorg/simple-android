package org.simple.clinic.summary.teleconsultation.contactdoctor

import org.simple.clinic.summary.teleconsultation.sync.MedicalOfficer
import java.util.UUID

data class DoctorListItem(
    val doctorId: UUID,
    val name: String,
    val number: String
) {

  companion object {
    fun from(medicalOfficers: List<MedicalOfficer>): List<DoctorListItem> {
      return medicalOfficers
          .map {
            DoctorListItem(
                doctorId = it.medicalOfficerId,
                name = it.fullName,
                number = it.phoneNumber
            )
          }
    }
  }
}
