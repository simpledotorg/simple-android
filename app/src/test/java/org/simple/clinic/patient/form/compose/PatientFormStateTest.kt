package org.simple.clinic.patient.form.compose

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PatientFormStateTest {

  private val digits = "0123456789"

  @Test
  fun `a value with only allowed characters should not change`() {
    val value = TextFieldValue(text = "98765", selection = TextRange(2))

    assertThat(value.keepingOnly(digits)).isSameInstanceAs(value)
  }

  @Test
  fun `pasting a phone number with other characters should keep only the digits`() {
    val value = TextFieldValue(text = "+91 98765 43210", selection = TextRange(15))

    assertThat(value.keepingOnly(digits))
        .isEqualTo(TextFieldValue(text = "919876543210", selection = TextRange(12)))
  }

  @Test
  fun `typing a disallowed character should drop it and keep the cursor in place`() {
    val value = TextFieldValue(text = "98-765", selection = TextRange(3))

    assertThat(value.keepingOnly(digits))
        .isEqualTo(TextFieldValue(text = "98765", selection = TextRange(2)))
  }

  @Test
  fun `a selection should be moved to the same characters after filtering`() {
    val value = TextFieldValue(text = "+1 234", selection = TextRange(3, 6))

    assertThat(value.keepingOnly(digits))
        .isEqualTo(TextFieldValue(text = "1234", selection = TextRange(1, 4)))
  }
}
