package org.simple.clinic.selectstate

import org.simple.clinic.appconfig.State

data class SelectableStateItem(
    val state: State,
    val isStateSelectedByUser: Boolean,
    val showDivider: Boolean
) {

  companion object {

    fun from(
        states: List<State>,
        selectedState: State?
    ): List<SelectableStateItem> {
      return states
          .mapIndexed { index, state ->
            val isLastStateInList = index == states.lastIndex
            val hasUserSelectedCountry = state == selectedState

            SelectableStateItem(
                state = state,
                isStateSelectedByUser = hasUserSelectedCountry,
                showDivider = !isLastStateInList
            )
          }
    }
  }
}
