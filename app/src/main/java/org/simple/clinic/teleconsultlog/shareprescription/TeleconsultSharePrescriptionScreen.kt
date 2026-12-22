package org.simple.clinic.teleconsultlog.shareprescription

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.activity.permissions.RequestPermissions
import org.simple.clinic.activity.permissions.RuntimePermissions
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenTeleconsultSharePrescriptionBinding
import org.simple.clinic.di.injector
import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.home.HomeScreenKey
import org.simple.clinic.mobius.ViewRenderer
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenResultBus
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.patient.PatientProfile
import org.simple.clinic.patient.displayLetterRes
import org.simple.clinic.teleconsultlog.prescription.medicines.TeleconsultMedicinesConfig
import org.simple.clinic.teleconsultlog.shareprescription.compose.TeleconsultSharePrescriptionScreenView
import org.simple.clinic.util.UserClock
import org.simple.clinic.widgets.UiEvent
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

class TeleconsultSharePrescriptionScreen :
    BaseScreen<
        TeleconsultSharePrescriptionScreenKey,
        ScreenTeleconsultSharePrescriptionBinding,
        TeleconsultSharePrescriptionModel,
        TeleconsultSharePrescriptionEvent,
        TeleconsultSharePrescriptionEffect,
        TeleconsultSharePrescriptionViewEffect>(),
    TeleconsultSharePrescriptionUi, TeleconsultSharePrescriptionUiActions {

  private val composeView
    get() = binding.composeView

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var screenResults: ScreenResultBus

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var effectHandler: TeleconsultSharePrescriptionEffectHandler.Factory

  @Inject
  lateinit var teleconsultMedicinesConfig: TeleconsultMedicinesConfig

  @Inject
  @Named("full_date")
  lateinit var dateFormatter: DateTimeFormatter

  @Inject
  lateinit var runtimePermissions: RuntimePermissions

  private val imageSavedMessageEvents = PublishSubject.create<UiEvent>()

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var isRecreated = false

  private var patientNameGenderAge by mutableStateOf<String?>(null)

  private var patientAddress by mutableStateOf<String?>(null)

  private var prescriptionDate by mutableStateOf<String?>(null)

  private var medicines by mutableStateOf<List<TeleconsultSharePrescriptionItem>>(emptyList())

  private var signature by mutableStateOf<Bitmap?>(null)

  private var registrationId by mutableStateOf<String?>(null)

  private var isDownloadInProgress by mutableStateOf(true)

  private var isShareInProgress by mutableStateOf(true)

  override fun defaultModel(): TeleconsultSharePrescriptionModel {
    return TeleconsultSharePrescriptionModel.create(screenKey.patientUuid, LocalDate.now(userClock))
  }

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ): ScreenTeleconsultSharePrescriptionBinding {
    return ScreenTeleconsultSharePrescriptionBinding.inflate(layoutInflater, container, false)
  }

  override fun uiRenderer(): ViewRenderer<TeleconsultSharePrescriptionModel> {
    return TeleconsultSharePrescriptionUiRenderer(this)
  }

  override fun events(): Observable<TeleconsultSharePrescriptionEvent> {
    return Observable
        .merge(
            composeUiEvents,
            imageSavedMessageEvents
        )
        .startWith(if (isRecreated) Observable.just(ScreenRecreated) else Observable.empty())
        .compose(RequestPermissions(runtimePermissions, screenResults.streamResults().ofType()))
        .compose(ReportAnalyticsEvents())
        .cast()
  }

  override fun createUpdate() = TeleconsultSharePrescriptionUpdate()

  override fun createInit() = TeleconsultSharePrescriptionInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<TeleconsultSharePrescriptionViewEffect>) = effectHandler.create(viewEffectsConsumer).build()

  override fun viewEffectHandler() = TeleconsultSharePrescriptionViewEffectHandler(this)

  override fun onAttach(context: Context) {
    context.injector<Injector>().inject(this)
    super.onAttach(context)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    isRecreated = savedInstanceState != null
    super.onViewCreated(view, savedInstanceState)

    val instructions = medicalInstructions()

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          val currentSignature = signature
          val signatureImage = remember(currentSignature) { currentSignature?.asImageBitmap() }

          TeleconsultSharePrescriptionScreenView(
              patientNameGenderAge = patientNameGenderAge,
              patientAddress = patientAddress,
              prescriptionDate = prescriptionDate,
              medicines = medicines,
              instructions = instructions,
              signature = signatureImage,
              medicalRegistrationId = registrationId,
              isDownloadInProgress = isDownloadInProgress,
              isShareInProgress = isShareInProgress,
              onBackClick = { composeUiEvents.onNext(BackClicked) },
              onDownloadClick = { bitmap -> composeUiEvents.onNext(DownloadClicked(bitmap)) },
              onShareClick = { bitmap -> composeUiEvents.onNext(ShareClicked(bitmap)) },
              onDoneClick = { composeUiEvents.onNext(DoneClicked) }
          )
        }
      }
    }
  }

  private fun medicalInstructions(): String {
    val medicalInstructions = screenKey.medicalInstructions

    return if (medicalInstructions.isNullOrBlank()) {
      requireContext().getString(R.string.screen_teleconsult_share_prescription_instructions_empty)
    } else {
      medicalInstructions
    }
  }

  override fun setSignatureBitmap(bitmap: Bitmap) {
    signature = bitmap
  }

  override fun setMedicalRegistrationId(medicalRegistrationId: String) {
    registrationId = medicalRegistrationId
  }

  override fun openHomeScreen() {
    router.clearHistoryAndPush(HomeScreenKey)
  }

  override fun sharePrescriptionAsImage(imageUri: Uri) {
    sharePrescription(imageUri)
  }

  override fun goToPreviousScreen() {
    router.pop()
  }

  private fun sharePrescription(imageUri: Uri) {
    val sharingIntent = Intent(Intent.ACTION_SEND)
    sharingIntent.type = "image/png"
    sharingIntent.putExtra(Intent.EXTRA_STREAM, imageUri)
    sharingIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    requireContext().startActivity(Intent.createChooser(
        sharingIntent,
        requireContext().getString(R.string.screen_teleconsult_share_prescription_image_using)
    ))
  }

  override fun renderPrescriptionDate(prescriptionDate: LocalDate) {
    // Since we need the date shown in prescription image to be english, we are using english locale here
    this.prescriptionDate = dateFormatter.withLocale(Locale.ENGLISH).format(prescriptionDate)
  }

  override fun renderPatientInformation(patientProfile: PatientProfile) {
    patientAddress = patientProfile.address.completeAddress
    val ageValue = patientProfile.patient.ageDetails.estimateAge(userClock)
    val patientGender = patientProfile.patient.gender
    patientNameGenderAge = requireContext().getString(
        R.string.screen_teleconsult_share_prescription_patient_details,
        patientProfile.patient.fullName,
        requireContext().getString(patientGender.displayLetterRes),
        ageValue.toString()
    )
  }

  override fun renderPatientMedicines(medicines: List<PrescribedDrug>) {
    this.medicines = TeleconsultSharePrescriptionItem.from(
        medicines = medicines,
        defaultDuration = teleconsultMedicinesConfig.defaultDuration,
        defaultFrequency = teleconsultMedicinesConfig.defaultFrequency
    )
  }

  override fun showImageSavedToast() {
    val message = requireContext().getString(R.string.screen_teleconsult_share_prescription_image_saved)
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    imageSavedMessageEvents.onNext(ImageSavedMessageShown)
  }

  override fun showDownloadProgress() {
    isDownloadInProgress = true
  }

  override fun hideDownloadProgress() {
    isDownloadInProgress = false
  }

  override fun showShareProgress() {
    isShareInProgress = true
  }

  override fun hideShareProgress() {
    isShareInProgress = false
  }

  interface Injector {
    fun inject(target: TeleconsultSharePrescriptionScreen)
  }
}
