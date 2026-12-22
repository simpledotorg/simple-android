package org.simple.clinic.drugs.selection.dosage

import org.simple.clinic.protocol.ProtocolDrug

sealed class DosageListItem {

  companion object {
    fun from(
        protocolDrugs: List<ProtocolDrug>,
        hasExistingPrescription: Boolean
    ): List<DosageListItem> {
      return protocolDrugs
          .map(::WithDosage)
          .plus(WithoutDosage(hasExistingPrescription))
    }
  }

  data class WithDosage(val protocolDrug: ProtocolDrug) : DosageListItem()

  data class WithoutDosage(val hasExistingPrescription: Boolean) : DosageListItem()
}
