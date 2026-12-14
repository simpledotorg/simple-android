package org.simple.clinic.teleconsultlog.shareprescription

import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency
import java.time.Duration

data class TeleconsultSharePrescriptionItem(
    val prescribedDrug: PrescribedDrug,
    val defaultDuration: Duration,
    val defaultFrequency: MedicineFrequency
) {

  companion object {
    fun from(
        medicines: List<PrescribedDrug>,
        defaultDuration: Duration,
        defaultFrequency: MedicineFrequency
    ): List<TeleconsultSharePrescriptionItem> {
      return medicines
          .map { prescribedDrug ->
            TeleconsultSharePrescriptionItem(
                prescribedDrug = prescribedDrug,
                defaultDuration = defaultDuration,
                defaultFrequency = defaultFrequency
            )
          }
    }
  }
}
