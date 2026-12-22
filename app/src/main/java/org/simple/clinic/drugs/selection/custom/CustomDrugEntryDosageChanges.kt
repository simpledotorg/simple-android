package org.simple.clinic.drugs.selection.custom

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import io.reactivex.Observable

fun restoredDosage(savedDosage: String?): TextFieldValue {
  val dosage = savedDosage.orEmpty()
  return TextFieldValue(text = dosage, selection = TextRange(dosage.length))
}

fun dosageEditedEvents(
    dosageTextChanges: Observable<String>,
    currentDosage: String
): Observable<DosageEdited> {
  return dosageTextChanges
      .startWith(currentDosage)
      .map(::DosageEdited)
}
