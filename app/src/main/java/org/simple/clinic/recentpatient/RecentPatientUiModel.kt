package org.simple.clinic.recentpatient

import org.simple.clinic.medicalhistory.Answer.Suspected
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.RecentPatient
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.toLocalDateAtZone
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

data class RecentPatientUiModel(
    val uuid: UUID,
    val name: String,
    val age: Int,
    val gender: Gender,
    val updatedAt: Instant,
    val dateFormatter: DateTimeFormatter,
    val clock: UserClock,
    val isNewRegistration: Boolean,
    val isEligibleForReassignment: Boolean = false,
    val isSuspectedForHypertension: Boolean = false,
    val isSuspectedForDiabetes: Boolean = false
) {
  companion object {
    fun from(
        recentPatient: RecentPatient,
        today: LocalDate,
        userClock: UserClock,
        dateFormatter: DateTimeFormatter,
        isEligibleForReassignment: Boolean = false
    ): RecentPatientUiModel {
      val patientRegisteredOnDate = recentPatient.patientRecordedAt.toLocalDateAtZone(userClock.zone)
      val isNewRegistration = today == patientRegisteredOnDate

      return RecentPatientUiModel(
          uuid = recentPatient.uuid,
          name = recentPatient.fullName,
          age = recentPatient.ageDetails.estimateAge(userClock),
          gender = recentPatient.gender,
          updatedAt = recentPatient.updatedAt,
          dateFormatter = dateFormatter,
          clock = userClock,
          isNewRegistration = isNewRegistration,
          isEligibleForReassignment = isEligibleForReassignment,
          isSuspectedForHypertension = recentPatient.diagnosedWithHypertension == Suspected,
          isSuspectedForDiabetes = recentPatient.diagnosedWithDiabetes == Suspected
      )
    }
  }
}
