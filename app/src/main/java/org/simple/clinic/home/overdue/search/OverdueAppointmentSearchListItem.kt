package org.simple.clinic.home.overdue.search

import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import org.simple.clinic.home.overdue.OverdueAppointment
import org.simple.clinic.patient.Gender
import org.simple.clinic.util.UserClock
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID

sealed class OverdueAppointmentSearchListItem {

  companion object {

    fun from(
        appointments: PagingData<OverdueAppointment>,
        selectedOverdueAppointments: Set<UUID>,
        clock: UserClock,
        isOverdueSelectAndDownloadEnabled: Boolean,
    ): PagingData<OverdueAppointmentSearchListItem> {
      val overdueAppointments = appointments
          .map { overdueAppointment ->
            val isAppointmentSelected = selectedOverdueAppointments.contains(overdueAppointment.appointment.uuid)
            overdueAppointmentSearchListItem(
                overdueAppointment = overdueAppointment,
                clock = clock,
                isOverdueSelectAndDownloadEnabled = isOverdueSelectAndDownloadEnabled,
                isSelected = isAppointmentSelected
            )
          }
          .insertSeparators { before, after ->
            if (before == null && after != null && isOverdueSelectAndDownloadEnabled) {
              SelectAllOverdueAppointmentButton
            } else {
              null
            }
          }

      return overdueAppointments
    }

    private fun overdueAppointmentSearchListItem(
        overdueAppointment: OverdueAppointment,
        clock: UserClock,
        isOverdueSelectAndDownloadEnabled: Boolean,
        isSelected: Boolean
    ): OverdueAppointmentSearchListItem {
      return OverdueAppointmentRow(
          appointmentUuid = overdueAppointment.appointment.uuid,
          patientUuid = overdueAppointment.appointment.patientUuid,
          name = overdueAppointment.fullName,
          gender = overdueAppointment.gender,
          age = overdueAppointment.ageDetails.estimateAge(clock),
          phoneNumber = overdueAppointment.phoneNumber?.number,
          overdueDays = daysBetweenNowAndDate(overdueAppointment.appointment.scheduledDate, clock),
          villageName = overdueAppointment.patientAddress.colonyOrVillage,
          isOverdueSelectAndDownloadEnabled = isOverdueSelectAndDownloadEnabled,
          isSelected = isSelected
      )
    }

    private fun daysBetweenNowAndDate(
        date: LocalDate,
        clock: UserClock
    ): Int {
      return ChronoUnit.DAYS.between(date, LocalDate.now(clock)).toInt()
    }
  }

  data class OverdueAppointmentRow(
      val appointmentUuid: UUID,
      val patientUuid: UUID,
      val name: String,
      val gender: Gender,
      val age: Int,
      val phoneNumber: String? = null,
      val overdueDays: Int,
      val villageName: String?,
      val isOverdueSelectAndDownloadEnabled: Boolean,
      val isSelected: Boolean
  ) : OverdueAppointmentSearchListItem()

  data object SelectAllOverdueAppointmentButton : OverdueAppointmentSearchListItem()
}
