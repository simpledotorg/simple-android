package org.simple.clinic.facility.change.confirm

import org.simple.clinic.facility.Facility

sealed class ConfirmFacilityChangeEffect

data class ChangeFacilityEffect(val selectedFacility: Facility) : ConfirmFacilityChangeEffect()

sealed class ConfirmFacilityChangeViewEffect : ConfirmFacilityChangeEffect()

data object CloseSheet : ConfirmFacilityChangeViewEffect()

data object LoadCurrentFacility : ConfirmFacilityChangeEffect()

data object TouchFacilitySyncGroupSwitchedAtTime : ConfirmFacilityChangeEffect()
