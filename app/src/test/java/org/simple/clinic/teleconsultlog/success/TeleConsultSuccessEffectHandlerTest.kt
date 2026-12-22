package org.simple.clinic.teleconsultlog.success

import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.junit.After
import org.junit.Test
import org.simple.clinic.TestData
import org.simple.clinic.mobius.EffectHandlerTestCase
import org.simple.clinic.patient.PatientRepository
import org.simple.clinic.teleconsultlog.success.TeleConsultSuccessEffect.GoToHomeScreen
import org.simple.clinic.teleconsultlog.success.TeleConsultSuccessEffect.GoToPrescriptionScreen
import org.simple.clinic.teleconsultlog.success.TeleConsultSuccessEffect.LoadPatientDetails
import org.simple.clinic.util.scheduler.TestSchedulersProvider
import java.util.UUID

class TeleConsultSuccessEffectHandlerTest {
  private val patientRepository = mock<PatientRepository>()
  private val uiActions = mock<TeleConsultSuccessScreenUiActions>()
  private val patientUuid = UUID.fromString("12111fab-1585-4d8f-982d-d3cd5b48ad1a")
  private val teleconsultRecordId = UUID.fromString("13dcd7dc-129b-4436-8bcc-39b318e10f59")
  private val patient = TestData.patient(uuid = patientUuid)
  private val viewEffectHandler = TeleConsultSuccessViewEffectHandler(uiActions)
  private val effectHandler = TeleConsultSuccessEffectHandler(
      schedulersProvider = TestSchedulersProvider.trampoline(),
      patientRepository = patientRepository,
      viewEffectsConsumer = viewEffectHandler::handle
  ).build()
  private val testCase = EffectHandlerTestCase(effectHandler)

  @After
  fun teardown() {
    testCase.dispose()
  }

  @Test
  fun `when load patient details effect is received, then load patient`() {
    // given
    whenever(patientRepository.patientImmediate(patientUuid)) doReturn patient

    // when
    testCase.dispatch(LoadPatientDetails(patientUuid))

    // then
    testCase.assertOutgoingEvents(PatientDetailsLoaded(patient))
    verifyNoMoreInteractions(uiActions)
  }

  @Test
  fun `when go to home screen effect is received, then open home screen`() {
    // when
    testCase.dispatch(GoToHomeScreen)

    // then
    testCase.assertNoOutgoingEvents()
    verify(uiActions).goToHomeScreen()
    verifyNoMoreInteractions(uiActions)
  }

  @Test
  fun `when go to prescription effect is received, then open prescription screen`() {
    // when
    testCase.dispatch(GoToPrescriptionScreen(patientUuid, teleconsultRecordId))

    // then
    testCase.assertNoOutgoingEvents()
    verify(uiActions).goToPrescriptionScreen(patientUuid = patientUuid, teleconsultRecordId = teleconsultRecordId)
    verifyNoMoreInteractions(uiActions)
  }
}
