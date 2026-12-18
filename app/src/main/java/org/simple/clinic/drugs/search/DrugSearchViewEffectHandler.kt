package org.simple.clinic.drugs.search

import org.simple.clinic.mobius.ViewEffectsHandler

class DrugSearchViewEffectHandler(
    private val uiActions: UiActions
) : ViewEffectsHandler<DrugSearchViewEffect> {

  override fun handle(viewEffect: DrugSearchViewEffect) {
    when (viewEffect) {
      is SetDrugsSearchResults -> uiActions.setDrugSearchResults(viewEffect.searchResults)
      is OpenCustomDrugEntrySheetFromDrugList -> uiActions.openCustomDrugEntrySheetFromDrugList(viewEffect.drugUuid, viewEffect.patientUuid)
      is OpenCustomDrugEntrySheetFromDrugName -> uiActions.openCustomDrugEntrySheetFromDrugName(viewEffect.drugName, viewEffect.patientUuid)
    }
  }
}
