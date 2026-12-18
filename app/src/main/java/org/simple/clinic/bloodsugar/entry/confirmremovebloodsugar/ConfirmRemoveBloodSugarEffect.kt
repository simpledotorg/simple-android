package org.simple.clinic.bloodsugar.entry.confirmremovebloodsugar

import java.util.UUID

sealed class ConfirmRemoveBloodSugarEffect

sealed class ConfirmRemoveBloodSugarViewEffect : ConfirmRemoveBloodSugarEffect()

data class MarkBloodSugarAsDeleted(val bloodSugarMeasurementUuid: UUID) : ConfirmRemoveBloodSugarEffect()

data object CloseConfirmRemoveBloodSugarDialog : ConfirmRemoveBloodSugarViewEffect()
