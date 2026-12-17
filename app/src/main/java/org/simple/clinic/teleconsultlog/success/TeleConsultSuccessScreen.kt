package org.simple.clinic.teleconsultlog.success

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenTeleconsultSuccessBinding
import org.simple.clinic.di.injector
import org.simple.clinic.home.HomeScreenKey
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.Patient
import org.simple.clinic.patient.displayLetterRes
import org.simple.clinic.teleconsultlog.prescription.TeleconsultPrescriptionScreen
import org.simple.clinic.teleconsultlog.success.compose.TeleConsultSuccessScreenView
import org.simple.clinic.util.UserClock
import java.util.UUID
import javax.inject.Inject

class TeleConsultSuccessScreen : BaseScreen<
    TeleConsultSuccessScreen.Key,
    ScreenTeleconsultSuccessBinding,
    TeleConsultSuccessModel,
    TeleConsultSuccessEvent,
    TeleConsultSuccessEffect,
    TeleConsultSuccessViewEffect>(), TeleConsultSuccessScreenUiActions, TeleConsultSuccessUi {

  private val composeView
    get() = binding.composeView

  private val composeUiEvents = PublishSubject.create<TeleConsultSuccessEvent>()

  private var title by mutableStateOf("")

  @Inject
  lateinit var effectHandler: TeleConsultSuccessEffectHandler.Factory

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var userClock: UserClock

  override fun defaultModel() = TeleConsultSuccessModel.create(screenKey.patientUuid, screenKey.teleconsultRecordId)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenTeleconsultSuccessBinding.inflate(layoutInflater, container, false)

  override fun createEffectHandler(viewEffectsConsumer: Consumer<TeleConsultSuccessViewEffect>) =
      effectHandler.create(viewEffectsConsumer).build()

  override fun viewEffectHandler() = TeleConsultSuccessViewEffectHandler(this)

  override fun createUpdate() = TeleConsultSuccessUpdate()

  override fun createInit() = TeleConsultSuccessInit()

  override fun events(): Observable<TeleConsultSuccessEvent> = composeUiEvents

  override fun uiRenderer() = TeleConsultSuccessUiRenderer(this)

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
          TeleConsultSuccessScreenView(
              title = title,
              onBackClick = { router.pop() },
              onYesClick = { composeUiEvents.onNext(YesPrescriptionClicked) },
              onNoClick = { composeUiEvents.onNext(NoPrescriptionClicked) }
          )
        }
      }
    }
  }

  override fun goToHomeScreen() {
    router.clearHistoryAndPush(HomeScreenKey)
  }

  override fun goToPrescriptionScreen(patientUuid: UUID, teleconsultRecordId: UUID) {
    router.push(TeleconsultPrescriptionScreen.Key(patientUuid = patientUuid, teleconsultRecordId = teleconsultRecordId))
  }

  override fun showPatientInfo(patient: Patient) {
    val ageValue = patient.ageDetails.estimateAge(userClock)
    val genderInitial: Gender = patient.gender
    title = resources.getString(
        R.string.screen_teleconsult_success_patient_information,
        patient.fullName,
        resources.getString(genderInitial.displayLetterRes),
        ageValue.toString())
  }

  interface Injector {
    fun inject(target: TeleConsultSuccessScreen)
  }

  @Parcelize
  data class Key(
      val patientUuid: UUID,
      val teleconsultRecordId: UUID,
      override val analyticsName: String = "TeleConsultation Success"
  ) : ScreenKey() {
    override fun instantiateFragment(): Fragment = TeleConsultSuccessScreen()
  }
}
