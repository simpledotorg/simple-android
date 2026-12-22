package org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.simple.clinic.TestData
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.MedicalInstructionsChanged
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.MedicalRegistrationIdChanged
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoModel

class TeleconsultDoctorInfoStateTest {

  @Test
  fun `restored text should be shown with the cursor at the end`() {
    val state = TeleconsultDoctorInfoState(
        initialInstructions = "Take after food",
        initialMedicalRegistrationId = "ABC123"
    )

    assertThat(state.instructions).isEqualTo(TextFieldValue("Take after food", TextRange(15)))
    assertThat(state.medicalRegistrationIdText).isEqualTo(TextFieldValue("ABC123", TextRange(6)))
  }

  @Test
  fun `changing the instructions text should emit the new instructions`() {
    val state = TeleconsultDoctorInfoState()
    val events = state.instructionChanges.test()

    state.onInstructionsChanged(TextFieldValue("Rest", TextRange(4)))

    assertThat(state.instructions.text).isEqualTo("Rest")
    events.assertValues(MedicalInstructionsChanged("Rest"))
  }

  @Test
  fun `moving the cursor in the instructions should not emit an event`() {
    val state = TeleconsultDoctorInfoState(initialInstructions = "Rest")
    val events = state.instructionChanges.test()

    state.onInstructionsChanged(TextFieldValue("Rest", TextRange(1)))

    assertThat(state.instructions.selection).isEqualTo(TextRange(1))
    events.assertNoValues()
  }

  @Test
  fun `changing the registration id text should emit the new registration id`() {
    val state = TeleconsultDoctorInfoState()
    val events = state.medicalRegistrationIdChanges.test()

    state.onMedicalRegistrationIdChanged(TextFieldValue("MR-1", TextRange(4)))

    assertThat(state.medicalRegistrationIdText.text).isEqualTo("MR-1")
    events.assertValues(MedicalRegistrationIdChanged("MR-1"))
  }

  @Test
  fun `moving the cursor in the registration id should not emit an event`() {
    val state = TeleconsultDoctorInfoState(initialMedicalRegistrationId = "MR-1")
    val events = state.medicalRegistrationIdChanges.test()

    state.onMedicalRegistrationIdChanged(TextFieldValue("MR-1", TextRange(0)))

    events.assertNoValues()
  }

  @Test
  fun `setting the stored registration id should show it and emit it`() {
    val state = TeleconsultDoctorInfoState()
    val events = state.medicalRegistrationIdChanges.test()

    state.setMedicalRegistrationId("MR-2")

    assertThat(state.medicalRegistrationIdText).isEqualTo(TextFieldValue("MR-2", TextRange(4)))
    events.assertValues(MedicalRegistrationIdChanged("MR-2"))
  }

  @Test
  fun `medical instructions and registration id should follow the latest model`() {
    val state = TeleconsultDoctorInfoState()

    assertThat(state.medicalInstructions).isEmpty()
    assertThat(state.medicalRegistrationId).isEmpty()

    state.onModelUpdated(
        TeleconsultDoctorInfoModel.create()
            .medicalInstructionsChanged("Rest")
            .medicalRegistrationIdLoaded("MR-3")
    )

    assertThat(state.medicalInstructions).isEqualTo("Rest")
    assertThat(state.medicalRegistrationId).isEqualTo("MR-3")
  }

  @Test
  fun `rendering the doctor acknowledgement should show the doctor name`() {
    val state = TeleconsultDoctorInfoState()

    state.renderDoctorAcknowledgement(TestData.loggedInUser(name = "Dr Anjali"))

    assertThat(state.doctorName).isEqualTo("Dr Anjali")
  }

  @Test
  fun `showing the add signature button should clear the signature error`() {
    val state = TeleconsultDoctorInfoState()

    state.showSignatureError()
    assertThat(state.showSignatureError).isTrue()

    state.showAddSignatureButton()

    assertThat(state.showSignatureError).isFalse()
    assertThat(state.signatureBitmap).isNull()
  }
}
