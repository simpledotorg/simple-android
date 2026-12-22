package org.simple.clinic.facilitypicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.simple.clinic.facility.Facility
import org.simple.clinic.facilitypicker.compose.FacilityPickerContent

@Composable
fun FacilityPicker(
    loopFactory: FacilityPickerLoop.Factory,
    pickFrom: PickFrom,
    onFacilitySelected: (Facility) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  var savedSearchQuery by rememberSaveable { mutableStateOf("") }
  val loop = remember(loopFactory, pickFrom) {
    loopFactory.create(pickFrom).apply { onSearchQueryChange(savedSearchQuery) }
  }
  val currentOnFacilitySelected by rememberUpdatedState(onFacilitySelected)

  DisposableEffect(loop) {
    loop.onFacilitySelected = { currentOnFacilitySelected(it) }
    loop.start()

    onDispose {
      loop.stop()
      loop.onFacilitySelected = {}
    }
  }

  FacilityPickerContent(
      modifier = modifier,
      searchQuery = loop.searchQuery,
      showProgress = loop.showProgress,
      facilityItems = loop.facilityItems,
      onSearchQueryChange = { query ->
        savedSearchQuery = query
        loop.onSearchQueryChange(query)
      },
      onFacilityClick = loop::onFacilityClick,
      onBackClick = onBackClick
  )
}
