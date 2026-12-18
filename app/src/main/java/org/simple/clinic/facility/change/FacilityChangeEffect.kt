package org.simple.clinic.facility.change

import org.simple.clinic.facility.Facility

sealed class FacilityChangeEffect

data object LoadCurrentFacility : FacilityChangeEffect()

sealed class FacilityChangeViewEffect : FacilityChangeEffect()

data class OpenConfirmFacilityChangeSheet(val facility: Facility) : FacilityChangeViewEffect()

data object GoBack : FacilityChangeViewEffect()
