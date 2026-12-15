package org.simple.clinic.editpatient.compose

import androidx.compose.runtime.Immutable
import org.simple.clinic.R
import org.simple.clinic.patient.form.compose.PatientFormFieldLabels

fun EditPatientFieldLabels() = PatientFormFieldLabels(
    fullName = R.string.patientedit_full_name,
    phoneNumber = R.string.patientedit_phone_number,
    age = R.string.patientedit_age,
    dateOfBirth = R.string.patientedit_date_of_birth_unfocused,
    alternativeId = R.string.patientedit_bangladesh_national_id,
    streetAddress = R.string.patientedit_street_address,
    colonyOrVillage = R.string.patientedit_colony_or_village,
    zone = R.string.patientedit_zone,
    district = R.string.patientedit_district,
    state = R.string.patientedit_state,
)

@Immutable
data class EditPatientBpPassport(
    val identifier: String,
    val isHighlighted: Boolean,
)

@Immutable
sealed interface EditPatientShrId {

  data object Hidden : EditPatientShrId

  data object AddButton : EditPatientShrId

  data class Displayed(
      val label: String,
      val identifier: String,
      val isHighlighted: Boolean,
  ) : EditPatientShrId
}
