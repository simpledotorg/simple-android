package org.simple.clinic.summary

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.f2prateek.rx.preferences2.Preference
import com.spotify.mobius.Init
import com.spotify.mobius.Update
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.ObservableTransformer
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.cast
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.appconfig.Country
import org.simple.clinic.bloodsugar.BloodSugarMeasurementType
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet
import org.simple.clinic.bloodsugar.history.BloodSugarHistoryScreen
import org.simple.clinic.bloodsugar.selection.type.BloodSugarTypePickerSheet
import org.simple.clinic.bp.entry.BloodPressureEntrySheet
import org.simple.clinic.bp.history.BloodPressureHistoryScreen
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.contactpatient.ContactPatientBottomSheet
import org.simple.clinic.cvdrisk.StatinInfo
import org.simple.clinic.databinding.ScreenPatientSummaryBinding
import org.simple.clinic.di.injector
import org.simple.clinic.drugs.selection.PrescribedDrugsScreenKey
import org.simple.clinic.editpatient.EditPatientScreen
import org.simple.clinic.facility.Facility
import org.simple.clinic.facility.alertchange.AlertFacilityChangeSheet
import org.simple.clinic.facility.alertchange.Continuation.ContinueToActivity
import org.simple.clinic.facility.alertchange.Continuation.ContinueToScreen
import org.simple.clinic.facility.alertchange.Continuation.ContinueToScreenExpectingResult
import org.simple.clinic.feature.Feature
import org.simple.clinic.feature.Features
import org.simple.clinic.home.HomeScreenKey
import org.simple.clinic.medicalhistory.Answer
import org.simple.clinic.medicalhistory.SelectDiagnosisOrReferralRequiredErrorDialog
import org.simple.clinic.medicalhistory.SelectDiagnosisRequiredErrorDialog
import org.simple.clinic.medicalhistory.SelectHypertensionDiagnosisOrReferralRequiredErrorDialog
import org.simple.clinic.medicalhistory.SelectHypertensionDiagnosisRequiredErrorDialog
import org.simple.clinic.medicalhistory.ui.BMIContainer
import org.simple.clinic.mobius.DeferredEventSource
import org.simple.clinic.mobius.ViewRenderer
import org.simple.clinic.navigation.v2.ActivityResult
import org.simple.clinic.navigation.v2.HandlesBack
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenResultBus
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.patientattribute.BMIReading
import org.simple.clinic.patientattribute.entry.BMIEntrySheet
import org.simple.clinic.reassignpatient.ReassignPatientSheet
import org.simple.clinic.reassignpatient.ReassignPatientSheetOpenedFrom
import org.simple.clinic.remoteconfig.ConfigReader
import org.simple.clinic.scheduleappointment.ScheduleAppointmentSheet
import org.simple.clinic.scheduleappointment.facilityselection.FacilitySelectionScreen
import org.simple.clinic.summary.addcholesterol.CholesterolEntrySheet
import org.simple.clinic.summary.addphone.AddPhoneNumberDialog
import org.simple.clinic.summary.assignedfacility.AssignedFacilityEffectHandler
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewConfig
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewEffectHandler
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewEvent
import org.simple.clinic.summary.bloodpressures.BloodPressureSummaryViewUiActions
import org.simple.clinic.summary.bloodpressures.compose.BloodPressureSummaryCard
import org.simple.clinic.summary.bloodpressures.compose.BloodPressureSummaryState
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryConfig
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryViewEffectHandler
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryViewEvent
import org.simple.clinic.summary.bloodsugar.compose.BloodSugarSummaryCard
import org.simple.clinic.summary.bloodsugar.compose.BloodSugarSummaryState
import org.simple.clinic.summary.bloodsugar.UiActions as BloodSugarSummaryUiActions
import org.simple.clinic.summary.assignedfacility.AssignedFacilityEvent
import org.simple.clinic.summary.assignedfacility.AssignedFacilitySelected
import org.simple.clinic.summary.assignedfacility.compose.AssignedFacilityCard
import org.simple.clinic.summary.clinicaldecisionsupport.ui.ClinicalDecisionHighBpAlert
import org.simple.clinic.summary.compose.PatientSummaryScreenView
import org.simple.clinic.summary.compose.StatinNudge
import org.simple.clinic.summary.linkId.LinkIdWithPatientSheet.LinkIdWithPatientSheetKey
import org.simple.clinic.summary.medicalhistory.MedicalHistorySummaryEffectHandler
import org.simple.clinic.summary.medicalhistory.MedicalHistorySummaryEvent
import org.simple.clinic.summary.medicalhistory.compose.MedicalHistorySummaryCard
import org.simple.clinic.summary.nextappointment.NextAppointmentEffectHandler
import org.simple.clinic.summary.nextappointment.NextAppointmentEvent
import org.simple.clinic.summary.nextappointment.NextAppointmentUiActions
import org.simple.clinic.summary.nextappointment.RefreshAppointment
import org.simple.clinic.summary.nextappointment.compose.NextAppointmentCard
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryEffectHandler
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryEvent
import org.simple.clinic.summary.prescribeddrugs.DrugSummaryUiActions
import org.simple.clinic.summary.prescribeddrugs.compose.DrugSummaryCard
import org.simple.clinic.summary.teleconsultation.contactdoctor.ContactDoctorSheet
import org.simple.clinic.summary.ui.CVDRiskInfo
import org.simple.clinic.summary.ui.CVDRiskView
import org.simple.clinic.summary.ui.PatientSummaryToolbar
import org.simple.clinic.summary.updatephone.UpdatePhoneNumberDialog
import org.simple.clinic.teleconsultlog.teleconsultrecord.screen.TeleconsultRecordScreenKey
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.extractSuccessful
import org.simple.clinic.util.messagesender.WhatsAppMessageSender
import org.simple.clinic.util.setFragmentResultListener
import org.simple.clinic.util.toLocalDateAtZone
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.widgets.UiEvent
import org.simple.clinic.widgets.compose.PatientStatusView
import org.simple.clinic.widgets.hideKeyboard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Named
import kotlin.math.roundToInt

class PatientSummaryScreen :
    BaseScreen<
        PatientSummaryScreenKey,
        ScreenPatientSummaryBinding,
        PatientSummaryModel,
        PatientSummaryEvent,
        PatientSummaryEffect,
        PatientSummaryViewEffect>(),
    PatientSummaryScreenUi,
    PatientSummaryUiActions,
    HandlesBack {

  private val composeView
    get() = binding.composeView

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var userClock: UserClock

  @Inject
  @Named("full_date")
  lateinit var dateFormatter: DateTimeFormatter

  @Inject
  lateinit var effectHandlerFactory: PatientSummaryEffectHandler.Factory

  @Inject
  lateinit var whatsAppMessageSender: WhatsAppMessageSender

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var configReader: ConfigReader

  @Inject
  lateinit var country: Country

  @Inject
  lateinit var assignedFacilityEffectHandlerFactory: AssignedFacilityEffectHandler.Factory

  @Inject
  lateinit var nextAppointmentEffectHandlerFactory: NextAppointmentEffectHandler.Factory

  @Inject
  lateinit var drugSummaryEffectHandlerFactory: DrugSummaryEffectHandler.Factory

  @Inject
  lateinit var medicalHistorySummaryEffectHandler: MedicalHistorySummaryEffectHandler

  @Inject
  lateinit var bloodPressureSummaryEffectHandlerFactory: BloodPressureSummaryViewEffectHandler.Factory

  @Inject
  lateinit var bloodPressureSummaryConfig: BloodPressureSummaryViewConfig

  @Inject
  lateinit var patientSummaryConfig: PatientSummaryConfig

  @Inject
  lateinit var screenResults: ScreenResultBus

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  @Named("time_for_measurement_history")
  lateinit var measurementTimeFormatter: DateTimeFormatter

  @Inject
  lateinit var bloodSugarSummaryEffectHandlerFactory: BloodSugarSummaryViewEffectHandler.Factory

  @Inject
  lateinit var bloodSugarSummaryConfig: BloodSugarSummaryConfig

  @Inject
  lateinit var bloodSugarUnitPreference: Preference<BloodSugarUnitPreference>

  private val assignedFacilityEvents = PublishSubject.create<AssignedFacilityEvent>()
  private val nextAppointmentEvents = PublishSubject.create<NextAppointmentEvent>()
  private val drugSummaryEvents = PublishSubject.create<DrugSummaryEvent>()
  private val medicalHistorySummaryEvents = PublishSubject.create<MedicalHistorySummaryEvent>()
  private val bloodPressureSummaryEvents = PublishSubject.create<BloodPressureSummaryViewEvent>()
  private val bloodSugarSummaryEvents = PublishSubject.create<BloodSugarSummaryViewEvent>()
  private val patientSummaryModelUpdates = PublishSubject.create<PatientSummaryChildModel>()
  private val assignedFacilityModelUpdates = PublishSubject.create<PatientSummaryChildModel>()
  private val drugSummaryModelUpdates = PublishSubject.create<PatientSummaryChildModel>()
  private val medicalHistorySummaryModelUpdates = PublishSubject.create<PatientSummaryChildModel>()
  private val bloodPressureSummaryModelUpdates = PublishSubject.create<PatientSummaryChildModel>()
  private val bloodSugarSummaryModelUpdates = PublishSubject.create<PatientSummaryChildModel>()

  private val nextAppointmentCurrentDate by unsafeLazy {
    LocalDate.now(userClock)
  }

  private val bloodSugarSummaryState by unsafeLazy {
    BloodSugarSummaryState(
        bloodSugarSummaryConfig = bloodSugarSummaryConfig,
        utcClock = utcClock,
        userClock = userClock,
        dateFormatter = dateFormatter,
        timeFormatter = measurementTimeFormatter,
        features = features,
        bloodSugarUnitPreference = bloodSugarUnitPreference
    )
  }

  private val bloodSugarSummaryUiActions = object : BloodSugarSummaryUiActions {
    override fun showBloodSugarTypeSelector(currentFacility: Facility) {
      val intent = BloodSugarTypePickerSheet.intent(requireContext())
      router.push(AlertFacilityChangeSheet.Key(
          currentFacilityName = currentFacility.name,
          continuation = ContinueToActivity(intent, TYPE_PICKER_SHEET)
      ))
    }

    override fun showBloodSugarHistoryScreen(patientUuid: UUID) {
      router.push(BloodSugarHistoryScreen.Key(patientUuid))
    }

    override fun openBloodSugarUpdateSheet(
        bloodSugarMeasurementUuid: UUID,
        measurementType: BloodSugarMeasurementType
    ) {
      router.push(BloodSugarEntrySheet.Key.forUpdateBloodSugar(
          bloodSugarMeasurementUuid = bloodSugarMeasurementUuid,
          measurementType = measurementType
      ))
    }
  }

  private val bloodPressureSummaryState by unsafeLazy {
    BloodPressureSummaryState(
        bpEditableDuration = patientSummaryConfig.bpEditableDuration,
        utcClock = utcClock,
        userClock = userClock,
        dateFormatter = dateFormatter,
        timeFormatter = measurementTimeFormatter,
        country = country
    )
  }

  private val bloodPressureSummaryUiActions = object : BloodPressureSummaryViewUiActions {
    override fun openBloodPressureEntrySheet(patientUuid: UUID, currentFacility: Facility) {
      val bpEntrySheetIntent = BloodPressureEntrySheet.intentForNewBp(requireContext(), patientUuid)
      router.push(AlertFacilityChangeSheet.Key(
          currentFacilityName = currentFacility.name,
          continuation = ContinueToActivity(bpEntrySheetIntent, SUMMARY_REQCODE_BP_ENTRY)
      ))
    }

    override fun openBloodPressureUpdateSheet(bpUuid: UUID) {
      val intent = BloodPressureEntrySheet.intentForUpdateBp(requireContext(), bpUuid)
      activity.startActivity(intent)
    }

    override fun showBloodPressureHistoryScreen(patientUuid: UUID) {
      router.push(BloodPressureHistoryScreen.Key(patientUuid))
    }
  }

  private val drugSummaryUiActions = object : DrugSummaryUiActions {
    override fun showUpdatePrescribedDrugsScreen(patientUuid: UUID, currentFacility: Facility) {
      router.push(AlertFacilityChangeSheet.Key(
          currentFacilityName = currentFacility.name,
          continuation = ContinueToScreen(PrescribedDrugsScreenKey(patientUuid))
      ))
    }
  }

  private val nextAppointmentUiActions = object : NextAppointmentUiActions {
    override fun openScheduleAppointmentSheet(patientUUID: UUID) {
      router.push(ScheduleAppointmentSheet.Key(
          patientId = patientUUID,
          sheetOpenedFrom = AppointmentSheetOpenedFrom.DONE_CLICK
      ))
    }
  }

  private val hotEvents = PublishSubject.create<PatientSummaryEvent>()
  private val hardwareBackClicks = PublishSubject.create<Unit>()
  private val subscriptions = CompositeDisposable()

  private val additionalEvents = DeferredEventSource<PatientSummaryEvent>()

  private var statinInfo by mutableStateOf(StatinInfo.default())

  private var showPatientDiedStatusView by mutableStateOf(false)

  private var showClinicalDecisionAlert by mutableStateOf(false)
  private var animateClinicalDecisionSupportAlert by mutableStateOf(false)

  private var bmiReading by mutableStateOf<BMIReading?>(null)
  private var showBMIView by mutableStateOf(false)

  private var cvdRiskInfo by mutableStateOf(CVDRiskInfo.default())

  private var isLoading by mutableStateOf(true)

  private var toolbarProfile by mutableStateOf<PatientSummaryProfile?>(null)

  private var registeredFacilityNameAndDate by mutableStateOf<String?>("")

  private var showBloodSugarSummary by mutableStateOf(false)
  private var showNextAppointment by mutableStateOf(true)
  private var showAssignedFacility by mutableStateOf(false)

  private var showDoneButtonFrame by mutableStateOf(true)
  private var showTeleconsultButton by mutableStateOf(false)
  private var showLogTeleconsultButtonFrame by mutableStateOf(false)

  private var pendingMedicalHistoryErrorDialog by mutableStateOf<(() -> Unit)?>(null)

  override fun defaultModel(): PatientSummaryModel {
    return PatientSummaryModel.from(screenKey.intention, screenKey.patientUuid)
  }

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ): ScreenPatientSummaryBinding {
    return ScreenPatientSummaryBinding.inflate(layoutInflater, container, false)
  }

  override fun uiRenderer(): ViewRenderer<PatientSummaryModel> {
    return PatientSummaryViewRenderer(
        ui = this,
        modelUpdateCallback = patientSummaryModelUpdates::onNext,
        userClock = userClock,
        cdssOverdueLimit = configReader.long("cdss_overdue_limit", 2).toInt()
    )
  }

  override fun viewEffectHandler() = PatientSummaryViewEffectHandler(this)

  override fun events(): Observable<PatientSummaryEvent> {
    return Observable
        .mergeArray(
            backClicks(),
            bloodPressureSaves(),
            hotEvents
        )
        .compose(ReportAnalyticsEvents())
        .cast()
  }

  override fun createUpdate(): Update<PatientSummaryModel, PatientSummaryEvent, PatientSummaryEffect> {
    return PatientSummaryUpdate(
        isPatientReassignmentFeatureEnabled = features.isEnabled(Feature.PatientReassignment),
        isPatientStatinNudgeV1Enabled = features.isEnabled(Feature.PatientStatinNudge),
        isNonLabBasedStatinNudgeEnabled = features.isEnabled(Feature.NonLabBasedStatinNudge),
        isLabBasedStatinNudgeEnabled = features.isEnabled(Feature.LabBasedStatinNudge),
        isCVDRiskViewEnabled = features.isEnabled(Feature.ShowCVDRisk),
    )
  }

  override fun createInit(): Init<PatientSummaryModel, PatientSummaryEffect> {
    return PatientSummaryInit()
  }

  override fun createEffectHandler(viewEffectsConsumer: Consumer<PatientSummaryViewEffect>): ObservableTransformer<PatientSummaryEffect, PatientSummaryEvent> {
    return effectHandlerFactory.create(
        viewEffectsConsumer = viewEffectsConsumer
    ).build()
  }

  override fun additionalEventSources() = listOf(
      additionalEvents
  )

  override fun onAttach(context: Context) {
    super.onAttach(context)
    requireContext().injector<Injector>().inject(this)
  }

  override fun onDestroyView() {
    super.onDestroyView()
    subscriptions.clear()
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setFragmentResultListener(
        ScreenRequest.ScheduleAppointmentSheet,
        ScreenRequest.SelectFacility,
        ScreenRequest.ReassignPatientWarningSheet,
        ScreenRequest.BMIEntrySheet,
        ScreenRequest.CholesterolEntrySheet
    ) { requestKey, result ->
      if (result is Succeeded) {
        handleScreenResult(requestKey, result)
      }
    }
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    // Not sure why but the keyboard stays visible when coming from search.
    composeView.hideKeyboard()

    isLoading = true
    subscriptions.add(setupChildViewVisibility())
    subscriptions.add(openBloodSugarEntrySheetAfterTypeIsSelected())

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          PatientSummaryContent()
        }
      }
    }
  }

  @Composable
  private fun PatientSummaryContent() {
    val scrollState = rememberScrollState()
    var medicalHistorySummaryTop by remember { mutableIntStateOf(0) }
    val medicalHistoryErrorDialog = pendingMedicalHistoryErrorDialog

    LaunchedEffect(medicalHistoryErrorDialog) {
      if (medicalHistoryErrorDialog != null) {
        try {
          try {
            scrollState.animateScrollTo(medicalHistorySummaryTop)
          } catch (e: CancellationException) {
            ensureActive()
          }
          medicalHistoryErrorDialog()
        } finally {
          if (pendingMedicalHistoryErrorDialog === medicalHistoryErrorDialog) {
            pendingMedicalHistoryErrorDialog = null
          }
        }
      }
    }

    val cardModifier = Modifier.padding(
        start = dimensionResource(R.dimen.spacing_8),
        top = dimensionResource(R.dimen.spacing_8),
        end = dimensionResource(R.dimen.spacing_8)
    )

    PatientSummaryScreenView(
        isLoading = isLoading,
        registeredFacilityNameAndDate = registeredFacilityNameAndDate,
        showDoneButtonFrame = showDoneButtonFrame,
        showTeleconsultButton = showTeleconsultButton,
        showLogTeleconsultButtonFrame = showLogTeleconsultButtonFrame,
        onDoneClick = {
          hotEvents.onNext(PatientSummaryDoneClicked(screenKey.patientUuid, screenKey.screenCreatedTimestamp))
        },
        onTeleconsultClick = { hotEvents.onNext(ContactDoctorClicked) },
        onLogTeleconsultClick = { hotEvents.onNext(LogTeleconsultClicked) },
        scrollState = scrollState,
        toolbar = {
          val profile = toolbarProfile
          if (profile != null) {
            Toolbar(profile)
          }
        }
    ) {
      ClinicalDecisionHighBpAlert(
          showAlert = showClinicalDecisionAlert,
          animateExit = animateClinicalDecisionSupportAlert,
          modifier = Modifier.padding(
              start = dimensionResource(R.dimen.spacing_8),
              end = dimensionResource(R.dimen.spacing_8),
              top = dimensionResource(R.dimen.spacing_8),
          ),
      )

      StatinNudge(
          statinInfo = statinInfo,
          modifier = Modifier.padding(
              start = dimensionResource(R.dimen.spacing_8),
              end = dimensionResource(R.dimen.spacing_8),
              top = dimensionResource(R.dimen.spacing_8),
          ),
          isNonLabBasedStatinNudgeEnabled = features.isEnabled(Feature.NonLabBasedStatinNudge),
          isLabBasedStatinNudgeEnabled = features.isEnabled(Feature.LabBasedStatinNudge),
          addTobaccoUseClicked = { additionalEvents.notify(AddTobaccoUseClicked) },
          addBMIClick = { additionalEvents.notify(AddBMIClicked) },
          addCholesterol = { additionalEvents.notify(AddCholesterolClicked) },
          useVeryHighRiskAsThreshold = country.isoCountryCode == Country.SRI_LANKA
      )

      if (showPatientDiedStatusView) {
        PatientStatusView(
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.spacing_8),
                end = dimensionResource(R.dimen.spacing_8),
                top = dimensionResource(R.dimen.spacing_8),
            ),
            text = stringResource(R.string.patient_status_died),
            icon = painterResource(R.drawable.ic_patient_dead_32dp)
        )
      }

      DrugSummaryCard(
          modifier = cardModifier,
          patientUuid = screenKey.patientUuid,
          drugDateFormatter = dateFormatter,
          userClock = userClock,
          effectHandlerFactory = drugSummaryEffectHandlerFactory,
          events = drugSummaryEvents,
          uiActions = drugSummaryUiActions,
          onModelUpdate = drugSummaryModelUpdates::onNext
      )

      BloodPressureSummaryCard(
          modifier = cardModifier,
          patientUuid = screenKey.patientUuid,
          state = bloodPressureSummaryState,
          config = bloodPressureSummaryConfig,
          effectHandlerFactory = bloodPressureSummaryEffectHandlerFactory,
          events = bloodPressureSummaryEvents,
          uiActions = bloodPressureSummaryUiActions,
          onModelUpdate = bloodPressureSummaryModelUpdates::onNext
      )

      BloodSugarSummaryCard(
          modifier = cardModifier,
          visible = showBloodSugarSummary,
          patientUuid = screenKey.patientUuid,
          state = bloodSugarSummaryState,
          config = bloodSugarSummaryConfig,
          effectHandlerFactory = bloodSugarSummaryEffectHandlerFactory,
          events = bloodSugarSummaryEvents,
          uiActions = bloodSugarSummaryUiActions,
          onModelUpdate = bloodSugarSummaryModelUpdates::onNext
      )

      NextAppointmentCard(
          modifier = cardModifier.fillMaxWidth(),
          visible = showNextAppointment,
          patientUuid = screenKey.patientUuid,
          currentDate = nextAppointmentCurrentDate,
          dateTimeFormatter = dateFormatter,
          effectHandlerFactory = nextAppointmentEffectHandlerFactory,
          events = nextAppointmentEvents,
          uiActions = nextAppointmentUiActions,
          onActionClick = { hotEvents.onNext(NextAppointmentActionClicked) }
      )

      AssignedFacilityCard(
          modifier = cardModifier.fillMaxWidth(),
          visible = showAssignedFacility,
          patientUuid = screenKey.patientUuid,
          effectHandlerFactory = assignedFacilityEffectHandlerFactory,
          events = assignedFacilityEvents,
          onModelUpdate = assignedFacilityModelUpdates::onNext,
          onChangeClick = { hotEvents.onNext(ChangeAssignedFacilityClicked) },
          onAssignedFacilityChanged = { hotEvents.onNext(AssignedFacilityChanged) }
      )

      MedicalHistorySummaryCard(
          modifier = Modifier.onGloballyPositioned { coordinates ->
            medicalHistorySummaryTop = coordinates.positionInParent().y.roundToInt()
          },
          patientUuid = screenKey.patientUuid,
          showIsSmokingQuestion = features.isEnabled(Feature.NonLabBasedStatinNudge) ||
              features.isEnabled(Feature.LabBasedStatinNudge),
          showSmokelessTobaccoQuestion = country.isoCountryCode != Country.ETHIOPIA,
          effectHandler = medicalHistorySummaryEffectHandler,
          events = medicalHistorySummaryEvents,
          onModelUpdate = medicalHistorySummaryModelUpdates::onNext
      )

      Column(
          verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_8))
      ) {
        if (showBMIView) {
          BMIContainer(
              modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_8)),
              bmiReading = bmiReading,
              onAddOrClick = {
                additionalEvents.notify(AddBMIClicked)
              }
          )
        }
        if (cvdRiskInfo.canShowCVDRisk) {
          CVDRiskView(
              modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_8)),
              cvdRiskInfo = cvdRiskInfo
          )
        }
      }
    }
  }

  @Composable
  private fun Toolbar(patientSummaryProfile: PatientSummaryProfile) {
    val patient = patientSummaryProfile.patient
    val ageValue = patient.ageDetails.estimateAge(userClock)

    PatientSummaryToolbar(
        patientName = patient.fullName,
        gender = patient.gender,
        age = ageValue,
        address = patientSummaryProfile.address.completeAddress,
        phoneNumber = patientSummaryProfile.phoneNumber,
        bpPassport = patientSummaryProfile.bpPassport,
        alternativeId = patientSummaryProfile.alternativeId,
        shrId = if (features.isEnabled(Feature.SharedHealthRecord)) patientSummaryProfile.shrId else null,
        onBack = {
          hotEvents.onNext(PatientSummaryBackClicked(screenKey.patientUuid, screenKey.screenCreatedTimestamp))
        },
        onContact = {
          hotEvents.onNext(ContactPatientClicked)
        },
        onEditPatient = {
          hotEvents.onNext(PatientSummaryEditClicked)
        }
    )
  }

  private fun handleScreenResult(requestKey: Parcelable, result: Succeeded) {
    when (requestKey) {
      is ScreenRequest.ScheduleAppointmentSheet -> {
        val sheetOpenedFrom = ScheduleAppointmentSheet.sheetOpenedFrom(result)
        additionalEvents.notify(ScheduledAppointment(sheetOpenedFrom))
      }

      is ScreenRequest.SelectFacility -> {
        val selectedFacility = (result.result as FacilitySelectionScreen.SelectedFacility).facility
        additionalEvents.notify(NewAssignedFacilitySelected(selectedFacility))
      }

      is ScreenRequest.ReassignPatientWarningSheet -> {
        val sheetClosed = (result.result as ReassignPatientSheet.SheetClosed)
        additionalEvents.notify(PatientReassignmentWarningClosed(
            patientUuid = screenKey.patientUuid,
            screenCreatedTimestamp = screenKey.screenCreatedTimestamp,
            sheetOpenedFrom = sheetClosed.sheetOpenedFrom,
            sheetClosedFrom = sheetClosed.sheetClosedFrom
        ))
      }

      is ScreenRequest.BMIEntrySheet -> {
        val bmiReading = (result.result as BMIEntrySheet.BMIAdded).bmiReading

        if (bmiReading != null) {
          additionalEvents.notify(BMIReadingAdded(
              bmiReading = bmiReading
          ))
        }
      }

      is ScreenRequest.CholesterolEntrySheet -> {
        additionalEvents.notify(CholesterolAdded)
      }
    }
  }

  @SuppressLint("CheckResult")
  private fun setupChildViewVisibility(): Disposable {
    val modelUpdates: List<Observable<PatientSummaryChildModel>> =
        listOf(
            patientSummaryModelUpdates,
            assignedFacilityModelUpdates,
            drugSummaryModelUpdates,
            medicalHistorySummaryModelUpdates,
            bloodPressureSummaryModelUpdates,
            bloodSugarSummaryModelUpdates
        )

    return Observable
        .combineLatest(modelUpdates) { models -> models.map { it as PatientSummaryChildModel } }
        .filter { models -> models.all(PatientSummaryChildModel::readyToRender) }
        .take(1)
        .subscribe {
          isLoading = false
        }
  }

  private fun openBloodSugarEntrySheetAfterTypeIsSelected(): Disposable {
    return screenResults
        .streamResults()
        .ofType<ActivityResult>()
        .filter { it.requestCode == TYPE_PICKER_SHEET && it.succeeded() && it.data != null }
        .map { it.data!! }
        .subscribe { intent ->
          router.push(BloodSugarEntrySheet.Key.forNewBloodSugar(
              patientUuid = screenKey.patientUuid,
              measurementType = BloodSugarTypePickerSheet.selectedBloodSugarType(intent)
          ))
        }
  }

  private fun createEditPatientScreenKey(
      patientSummaryProfile: PatientSummaryProfile
  ): EditPatientScreen.Key {
    return EditPatientScreen.Key(
        patientSummaryProfile.patient,
        patientSummaryProfile.address,
        patientSummaryProfile.phoneNumber,
        patientSummaryProfile.alternativeId
    )
  }

  private fun backClicks(): Observable<UiEvent> {
    return hardwareBackClicks
        .throttleFirst(500, TimeUnit.MILLISECONDS)
        .map {
          PatientSummaryBackClicked(screenKey.patientUuid, screenKey.screenCreatedTimestamp)
        }
  }

  override fun onBackPressed(): Boolean {
    hardwareBackClicks.onNext(Unit)
    return true
  }

  private fun bloodPressureSaves(): Observable<PatientSummaryBloodPressureSaved> {
    return screenResults
        .streamResults()
        .ofType<ActivityResult>()
        .extractSuccessful(SUMMARY_REQCODE_BP_ENTRY) { intent ->
          BloodPressureEntrySheet.wasBloodPressureSaved(intent)
        }
        .map { PatientSummaryBloodPressureSaved }
  }

  @SuppressLint("SetTextI18n")
  override fun populatePatientProfile(patientSummaryProfile: PatientSummaryProfile) {
    val patient = patientSummaryProfile.patient
    val ageValue = patient.ageDetails.estimateAge(userClock)

    displayRegistrationFacilityName(patientSummaryProfile)
  }

  override fun renderPatientSummaryToolbar(patientSummaryProfile: PatientSummaryProfile) {
    toolbarProfile = patientSummaryProfile
  }

  private fun displayRegistrationFacilityName(patientSummaryProfile: PatientSummaryProfile) {
    val registeredFacilityName = patientSummaryProfile.facility?.name

    if (registeredFacilityName != null) {
      val recordedAt = patientSummaryProfile.patient.recordedAt
      val recordedDate = dateFormatter.format(recordedAt.toLocalDateAtZone(userClock.zone))
      val facilityNameAndDate = requireContext().getString(R.string.patientsummary_registered_facility, recordedDate, registeredFacilityName)

      registeredFacilityNameAndDate = facilityNameAndDate
    } else {
      registeredFacilityNameAndDate = null
    }
  }

  override fun showScheduleAppointmentSheet(
      patientUuid: UUID,
      sheetOpenedFrom: AppointmentSheetOpenedFrom,
      currentFacility: Facility
  ) {
    router.push(AlertFacilityChangeSheet.Key(
        currentFacilityName = currentFacility.name,
        continuation = ContinueToScreenExpectingResult(
            requestType = ScreenRequest.ScheduleAppointmentSheet,
            screenKey = ScheduleAppointmentSheet.Key(patientUuid, sheetOpenedFrom)
        )
    ))
  }

  override fun goToPreviousScreen() {
    router.pop()
  }

  override fun goToHomeScreen() {
    router.clearHistoryAndPush(HomeScreenKey)
  }

  override fun showUpdatePhoneDialog(patientUuid: UUID) {
    router.push(UpdatePhoneNumberDialog.Key(patientUuid))
  }

  override fun showAddPhoneDialog(patientUuid: UUID) {
    router.push(AddPhoneNumberDialog.Key(patientUuid))
  }

  override fun showLinkIdWithPatientView(patientUuid: UUID, identifier: Identifier) {
    router.push(LinkIdWithPatientSheetKey(patientUuid = patientUuid,
        identifier = identifier,
        openedFrom = screenKey))
  }

  override fun showDiabetesView() {
    showBloodSugarSummary = true
  }

  override fun hideDiabetesView() {
    showBloodSugarSummary = false
  }

  override fun showEditPatientScreen(
      patientSummaryProfile: PatientSummaryProfile,
      currentFacility: Facility
  ) {

    router.push(AlertFacilityChangeSheet.Key(
        currentFacilityName = currentFacility.name,
        continuation = ContinueToScreen(createEditPatientScreenKey(patientSummaryProfile))
    ))
  }

  override fun showDiagnosisRequiredError() {
    pendingMedicalHistoryErrorDialog = {
      SelectDiagnosisRequiredErrorDialog.show(activity.supportFragmentManager)
    }
  }

  override fun showDiagnosisOrReferralRequiredError() {
    pendingMedicalHistoryErrorDialog = {
      SelectDiagnosisOrReferralRequiredErrorDialog.show(activity.supportFragmentManager)
    }
  }

  override fun showHypertensionDiagnosisRequiredError() {
    pendingMedicalHistoryErrorDialog = {
      SelectHypertensionDiagnosisRequiredErrorDialog.show(activity.supportFragmentManager)
    }
  }

  override fun showHypertensionDiagnosisOrReferralRequiredError() {
    pendingMedicalHistoryErrorDialog = {
      SelectHypertensionDiagnosisOrReferralRequiredErrorDialog.show(activity.supportFragmentManager)
    }
  }

  override fun openPatientContactSheet(patientUuid: UUID) {
    router.push(ContactPatientBottomSheet.Key(patientUuid))
  }

  override fun openContactDoctorSheet(patientUuid: UUID) {
    val intent = ContactDoctorSheet.intent(requireContext(), patientUuid)
    requireContext().startActivity(intent)
  }

  override fun showTeleconsultButton() {
    showTeleconsultButton = true
  }

  override fun hideTeleconsultButton() {
    showTeleconsultButton = false
  }

  override fun showAssignedFacilityView() {
    showAssignedFacility = true
  }

  override fun hideAssignedFacilityView() {
    showAssignedFacility = false
  }

  override fun hideDoneButton() {
    showDoneButtonFrame = false
  }

  override fun showTeleconsultLogButton() {
    showLogTeleconsultButtonFrame = true
  }

  override fun navigateToTeleconsultRecordScreen(patientUuid: UUID, teleconsultRecordId: UUID) {
    router.push(TeleconsultRecordScreenKey(patientUuid, teleconsultRecordId))
  }

  override fun showAddMeasurementsWarningDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.warning_add_measurements_title)
        .setMessage(R.string.warning_add_measurements_message)
        .setPositiveButton(R.string.warning_add_measurements_positive_button, null)
        .setNegativeButton(R.string.warning_add_measurements_negative_button) { _, _ ->
          hotEvents.onNext(MeasurementWarningNotNowClicked(
              patientUuid = screenKey.patientUuid,
              screenCreatedTimestamp = screenKey.screenCreatedTimestamp
          ))
        }
        .show()
  }

  override fun showAddBloodPressureWarningDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.warning_add_blood_pressure_title)
        .setMessage(R.string.warning_add_blood_pressure_message)
        .setPositiveButton(R.string.warning_add_blood_pressure_positive_button, null)
        .setNegativeButton(R.string.warning_add_blood_pressure_negative_button) { _, _ ->
          hotEvents.onNext(MeasurementWarningNotNowClicked(
              patientUuid = screenKey.patientUuid,
              screenCreatedTimestamp = screenKey.screenCreatedTimestamp
          ))
        }
        .show()
  }

  override fun showAddBloodSugarWarningDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.warning_add_blood_sugar_title)
        .setMessage(R.string.warning_add_blood_sugar_message)
        .setPositiveButton(R.string.warning_add_blood_sugar_positive_button, null)
        .setNegativeButton(R.string.warning_add_blood_sugar_negative_button) { _, _ ->
          hotEvents.onNext(MeasurementWarningNotNowClicked(
              patientUuid = screenKey.patientUuid,
              screenCreatedTimestamp = screenKey.screenCreatedTimestamp
          ))
        }
        .show()
  }

  override fun showDiabetesDiagnosisWarning() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.diabetes_warning_dialog_title)
        .setMessage(R.string.diabetes_warning_dialog_desc)
        .setPositiveButton(R.string.diabetes_warning_dialog_positive_button) { _, _ ->
          hotEvents.onNext(HasDiabetesClicked)
        }
        .setNegativeButton(R.string.diabetes_warning_dialog_negative_button, null)
        .show()
  }

  override fun showHypertensionDiagnosisWarning(continueToDiabetesDiagnosisWarning: Boolean) {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.htn_warning_dialog_title)
        .setMessage(R.string.htn_warning_dialog_desc)
        .setPositiveButton(R.string.htn_warning_dialog_positive_button) { _, _ ->
          hotEvents.onNext(HasHypertensionClicked(continueToDiabetesDiagnosisWarning))
        }
        .setNegativeButton(R.string.htn_warning_dialog_negative_button) { _, _ ->
          hotEvents.onNext(HypertensionNotNowClicked(continueToDiabetesDiagnosisWarning))
        }
        .show()
  }

  override fun showTobaccoStatusDialog() {
    if (country.isoCountryCode == Country.ETHIOPIA) {
      showTobaccoUseDialogWithoutSmokelessTobacco()
    } else {
      showTobaccoUseDialogWithSmokelessTobacco()
    }
  }

  fun showTobaccoUseDialogWithSmokelessTobacco() {
    val options = arrayOf(
        getString(R.string.tobacco_status_dialog_option_smokes),
        getString(R.string.tobacco_status_dialog_option_smokeless),
        getString(R.string.tobacco_status_dialog_option_no)
    )

    val checkedItems = BooleanArray(options.size)

    MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_Simple_MaterialAlertDialog_CheckedItem)
        .setTitle(R.string.tobacco_status_dialog_title)
        .setMultiChoiceItems(options, checkedItems) { _, index, isChecked ->
          checkedItems[index] = isChecked
        }
        .setPositiveButton(R.string.tobacco_status_dialog_title_positive_button) { _, _ ->
          val answeredNo = checkedItems[2]
          val isSmoker = if (checkedItems[0] && !answeredNo) Answer.Yes else Answer.No
          val isUsingSmokeless = if (checkedItems[1] && !answeredNo) Answer.Yes else Answer.No

          hotEvents.onNext(TobaccoUseAnswered(
              isSmoker = isSmoker,
              isUsingSmokelessTobacco = isUsingSmokeless
          ))
        }
        .setNegativeButton(R.string.tobacco_status_dialog_title_negative_button, null)
        .show()
  }

  fun showTobaccoUseDialogWithoutSmokelessTobacco() {
    val options = arrayOf(
        getString(R.string.tobacco_status_dialog_option_smokes),
        getString(R.string.tobacco_status_dialog_option_no))

    var selectedOption = 1

    MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_Simple_MaterialAlertDialog_CheckedItem)
        .setTitle(R.string.tobacco_status_dialog_title)
        .setSingleChoiceItems(options, selectedOption) { _, indexSelected ->
          selectedOption = indexSelected
        }
        .setPositiveButton(R.string.tobacco_status_dialog_title_positive_button) { _, _ ->
          when (selectedOption) {
            0 -> hotEvents.onNext(TobaccoUseAnswered(Answer.Yes))
            1 -> hotEvents.onNext(TobaccoUseAnswered(Answer.No))
            else -> {}
          }
        }
        .setNegativeButton(R.string.tobacco_status_dialog_title_negative_button, null)
        .show()
  }

  override fun openCholesterolEntrySheet(patientUuid: UUID) {
    router.pushExpectingResult(ScreenRequest.CholesterolEntrySheet, CholesterolEntrySheet.Key(patientUuid))
  }

  override fun openBMIEntrySheet(bmiReading: BMIReading?) {
    router.pushExpectingResult(ScreenRequest.BMIEntrySheet, BMIEntrySheet.Key(bmiReading))
  }

  override fun openSelectFacilitySheet() {
    router.pushExpectingResult(ScreenRequest.SelectFacility, FacilitySelectionScreen.Key())
  }

  override fun dispatchNewAssignedFacility(facility: Facility) {
    assignedFacilityEvents.onNext(AssignedFacilitySelected(facility))
  }

  override fun hidePatientDiedStatus() {
    showPatientDiedStatusView = false
  }

  override fun showPatientDiedStatus() {
    showPatientDiedStatusView = true
  }

  override fun showNextAppointmentCard() {
    showNextAppointment = true
  }

  override fun hideNextAppointmentCard() {
    showNextAppointment = false
  }

  override fun refreshNextAppointment() {
    nextAppointmentEvents.onNext(RefreshAppointment)
  }

  override fun showClinicalDecisionSupportAlert() {
    showClinicalDecisionAlert = true
  }

  override fun hideClinicalDecisionSupportAlert() {
    showClinicalDecisionAlert = false
    animateClinicalDecisionSupportAlert = true
  }

  override fun hideClinicalDecisionSupportAlertWithoutAnimation() {
    showClinicalDecisionAlert = false
    animateClinicalDecisionSupportAlert = false
  }

  override fun updateStatinNudge(statinInfo: StatinInfo) {
    this.statinInfo = statinInfo
  }

  override fun showBMIView(bmiReading: BMIReading?) {
    showBMIView = true
    this.bmiReading = bmiReading
  }

  override fun hideBMIView() {
    showBMIView = false
  }

  override fun updateCVDRiskView(cvdRiskInfo: CVDRiskInfo) {
    this.cvdRiskInfo = cvdRiskInfo
  }

  override fun showReassignPatientWarningSheet(
      patientUuid: UUID,
      currentFacility: Facility,
      sheetOpenedFrom: ReassignPatientSheetOpenedFrom
  ) {
    router.push(AlertFacilityChangeSheet.Key(
        currentFacilityName = currentFacility.name,
        continuation = ContinueToScreenExpectingResult(
            requestType = ScreenRequest.ReassignPatientWarningSheet,
            screenKey = ReassignPatientSheet.Key(patientUuid, sheetOpenedFrom)
        )
    ))
  }

  interface Injector {
    fun inject(target: PatientSummaryScreen)
  }

  sealed class ScreenRequest : Parcelable {

    @Parcelize
    data object ScheduleAppointmentSheet : ScreenRequest()

    @Parcelize
    data object SelectFacility : ScreenRequest()

    @Parcelize
    data object ReassignPatientWarningSheet : ScreenRequest()

    @Parcelize
    data object BMIEntrySheet : ScreenRequest()

    @Parcelize
    data object CholesterolEntrySheet : ScreenRequest()
  }
}
