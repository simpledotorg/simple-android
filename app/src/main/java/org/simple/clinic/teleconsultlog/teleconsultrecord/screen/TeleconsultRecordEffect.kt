package org.simple.clinic.teleconsultlog.teleconsultrecord.screen

import org.simple.clinic.teleconsultlog.teleconsultrecord.Answer
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultationType
import java.util.UUID

sealed class TeleconsultRecordEffect

sealed class TeleconsultRecordViewEffect : TeleconsultRecordEffect()

data object GoBack : TeleconsultRecordViewEffect()

data object NavigateToTeleconsultSuccess : TeleconsultRecordViewEffect()

data class LoadTeleconsultRecord(val teleconsultRecordId: UUID) : TeleconsultRecordEffect()

data class CreateTeleconsultRecord(
    val teleconsultRecordId: UUID,
    val patientUuid: UUID,
    val teleconsultationType: TeleconsultationType,
    val patientTookMedicine: Answer,
    val patientConsented: Answer
) : TeleconsultRecordEffect()

data class LoadPatientDetails(val patientUuid: UUID) : TeleconsultRecordEffect()

data object ShowTeleconsultNotRecordedWarning : TeleconsultRecordViewEffect()

data class ValidateTeleconsultRecord(val teleconsultRecordId: UUID) : TeleconsultRecordEffect()

data class ClonePatientPrescriptions(
    val patientUuid: UUID,
    val teleconsultRecordId: UUID
) : TeleconsultRecordEffect()
