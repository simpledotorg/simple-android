package org.simple.clinic.newentry.compose

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.form.compose.PatientFormFieldErrors
import org.simple.clinic.patient.form.compose.PatientFormFieldLabels

fun PatientEntryFieldLabels() = PatientFormFieldLabels(
    fullName = R.string.patiententry_full_name,
    phoneNumber = R.string.patiententry_phone_number,
    age = R.string.patiententry_age,
    dateOfBirth = R.string.patiententry_date_of_birth_unfocused,
    alternativeId = R.string.patiententry_bangladesh_national_id,
    streetAddress = R.string.patiententry_street_address,
    colonyOrVillage = R.string.patiententry_village_colony_ward,
    zone = R.string.patiententry_zone,
    district = R.string.patiententry_district,
    state = R.string.patiententry_state,
)

@Immutable
sealed interface PatientEntryShrId {

  data object Hidden : PatientEntryShrId

  data object AddButton : PatientEntryShrId

  data class Displayed(val identifier: String) : PatientEntryShrId
}

@Parcelize
data class PatientEntryFormInput(
    val fullName: String,
    val phoneNumber: String,
    val age: String,
    val dateOfBirth: String,
    val alternativeId: String,
    val streetAddress: String,
    val colonyOrVillage: String,
    val zone: String,
    val district: String,
    val state: String,
    val gender: Gender?,
    val isConsentGranted: Boolean,
    val errors: PatientFormFieldErrors,
    val showGenderError: Boolean,
) : Parcelable
