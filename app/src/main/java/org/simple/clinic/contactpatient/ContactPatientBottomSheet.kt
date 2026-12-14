package org.simple.clinic.contactpatient

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import io.reactivex.subjects.Subject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.activity.permissions.ActivityPermissionResult
import org.simple.clinic.activity.permissions.RequestPermissions
import org.simple.clinic.activity.permissions.RuntimePermissions
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.contactpatient.compose.CallPatientViewState
import org.simple.clinic.contactpatient.compose.CallResultOutcomeType
import org.simple.clinic.contactpatient.compose.ContactPatientSheetContent
import org.simple.clinic.contactpatient.compose.SetAppointmentReminderViewState
import org.simple.clinic.databinding.SheetContactPatientBinding
import org.simple.clinic.datepicker.DatePickerKeyFactory
import org.simple.clinic.datepicker.DatePickerResult
import org.simple.clinic.datepicker.SelectedDate
import org.simple.clinic.di.injector
import org.simple.clinic.feature.Feature.SecureCalling
import org.simple.clinic.feature.Features
import org.simple.clinic.medicalhistory.Answer
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseBottomSheet
import org.simple.clinic.overdue.Appointment
import org.simple.clinic.overdue.AppointmentConfig
import org.simple.clinic.overdue.TimeToAppointment
import org.simple.clinic.patient.displayLetterRes
import org.simple.clinic.phone.Dialer
import org.simple.clinic.phone.PhoneCaller
import org.simple.clinic.phone.PhoneNumberMaskerConfig
import org.simple.clinic.removeoverdueappointment.RemoveOverdueAppointmentScreen
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.onBackPressed
import org.simple.clinic.util.setFragmentResultListener
import org.simple.clinic.util.toLocalDateAtZone
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.util.valueOrEmpty
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

class ContactPatientBottomSheet : BaseBottomSheet<
    ContactPatientBottomSheet.Key,
    SheetContactPatientBinding,
    ContactPatientModel,
    ContactPatientEvent,
    ContactPatientEffect,
    ContactPatientViewEffect>(), ContactPatientUi, ContactPatientUiActions {

  @Inject
  lateinit var phoneCaller: PhoneCaller

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var phoneMaskConfig: PhoneNumberMaskerConfig

  @Inject
  lateinit var effectHandlerFactory: ContactPatientEffectHandler.Factory

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var runtimePermissions: RuntimePermissions

  @Inject
  lateinit var appointmentConfig: AppointmentConfig

  @Inject
  @Named("full_date")
  lateinit var dateTimeFormatter: DateTimeFormatter

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var datePickerKeyFactory: DatePickerKeyFactory

  private val patientUuid by unsafeLazy { screenKey.patientId }

  private val permissionResults: Subject<ActivityPermissionResult> = PublishSubject.create()

  private val hotEvents: PublishSubject<ContactPatientEvent> = PublishSubject.create()

  private val composeUiEvents: PublishSubject<ContactPatientEvent> = PublishSubject.create()

  private val composeView
    get() = binding.composeView

  private var uiMode by mutableStateOf<UiMode?>(null)

  private var showProgress by mutableStateOf(false)

  private var callPatientViewState by mutableStateOf(CallPatientViewState())

  private var setAppointmentReminderViewState by mutableStateOf(SetAppointmentReminderViewState())

  override fun defaultModel() = ContactPatientModel.create(
      patientUuid = patientUuid,
      appointmentConfig = appointmentConfig,
      userClock = userClock,
      mode = UiMode.CallPatient,
      secureCallFeatureEnabled = features.isEnabled(SecureCalling) && phoneMaskConfig.proxyPhoneNumber.isNotBlank()
  )

  override fun bindView(inflater: LayoutInflater, container: ViewGroup?) =
      SheetContactPatientBinding.inflate(inflater, container, false)

  override fun uiRenderer() = ContactPatientUiRenderer(this, userClock)

  override fun events() = Observable
      .mergeArray(
          composeUiEvents,
          hotEvents
      )
      .compose(RequestPermissions<ContactPatientEvent>(runtimePermissions, permissionResults))
      .compose(ReportAnalyticsEvents())
      .cast<ContactPatientEvent>()

  override fun createUpdate() = ContactPatientUpdate(phoneMaskConfig)

  override fun createInit() = ContactPatientInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<ContactPatientViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer)
      .build()

  override fun viewEffectsHandler() = ContactPatientViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)

    context.injector<Injector>().inject(this)
  }

  override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
    return super.onCreateDialog(savedInstanceState).apply {
      onBackPressed(::backPressed)
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setFragmentResultListener(DatePickerResult, RemoveOverdueAppointmentResult) { requestKey, result ->
      if (result !is Succeeded) return@setFragmentResultListener

      when (requestKey) {
        DatePickerResult -> {
          val selectedDate = result.result as SelectedDate
          val event = ManualDateSelected(selectedDate = selectedDate.date, currentDate = LocalDate.now(userClock))
          hotEvents.onNext(event)
        }
        RemoveOverdueAppointmentResult -> {
          router.pop()
        }
      }
    }
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          ContactPatientSheetContent(
              uiMode = uiMode,
              showProgress = showProgress,
              callPatientViewState = callPatientViewState,
              setAppointmentReminderViewState = setAppointmentReminderViewState,
              onAgreedToVisitClick = { composeUiEvents.onNext(PatientAgreedToVisitClicked) },
              onRemindToCallLaterClick = { composeUiEvents.onNext(RemindToCallLaterClicked) },
              onRemoveFromOverdueListClick = { composeUiEvents.onNext(RemoveFromOverdueListClicked) },
              onNormalCallClick = { composeUiEvents.onNext(NormalCallClicked()) },
              onSecureCallClick = { composeUiEvents.onNext(SecureCallClicked()) },
              onPreviousReminderDateClick = { composeUiEvents.onNext(PreviousReminderDateClicked) },
              onNextReminderDateClick = { composeUiEvents.onNext(NextReminderDateClicked) },
              onAppointmentDateClick = { composeUiEvents.onNext(AppointmentDateClicked) },
              onSaveReminderClick = { composeUiEvents.onNext(SaveAppointmentReminderClicked) }
          )
        }
      }
    }
  }

  override fun onRequestPermissionsResult(
      requestCode: Int,
      permissions: Array<out String>,
      grantResults: IntArray
  ) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    permissionResults.onNext(ActivityPermissionResult(requestCode))
  }

  override fun renderPatientDetails(patientDetails: PatientDetails) {
    val genderLetter = getString(patientDetails.gender.displayLetterRes)

    callPatientViewState = callPatientViewState.copy(
        name = getString(R.string.contactpatient_patientdetails, patientDetails.name, genderLetter, patientDetails.age.toString()),
        phoneNumber = patientDetails.phoneNumber.valueOrEmpty(),
        address = patientDetails.patientAddress,
        diagnosis = diagnosisText(patientDetails.diagnosedWithDiabetes, patientDetails.diagnosedWithHypertension),
        registeredFacility = patientDetails.registeredFacility,
        lastVisited = patientDetails.lastVisited?.let { dateTimeFormatter.format(it.toLocalDateAtZone(userClock.zone)) }
    )
  }

  override fun showSecureCallUi() {
    callPatientViewState = callPatientViewState.copy(secureCallingSectionVisible = true)
  }

  override fun hideSecureCallUi() {
    callPatientViewState = callPatientViewState.copy(secureCallingSectionVisible = false)
  }

  override fun showNormalCallButtonText() {
    callPatientViewState = callPatientViewState.copy(normalCallButtonText = R.string.contactpatient_call_normal)
  }

  override fun showCallButtonText() {
    callPatientViewState = callPatientViewState.copy(normalCallButtonText = R.string.contactpatient_call)
  }

  override fun showPatientWithNoPhoneNumberUi() {
    callPatientViewState = callPatientViewState.copy(showPatientWithNoPhoneNumberLayout = true)
  }

  override fun hidePatientWithNoPhoneNumberUi() {
    callPatientViewState = callPatientViewState.copy(showPatientWithNoPhoneNumberLayout = false)
  }

  override fun showPatientWithPhoneNumberUi() {
    callPatientViewState = callPatientViewState.copy(showPatientWithPhoneNumberLayout = true)
  }

  override fun hidePatientWithPhoneNumberUi() {
    callPatientViewState = callPatientViewState.copy(showPatientWithPhoneNumberLayout = false)
  }

  override fun setResultOfCallLabelText() {
    callPatientViewState = callPatientViewState.copy(resultOfCallLabel = R.string.contactpatient_result_of_call)
  }

  override fun setResultLabelText() {
    callPatientViewState = callPatientViewState.copy(resultOfCallLabel = R.string.contactpatient_result)
  }

  override fun setRegisterAtLabelText() {
    callPatientViewState = callPatientViewState.copy(registeredFacilityLabel = R.string.contactpatient_patient_registered_at)
  }

  override fun setTransferredFromLabelText() {
    callPatientViewState = callPatientViewState.copy(registeredFacilityLabel = R.string.contactpatient_patient_transfer_from)
  }

  override fun directlyCallPatient(patientPhoneNumber: String, dialer: Dialer) {
    phoneCaller.normalCall(patientPhoneNumber, dialer)
  }

  override fun maskedCallPatient(patientPhoneNumber: String, proxyNumber: String, dialer: Dialer) {
    phoneCaller.secureCall(
        visibleNumber = proxyNumber,
        hiddenNumber = patientPhoneNumber,
        dialer = dialer
    )
  }

  override fun closeSheet() {
    router.pop()
  }

  override fun renderSelectedAppointmentDate(
      selectedAppointmentReminderPeriod: TimeToAppointment,
      selectedDate: LocalDate
  ) {
    setAppointmentReminderViewState = setAppointmentReminderViewState.copy(
        selectedAppointmentRelativeDate = displayTextForReminderPeriod(selectedAppointmentReminderPeriod),
        selectedAppointmentActualDate = dateTimeFormatter.format(selectedDate)
    )
  }

  override fun showManualDatePicker(
      preselectedDate: LocalDate,
      dateBounds: ClosedRange<LocalDate>
  ) {
    val key = datePickerKeyFactory.key(
        preselectedDate = preselectedDate,
        allowedDateRange = dateBounds
    )

    router.pushExpectingResult(DatePickerResult, key)
  }

  override fun disablePreviousReminderDateStepper() {
    setAppointmentReminderViewState = setAppointmentReminderViewState.copy(previousDateStepperEnabled = false)
  }

  override fun enablePreviousReminderDateStepper() {
    setAppointmentReminderViewState = setAppointmentReminderViewState.copy(previousDateStepperEnabled = true)
  }

  override fun disableNextReminderDateStepper() {
    setAppointmentReminderViewState = setAppointmentReminderViewState.copy(nextDateStepperEnabled = false)
  }

  override fun enableNextReminderDateStepper() {
    setAppointmentReminderViewState = setAppointmentReminderViewState.copy(nextDateStepperEnabled = true)
  }

  override fun showCallResult() {
    callPatientViewState = callPatientViewState.copy(callResultOutcomeVisible = true)
  }

  override fun hideCallResult() {
    callPatientViewState = callPatientViewState.copy(callResultOutcomeVisible = false)
  }

  override fun setupAgreedToVisitCallResultOutcome() {
    callPatientViewState = callPatientViewState.copy(
        callResultOutcomeText = getString(R.string.call_result_outcome_agreed_to_visit),
        callResultOutcomeType = CallResultOutcomeType.AgreedToVisit
    )
  }

  override fun setupRemindToCallLaterCallResultOutcome(appointmentReminderDate: LocalDate) {
    val formattedDate = dateTimeFormatter.format(appointmentReminderDate)
    callPatientViewState = callPatientViewState.copy(
        callResultOutcomeText = getString(R.string.call_result_outcome_remind_to_call_later, formattedDate),
        callResultOutcomeType = CallResultOutcomeType.RemindToCallLater
    )
  }

  override fun setupRemovedFromListCallResultOutcome(removeReasonStringRes: Int) {
    val removeReason = getString(removeReasonStringRes)
    callPatientViewState = callPatientViewState.copy(
        callResultOutcomeText = getString(R.string.call_result_outcome_removed, removeReason),
        callResultOutcomeType = CallResultOutcomeType.RemovedFromList
    )
  }

  override fun setCallResultUpdatedAtDate(callResultUpdatedAt: LocalDate) {
    val formattedDate = dateTimeFormatter.format(callResultUpdatedAt)
    callPatientViewState = callPatientViewState.copy(
        callResultLastUpdatedDate = getString(R.string.call_result_outcome_saved_at, formattedDate)
    )
  }

  override fun switchToCallPatientView() {
    uiMode = UiMode.CallPatient
  }

  override fun switchToSetAppointmentReminderView() {
    uiMode = UiMode.SetAppointmentReminder
  }

  override fun openRemoveOverdueAppointmentScreen(appointment: Appointment) {
    router.pushExpectingResult(
        RemoveOverdueAppointmentResult,
        RemoveOverdueAppointmentScreen.Key(appointment)
    )
  }

  override fun showPatientWithPhoneNumberCallResults() {
    renderPatientWithPhoneNumberResults(true)
  }

  override fun hidePatientWithPhoneNumberCallResults() {
    renderPatientWithPhoneNumberResults(false)
  }

  override fun showProgress() {
    showProgress = true
  }

  override fun hideProgress() {
    showProgress = false
  }

  override fun showPatientWithNoPhoneNumberResults() {
    callPatientViewState = callPatientViewState.copy(
        resultOfCallLabelVisible = true,
        agreedToVisitVisible = true,
        remindToCallLaterVisible = false,
        callResultsSeparatorVisible = false,
        removeFromOverdueListVisible = true
    )
  }

  override fun showDeadPatientStatus() {
    callPatientViewState = callPatientViewState.copy(showPatientDiedStatus = true)
  }

  override fun hideDeadPatientStatus() {
    callPatientViewState = callPatientViewState.copy(showPatientDiedStatus = false)
  }

  private fun renderPatientWithPhoneNumberResults(isVisible: Boolean) {
    callPatientViewState = callPatientViewState.copy(
        resultOfCallLabelVisible = isVisible,
        agreedToVisitVisible = isVisible,
        remindToCallLaterVisible = isVisible,
        callResultsSeparatorVisible = isVisible,
        removeFromOverdueListVisible = isVisible
    )
  }

  private fun diagnosisText(
      diagnosedWithDiabetes: Answer?,
      diagnosedWithHypertension: Answer?
  ): String {
    return listOf(
        diagnosedWithDiabetes to getString(R.string.contactpatient_diagnosis_diabetes),
        diagnosedWithHypertension to getString(R.string.contactpatient_diagnosis_hypertension)
    )
        .filter { (answer, _) -> answer is Answer.Yes }
        .map { (_, diagnosisTitle) -> diagnosisTitle }
        .ifEmpty { listOf(getString(R.string.contactpatient_diagnosis_none)) }
        .joinToString()
  }

  private fun displayTextForReminderPeriod(timeToAppointment: TimeToAppointment): String {
    val quantityStringResourceId = when (timeToAppointment) {
      is TimeToAppointment.Days -> R.plurals.contactpatient_days
      is TimeToAppointment.Weeks -> R.plurals.contactpatient_weeks
      is TimeToAppointment.Months -> R.plurals.contactpatient_months
    }

    return resources.getQuantityString(quantityStringResourceId, timeToAppointment.value, "${timeToAppointment.value}")
  }

  private fun backPressed() {
    hotEvents.onNext(BackClicked)
  }

  @Parcelize
  data class Key(val patientId: UUID) : ScreenKey() {

    override val analyticsName = "Contact Patient Bottom Sheet"

    override val type = ScreenType.Modal

    override fun instantiateFragment() = ContactPatientBottomSheet()
  }

  @Parcelize
  object RemoveOverdueAppointmentResult : Parcelable

  interface Injector {
    fun inject(target: ContactPatientBottomSheet)
  }
}
