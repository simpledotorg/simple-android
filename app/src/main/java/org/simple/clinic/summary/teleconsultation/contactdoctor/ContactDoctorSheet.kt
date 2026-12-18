package org.simple.clinic.summary.teleconsultation.contactdoctor

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import io.github.inflationx.viewpump.ViewPumpContextWrapper
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.ClinicApp
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.di.InjectorProviderContextWrapper
import org.simple.clinic.feature.Features
import org.simple.clinic.mobius.MobiusDelegate
import org.simple.clinic.summary.PatientTeleconsultationInfo
import org.simple.clinic.summary.teleconsultation.contactdoctor.compose.ContactDoctorSheetView
import org.simple.clinic.summary.teleconsultation.messagebuilder.LongTeleconsultMessageBuilder
import org.simple.clinic.summary.teleconsultation.messagebuilder.ShortTeleconsultMessageBuilder
import org.simple.clinic.summary.teleconsultation.sync.MedicalOfficer
import org.simple.clinic.util.messagesender.SmsMessageSender
import org.simple.clinic.util.messagesender.WhatsAppMessageSender
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.util.withLocale
import org.simple.clinic.util.wrap
import org.simple.clinic.widgets.BottomSheetActivity
import org.simple.clinic.widgets.UiEvent
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

class ContactDoctorSheet : BottomSheetActivity(), ContactDoctorUi, ContactDoctorUiActions {

  companion object {
    private const val EXTRA_PATIENT_UUID = "patientUuid"

    fun intent(context: Context, patientUuid: UUID): Intent {
      return Intent(context, ContactDoctorSheet::class.java).apply {
        putExtra(EXTRA_PATIENT_UUID, patientUuid)
      }
    }
  }

  @Inject
  lateinit var effectHandlerFactory: ContactDoctorEffectHandler.Factory

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var longTeleconsultMessageBuilder: LongTeleconsultMessageBuilder

  @Inject
  lateinit var shortTeleconsultMessageBuilder: ShortTeleconsultMessageBuilder

  @Inject
  lateinit var whatsAppMessageSender: WhatsAppMessageSender

  @Inject
  lateinit var smsMessageSender: SmsMessageSender

  @Inject
  lateinit var features: Features

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var doctors by mutableStateOf(emptyList<DoctorListItem>())

  private val events by unsafeLazy {
    composeUiEvents
        .compose(ReportAnalyticsEvents())
  }

  private val delegate by unsafeLazy {
    val uiRenderer = ContactDoctorUiRenderer(this)
    val patientUuid = intent.getSerializableExtra(EXTRA_PATIENT_UUID) as UUID

    MobiusDelegate.forActivity(
        events = events.ofType(),
        defaultModel = ContactDoctorModel.create(patientUuid),
        init = ContactDoctorInit(),
        update = ContactDoctorUpdate(),
        effectHandler = effectHandlerFactory.create(this).build(),
        modelUpdateListener = uiRenderer::render
    )
  }

  private lateinit var component: ContactDoctorComponent

  override fun onStart() {
    super.onStart()
    delegate.start()
  }

  override fun onStop() {
    delegate.stop()
    super.onStop()
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    delegate.onSaveInstanceState(outState)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val composeView = ComposeView(this).apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          ContactDoctorSheetView(
              doctors = doctors,
              onWhatsAppClick = { doctor ->
                composeUiEvents.onNext(WhatsAppButtonClicked(doctor.doctorId, doctor.number))
              },
              onSmsClick = { doctor ->
                composeUiEvents.onNext(SmsButtonClicked(doctor.doctorId, doctor.number))
              }
          )
        }
      }
    }
    setContentView(composeView)
    delegate.onRestoreInstanceState(savedInstanceState)
  }

  override fun showMedicalOfficers(medicalOfficers: List<MedicalOfficer>) {
    doctors = DoctorListItem.from(medicalOfficers)
  }

  override fun sendTeleconsultMessage(
      teleconsultInfo: PatientTeleconsultationInfo,
      messageTarget: MessageTarget
  ) {
    when (messageTarget) {
      MessageTarget.WHATSAPP -> sendWhatsAppMessage(teleconsultInfo)
      MessageTarget.SMS -> sendSmsMessage(teleconsultInfo)
    }
  }

  private fun sendWhatsAppMessage(teleconsultInfo: PatientTeleconsultationInfo) {
    val message = longTeleconsultMessageBuilder.message(teleconsultInfo)
    whatsAppMessageSender.send(teleconsultInfo.doctorPhoneNumber!!, message)
  }

  private fun sendSmsMessage(teleconsultInfo: PatientTeleconsultationInfo) {
    val message = shortTeleconsultMessageBuilder.message(teleconsultInfo)
    smsMessageSender.send(teleconsultInfo.doctorPhoneNumber!!, message)
  }

  override fun attachBaseContext(baseContext: Context) {
    setupDiGraph()

    val wrappedContext = baseContext
        .wrap { InjectorProviderContextWrapper.wrap(it, component) }
        .wrap { ViewPumpContextWrapper.wrap(it) }

    super.attachBaseContext(wrappedContext)
    applyOverrideConfiguration(Configuration())
  }

  override fun applyOverrideConfiguration(overrideConfiguration: Configuration) {
    super.applyOverrideConfiguration(overrideConfiguration.withLocale(locale, features))
  }

  private fun setupDiGraph() {
    component = ClinicApp.appComponent
        .contactDoctorComponent()
        .create(activity = this)

    component.inject(this)
  }
}
