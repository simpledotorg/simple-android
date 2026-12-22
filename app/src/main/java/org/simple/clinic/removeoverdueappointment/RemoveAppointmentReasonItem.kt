package org.simple.clinic.removeoverdueappointment

import org.simple.clinic.contactpatient.RemoveAppointmentReason

data class RemoveAppointmentReasonItem(
    val reason: RemoveAppointmentReason,
    val isSelected: Boolean,
    val showDivider: Boolean
) {

  companion object {

    fun from(
        reasons: List<RemoveAppointmentReason>,
        selected: RemoveAppointmentReason?
    ): List<RemoveAppointmentReasonItem> {
      return reasons.mapIndexed { index, reason ->
        RemoveAppointmentReasonItem(
            reason = reason,
            isSelected = reason == selected,
            showDivider = index != reasons.lastIndex
        )
      }
    }
  }
}
