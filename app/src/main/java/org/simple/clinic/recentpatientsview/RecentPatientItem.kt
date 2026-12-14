package org.simple.clinic.recentpatientsview

import org.simple.clinic.patient.Answer
import org.simple.clinic.patient.RecentPatient
import org.simple.clinic.recentpatient.RecentPatientUiModel
import org.simple.clinic.util.UserClock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

sealed class RecentPatientItemType {

  companion object {

    fun create(
        recentPatients: List<RecentPatient>,
        userClock: UserClock,
        dateFormatter: DateTimeFormatter,
        isPatientReassignmentFeatureEnabled: Boolean,
    ): List<RecentPatientItemType> {
      val today = LocalDate.now(userClock)

      return recentPatients.map {
        recentPatientItem(
            it,
            today,
            userClock,
            dateFormatter,
            isPatientReassignmentFeatureEnabled
        )
      }
    }

    private fun recentPatientItem(
        recentPatient: RecentPatient,
        today: LocalDate,
        userClock: UserClock,
        dateFormatter: DateTimeFormatter,
        isPatientReassignmentFeatureEnabled: Boolean,
    ): RecentPatientItem {
      val model = RecentPatientUiModel.from(
          recentPatient = recentPatient,
          today = today,
          userClock = userClock,
          dateFormatter = dateFormatter,
          isEligibleForReassignment = isPatientReassignmentFeatureEnabled &&
              recentPatient.eligibleForReassignment == Answer.Yes
      )

      return RecentPatientItem(model)
    }
  }
}

data class RecentPatientItem(
    val model: RecentPatientUiModel
) : RecentPatientItemType() {

  val uuid: UUID get() = model.uuid
}

data object SeeAllItem : RecentPatientItemType()
