package org.simple.clinic.teleconsultlog.teleconsultrecord.screen

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenTeleconsultRecordBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.HandlesBack
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.patient.Patient
import org.simple.clinic.patient.displayLetterRes
import org.simple.clinic.teleconsultlog.success.TeleConsultSuccessScreen
import org.simple.clinic.teleconsultlog.teleconsultrecord.Answer
import org.simple.clinic.teleconsultlog.teleconsultrecord.Answer.No
import org.simple.clinic.teleconsultlog.teleconsultrecord.Answer.Yes
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultationType
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultationType.Audio
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultationType.Message
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultationType.Video
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose.TeleconsultRecordScreenView
import org.simple.clinic.util.UserClock
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class TeleconsultRecordScreen :
    BaseScreen<
        TeleconsultRecordScreenKey,
        ScreenTeleconsultRecordBinding,
        TeleconsultRecordModel,
        TeleconsultRecordEvent,
        TeleconsultRecordEffect,
        TeleconsultRecordViewEffect>(),
    TeleconsultRecordUi,
    UiActions,
    HandlesBack {

  private val composeView
    get() = binding.composeView

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: TeleconsultRecordEffectHandler.Factory

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var activity: AppCompatActivity

  private val hardwareBackClicks = PublishSubject.create<BackClicked>()

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var title by mutableStateOf("")

  private var selectedTeleconsultationType by mutableStateOf<TeleconsultationType?>(null)

  private var patientTookMedicines by mutableStateOf(false)

  private var patientConsented by mutableStateOf(false)

  private var isDoneInProgress by mutableStateOf(true)

  override fun defaultModel() = TeleconsultRecordModel.create(
      patientUuid = screenKey.patientUuid,
      teleconsultRecordId = screenKey.teleconsultRecordId
  )

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenTeleconsultRecordBinding.inflate(layoutInflater, container, false)

  override fun uiRenderer() = TeleconsultRecordUiRenderer(this)

  override fun events() = Observable
      .merge(
          composeUiEvents,
          hardwareBackClicks
      )
      .compose(ReportAnalyticsEvents())
      .cast<TeleconsultRecordEvent>()

  override fun createUpdate() = TeleconsultRecordUpdate()

  override fun createInit() = TeleconsultRecordInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<TeleconsultRecordViewEffect>) = effectHandlerFactory.create(viewEffectsConsumer).build()

  override fun viewEffectHandler() = TeleconsultRecordViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          TeleconsultRecordScreenView(
              title = title,
              teleconsultationType = selectedTeleconsultationType,
              patientTookMedicines = patientTookMedicines,
              patientConsented = patientConsented,
              isDoneInProgress = isDoneInProgress,
              onBackClick = { composeUiEvents.onNext(BackClicked) },
              onTeleconsultationTypeSelected = { selectedTeleconsultationType = it },
              onPatientTookMedicinesChange = { patientTookMedicines = it },
              onPatientConsentedChange = { patientConsented = it },
              onDoneClick = ::onDoneClicked
          )
        }
      }
    }
  }

  override fun renderPatientDetails(patient: Patient) {
    val ageValue = patient.ageDetails.estimateAge(userClock)
    val patientGender = patient.gender
    title = requireContext().getString(
        R.string.screen_teleconsult_record_patient_details,
        patient.fullName,
        requireContext().getString(patientGender.displayLetterRes),
        ageValue.toString()
    )
  }

  override fun setTeleconsultationType(teleconsultationType: TeleconsultationType) {
    selectedTeleconsultationType = when (teleconsultationType) {
      Audio, Video, Message -> teleconsultationType
      is TeleconsultationType.Unknown -> null
    }
  }

  override fun setPatientTookMedicines(patientTookMedicines: Answer) {
    this.patientTookMedicines = booleanForAnswer(patientTookMedicines)
  }

  override fun setPatientConsented(patientConsented: Answer) {
    this.patientConsented = booleanForAnswer(patientConsented)
  }

  override fun goBackToPreviousScreen() {
    router.pop()
  }

  override fun navigateToTeleconsultSuccessScreen() {
    router.push(TeleConsultSuccessScreen.Key(
        patientUuid = screenKey.patientUuid,
        teleconsultRecordId = screenKey.teleconsultRecordId
    ))
  }

  override fun showTeleconsultNotRecordedWarning() {
    TeleconsultNotRecordedDialog.show(activity.supportFragmentManager)
  }

  override fun hideProgress() {
    isDoneInProgress = false
  }

  override fun showProgress() {
    isDoneInProgress = true
  }

  private fun onDoneClicked() {
    val teleconsultationType = selectedTeleconsultationType ?: return

    composeUiEvents.onNext(DoneClicked(
        teleconsultationType = teleconsultationType,
        patientTookMedicines = answerForBoolean(patientTookMedicines),
        patientConsented = answerForBoolean(patientConsented)
    ))
  }

  override fun onBackPressed(): Boolean {
    hardwareBackClicks.onNext(BackClicked)
    return true
  }

  private fun answerForBoolean(value: Boolean): Answer {
    return if (value)
      Yes
    else
      No
  }

  private fun booleanForAnswer(answer: Answer): Boolean {
    return when (answer) {
      Yes -> true
      No,
      is Answer.Unknown -> false
    }
  }

  interface Injector {
    fun inject(target: TeleconsultRecordScreen)
  }
}
