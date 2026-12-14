package org.simple.clinic.teleconsultlog.prescription

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.jakewharton.rxbinding3.appcompat.navigationClicks
import com.jakewharton.rxbinding3.view.clicks
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.activity.ActivityLifecycle
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenTeleconsultPrescriptionBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.patient.Patient
import org.simple.clinic.patient.displayLetterRes
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoEffectHandler
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose.TeleconsultDoctorInfo
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose.TeleconsultDoctorInfoState
import org.simple.clinic.teleconsultlog.prescription.patientinfo.TeleconsultPatientInfoEffectHandler
import org.simple.clinic.teleconsultlog.prescription.patientinfo.compose.TeleconsultPatientInfo
import org.simple.clinic.teleconsultlog.shareprescription.TeleconsultSharePrescriptionScreenKey
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.applyInsetsBottomPadding
import org.simple.clinic.util.applyStatusBarPadding
import org.simple.clinic.widgets.UiEvent
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

class TeleconsultPrescriptionScreen : BaseScreen<
    TeleconsultPrescriptionScreen.Key,
    ScreenTeleconsultPrescriptionBinding,
    TeleconsultPrescriptionModel,
    TeleconsultPrescriptionEvent,
    TeleconsultPrescriptionEffect,
    Unit>(), TeleconsultPrescriptionUi, TeleconsultPrescriptionUiActions {

  private val appbar
    get() = binding.appbar

  private val toolbar
    get() = binding.toolbar

  private val teleconsultPrescriptionPatientInfoComposeView
    get() = binding.teleconsultPrescriptionPatientInfoComposeView

  private val teleconsultPrescriptionDoctorInfoComposeView
    get() = binding.teleconsultPrescriptionDoctorInfoComposeView

  private val teleconsultPrescriptionMedicinesView
    get() = binding.teleconsultPrescriptionMedicinesView

  private val buttonFrame
    get() = binding.buttonFrame

  private val nextButton
    get() = binding.nextButton

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandler: TeleconsultPrescriptionEffectHandler.Factory

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var patientInfoEffectHandler: TeleconsultPatientInfoEffectHandler

  @Inject
  @Named("full_date")
  lateinit var fullDateFormatter: DateTimeFormatter

  @Inject
  lateinit var doctorInfoEffectHandlerFactory: TeleconsultDoctorInfoEffectHandler.Factory

  @Inject
  lateinit var activityLifecycle: Observable<ActivityLifecycle>

  private var doctorInfoState = TeleconsultDoctorInfoState()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun defaultModel() = TeleconsultPrescriptionModel.create(
      screenKey.teleconsultRecordId,
      screenKey.patientUuid
  )

  override fun events() = Observable
      .merge(
          backClicks(),
          nextClicks()
      )
      .compose(ReportAnalyticsEvents())
      .cast<TeleconsultPrescriptionEvent>()

  override fun createInit() = TeleconsultPrescriptionInit()

  override fun createUpdate() = TeleconsultPrescriptionUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<Unit>) = effectHandler
      .create(this)
      .build()

  override fun uiRenderer() = TeleconsultPrescriptionUiRenderer(this)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = ScreenTeleconsultPrescriptionBinding
      .inflate(layoutInflater, container, false)

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    if (savedInstanceState != null) {
      doctorInfoState = TeleconsultDoctorInfoState(
          initialInstructions = savedInstanceState.getString(KEY_DOCTOR_INFO_INSTRUCTIONS).orEmpty(),
          initialMedicalRegistrationId = savedInstanceState.getString(KEY_DOCTOR_INFO_MEDICAL_REGISTRATION_ID).orEmpty()
      )
    }

    appbar.applyStatusBarPadding()
    buttonFrame.applyInsetsBottomPadding()

    teleconsultPrescriptionPatientInfoComposeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          TeleconsultPatientInfo(
              patientUuid = screenKey.patientUuid,
              effectHandler = patientInfoEffectHandler,
              userClock = userClock,
              dateFormatter = fullDateFormatter
          )
        }
      }
    }

    teleconsultPrescriptionDoctorInfoComposeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          TeleconsultDoctorInfo(
              state = doctorInfoState,
              effectHandlerFactory = doctorInfoEffectHandlerFactory,
              activityLifecycle = activityLifecycle
          )
        }
      }
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_DOCTOR_INFO_INSTRUCTIONS, doctorInfoState.instructions.text)
    outState.putString(KEY_DOCTOR_INFO_MEDICAL_REGISTRATION_ID, doctorInfoState.medicalRegistrationIdText.text)
  }

  override fun renderPatientDetails(patient: Patient) {
    val ageValue = patient.ageDetails.estimateAge(userClock)
    val patientGender = patient.gender
    toolbar.title = getString(
        R.string.screen_teleconsult_prescription_patient_details,
        patient.fullName,
        getString(patientGender.displayLetterRes),
        ageValue.toString()
    )
  }

  override fun goBackToPreviousScreen() {
    router.pop()
  }

  override fun showSignatureRequiredError() {
    doctorInfoState.showSignatureError()
  }

  override fun showMedicinesRequiredError() {
    teleconsultPrescriptionMedicinesView.showMedicinesRequiredError()
  }

  override fun openSharePrescriptionScreen(patientUuid: UUID, medicalInstructions: String) {
    router.push(TeleconsultSharePrescriptionScreenKey(patientUuid, medicalInstructions))
  }

  private fun backClicks(): Observable<UiEvent> {
    return toolbar
        .navigationClicks()
        .map { BackClicked }
  }

  private fun nextClicks(): Observable<UiEvent> {
    return nextButton
        .clicks()
        .map {
          val medicalInstructions = doctorInfoState.medicalInstructions
          val medicalRegistrationId = doctorInfoState.medicalRegistrationId

          NextButtonClicked(
              medicalInstructions = medicalInstructions,
              medicalRegistrationId = medicalRegistrationId
          )
        }
  }

  companion object {
    private const val KEY_DOCTOR_INFO_INSTRUCTIONS = "doctorInfoInstructions"
    private const val KEY_DOCTOR_INFO_MEDICAL_REGISTRATION_ID = "doctorInfoMedicalRegistrationId"
  }

  @Parcelize
  data class Key(
      val patientUuid: UUID,
      val teleconsultRecordId: UUID,
      override val analyticsName: String = "Teleconsultation Prescription"
  ) : ScreenKey() {

    override fun instantiateFragment() = TeleconsultPrescriptionScreen()
  }

  interface Injector {
    fun inject(target: TeleconsultPrescriptionScreen)
  }
}
