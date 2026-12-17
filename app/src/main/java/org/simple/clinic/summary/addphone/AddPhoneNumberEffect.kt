package org.simple.clinic.summary.addphone

import java.util.UUID

sealed class AddPhoneNumberEffect

data class AddPhoneNumber(val patientUuid: UUID, val newNumber: String) : AddPhoneNumberEffect()

data class ValidatePhoneNumber(val newNumber: String) : AddPhoneNumberEffect()

sealed class AddPhoneNumberViewEffect : AddPhoneNumberEffect()

data object CloseDialog : AddPhoneNumberViewEffect()
