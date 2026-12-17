package org.simple.clinic.summary.updatephone

import org.simple.clinic.patient.PatientUuid

sealed class UpdatePhoneNumberEffect

data class PrefillPhoneNumber(val phoneNumber: String) : UpdatePhoneNumberViewEffect()

data class LoadPhoneNumber(val patientUuid: PatientUuid) : UpdatePhoneNumberEffect()

data class ValidatePhoneNumber(val phoneNumber: String) : UpdatePhoneNumberEffect()

data object ShowBlankPhoneNumberError : UpdatePhoneNumberViewEffect()

data class ShowPhoneNumberTooShortError(val minimumAllowedNumberLength: Int) : UpdatePhoneNumberViewEffect()

data object CloseDialog : UpdatePhoneNumberViewEffect()

data class SaveNewPhoneNumber(
    val patientUuid: PatientUuid,
    val newPhoneNumber: String
) : UpdatePhoneNumberEffect()

data class SaveExistingPhoneNumber(val patientUuid: PatientUuid) : UpdatePhoneNumberEffect()

sealed class UpdatePhoneNumberViewEffect : UpdatePhoneNumberEffect()
