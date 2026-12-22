package org.simple.clinic.drugs.selection

import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency

sealed class DrugListItem(open val prescribedDrug: PrescribedDrug? = null)

data class ProtocolDrugListItem(
    val id: Int,
    val drugName: String,
    override val prescribedDrug: PrescribedDrug?,
    val hasTopCorners: Boolean,
    val medicineFrequencyToLabelMap: Map<MedicineFrequency?, DrugFrequencyLabel>
) : DrugListItem(prescribedDrug) {

  val dosageAndFrequency: String
    get() = dosageAndFrequency(prescribedDrug, medicineFrequencyToLabelMap)

  fun withTopCorners(): ProtocolDrugListItem {
    return copy(hasTopCorners = true)
  }
}

data class CustomPrescribedDrugListItem(
    override val prescribedDrug: PrescribedDrug,
    val hasTopCorners: Boolean,
    val medicineFrequencyToLabelMap: Map<MedicineFrequency?, DrugFrequencyLabel>
) : DrugListItem(prescribedDrug) {

  val dosageAndFrequency: String
    get() = dosageAndFrequency(prescribedDrug, medicineFrequencyToLabelMap)

  fun withTopCorners(): CustomPrescribedDrugListItem {
    return copy(hasTopCorners = true)
  }
}

data object AddNewPrescriptionListItem : DrugListItem()

private fun dosageAndFrequency(
    prescribedDrug: PrescribedDrug?,
    medicineFrequencyToLabelMap: Map<MedicineFrequency?, DrugFrequencyLabel>
): String {
  val medicineFrequency = if (prescribedDrug?.frequency == null) null else medicineFrequencyToLabelMap[prescribedDrug.frequency]!!.label
  return listOfNotNull(prescribedDrug?.dosage, medicineFrequency).joinToString()
}
