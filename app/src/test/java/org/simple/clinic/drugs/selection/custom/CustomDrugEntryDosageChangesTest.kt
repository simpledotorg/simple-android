package org.simple.clinic.drugs.selection.custom

import androidx.compose.ui.text.TextRange
import com.google.common.truth.Truth.assertThat
import io.reactivex.subjects.PublishSubject
import org.junit.Test

class CustomDrugEntryDosageChangesTest {

  @Test
  fun `the saved dosage must be restored with the cursor at the end`() {
    // when
    val dosage = restoredDosage("10 mg")

    // then
    assertThat(dosage.text).isEqualTo("10 mg")
    assertThat(dosage.selection).isEqualTo(TextRange(5))
  }

  @Test
  fun `an empty dosage must be restored when no dosage was saved`() {
    // when
    val dosage = restoredDosage(null)

    // then
    assertThat(dosage.text).isEmpty()
    assertThat(dosage.selection).isEqualTo(TextRange.Zero)
  }

  @Test
  fun `the current dosage must be sent before the edited dosages`() {
    // given
    val dosageTextChanges = PublishSubject.create<String>()

    // when
    val testObserver = dosageEditedEvents(
        dosageTextChanges = dosageTextChanges,
        currentDosage = "10 mg"
    ).test()
    dosageTextChanges.onNext("10 mg ")
    dosageTextChanges.onNext("10 mg BD")

    // then
    testObserver
        .assertValues(DosageEdited("10 mg"), DosageEdited("10 mg "), DosageEdited("10 mg BD"))
        .assertNotComplete()
  }
}
