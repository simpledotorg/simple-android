package org.simple.clinic.teleconsultlog.prescription.medicines

import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency
import java.time.Duration

data class TeleconsultMedicineItem(
    val prescribedDrug: PrescribedDrug,
    val defaultDuration: Duration,
    val defaultFrequency: MedicineFrequency,
    val medicineFrequencyToLabelMap: Map<MedicineFrequency?, DrugFrequencyLabel>
) {

  companion object {

    fun from(
        medicines: List<PrescribedDrug>,
        defaultDuration: Duration,
        defaultFrequency: MedicineFrequency,
        medicineFrequencyToLabelMap: Map<MedicineFrequency?, DrugFrequencyLabel>
    ): List<TeleconsultMedicineItem> {
      return medicines
          .map { prescribedDrug ->
            TeleconsultMedicineItem(
                prescribedDrug = prescribedDrug,
                defaultDuration = defaultDuration,
                defaultFrequency = defaultFrequency,
                medicineFrequencyToLabelMap = medicineFrequencyToLabelMap
            )
          }
    }
  }
}
