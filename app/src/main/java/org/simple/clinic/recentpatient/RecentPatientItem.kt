package org.simple.clinic.recentpatient

import androidx.paging.PagingData
import androidx.paging.map
import org.simple.clinic.patient.RecentPatient
import org.simple.clinic.util.UserClock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

data class RecentPatientItem(
    val model: RecentPatientUiModel
) {

  companion object {
    fun create(
        recentPatients: PagingData<RecentPatient>,
        userClock: UserClock,
        dateFormatter: DateTimeFormatter
    ): PagingData<RecentPatientItem> {
      val today = LocalDate.now(userClock)
      return recentPatients.map { recentPatientItem(it, today, userClock, dateFormatter) }
    }

    private fun recentPatientItem(
        recentPatient: RecentPatient,
        today: LocalDate,
        userClock: UserClock,
        dateFormatter: DateTimeFormatter
    ): RecentPatientItem {
      val model = RecentPatientUiModel.from(
          recentPatient = recentPatient,
          today = today,
          userClock = userClock,
          dateFormatter = dateFormatter,
          isEligibleForReassignment = false
      )

      return RecentPatientItem(model)
    }
  }

  val uuid: UUID get() = model.uuid
}
