package org.simple.clinic.editpatient.deletepatient

data class DeleteReasonItem(
    val reason: PatientDeleteReason,
    val isSelected: Boolean
) {

  companion object {

    fun from(
        deleteReasons: List<PatientDeleteReason>,
        selectedReason: PatientDeleteReason?
    ): List<DeleteReasonItem> {
      return deleteReasons.map { deleteReason ->
        DeleteReasonItem(
            reason = deleteReason,
            isSelected = deleteReason == selectedReason
        )
      }
    }
  }
}
