package org.simple.clinic.home.patients

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.net.toUri
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.PLAY_STORE_URL_FOR_SIMPLE
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.activity.ActivityLifecycle
import org.simple.clinic.activity.ActivityLifecycle.Resumed
import org.simple.clinic.activity.permissions.RequestPermissions
import org.simple.clinic.activity.permissions.RuntimePermissions
import org.simple.clinic.appconfig.Country
import org.simple.clinic.appupdate.AppUpdateNudgePriority
import org.simple.clinic.appupdate.criticalupdatedialog.CriticalAppUpdateDialog
import org.simple.clinic.appupdate.dialog.AppUpdateDialog
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenPatientsBinding
import org.simple.clinic.di.DateFormatter
import org.simple.clinic.di.DateFormatter.Type.MonthAndYear
import org.simple.clinic.di.injector
import org.simple.clinic.drugstockreminders.DrugStockNotificationScheduler
import org.simple.clinic.drugstockreminders.enterdrugstock.EnterDrugStockScreen
import org.simple.clinic.enterotp.EnterOtpScreen
import org.simple.clinic.feature.Feature.NotifyAppUpdateAvailableV2
import org.simple.clinic.feature.Feature.PatientReassignment
import org.simple.clinic.feature.Features
import org.simple.clinic.home.patients.compose.PatientsTabHomeCard
import org.simple.clinic.home.patients.compose.PatientsTabScreenView
import org.simple.clinic.home.patients.compose.PatientsTabUserStatus
import org.simple.clinic.home.patients.links.PatientsTabLinkEffectHandler
import org.simple.clinic.home.patients.links.PatientsTabLinkUiActions
import org.simple.clinic.home.patients.links.PatientsTabLinkUiRenderer
import org.simple.clinic.home.patients.links.compose.PatientsTabLinks
import org.simple.clinic.instantsearch.InstantSearchScreenKey
import org.simple.clinic.mobius.DeferredEventSource
import org.simple.clinic.monthlyreports.list.MonthlyReportsScreen
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.ScreenResultBus
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.patient.PatientConfig
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.patient.download.formatdialog.SelectLineListFormatDialog
import org.simple.clinic.platform.crash.CrashReporter
import org.simple.clinic.questionnaire.DrugStockReports
import org.simple.clinic.questionnaire.MonthlyScreeningReports
import org.simple.clinic.questionnaire.MonthlySuppliesReports
import org.simple.clinic.recentpatient.RecentPatientsScreen
import org.simple.clinic.recentpatientsview.LatestRecentPatientsEffectHandler
import org.simple.clinic.recentpatientsview.LatestRecentPatientsUiActions
import org.simple.clinic.recentpatientsview.LatestRecentPatientsUiRenderer
import org.simple.clinic.recentpatientsview.compose.RecentPatients
import org.simple.clinic.scanid.OpenedFrom
import org.simple.clinic.scanid.ScanSimpleIdScreenKey
import org.simple.clinic.summary.OpenIntention
import org.simple.clinic.summary.PatientSummaryScreenKey
import org.simple.clinic.sync.SyncConfig
import org.simple.clinic.sync.SyncConfigType
import org.simple.clinic.sync.SyncConfigType.Type.Frequent
import org.simple.clinic.sync.indicator.SyncIndicatorEffectHandler
import org.simple.clinic.sync.indicator.compose.SyncIndicator
import org.simple.clinic.sync.indicator.dialog.SyncIndicatorFailureDialog
import org.simple.clinic.util.ResolvedError
import org.simple.clinic.util.RuntimeNetworkStatus
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import org.simple.clinic.widgets.UiEvent
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

class PatientsTabScreen : BaseScreen<
    PatientsTabScreen.Key,
    ScreenPatientsBinding,
    PatientsTabModel,
    PatientsTabEvent,
    PatientsTabEffect,
    PatientsTabViewEffect>(), PatientsTabUi, PatientsTabUiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var screenResults: ScreenResultBus

  @Inject
  lateinit var activityLifecycle: Observable<ActivityLifecycle>

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var country: Country

  @Inject
  lateinit var runtimePermissions: RuntimePermissions

  @Inject
  lateinit var effectHandlerFactory: PatientsEffectHandler.Factory

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var userClock: UserClock

  @Inject
  @DateFormatter(MonthAndYear)
  lateinit var monthYearDateFormatter: DateTimeFormatter

  @Inject
  lateinit var drugStockNotificationScheduler: DrugStockNotificationScheduler

  @Inject
  lateinit var runtimeNetworkStatus: RuntimeNetworkStatus<UiEvent>

  @Inject
  lateinit var syncIndicatorEffectHandlerFactory: SyncIndicatorEffectHandler.Factory

  @Inject
  @SyncConfigType(Frequent)
  lateinit var frequentSyncConfig: SyncConfig

  @Inject
  lateinit var patientsTabLinkEffectHandlerFactory: PatientsTabLinkEffectHandler.Factory

  @Inject
  lateinit var patientsTabLinkUiRendererFactory: PatientsTabLinkUiRenderer.Factory

  @Inject
  lateinit var latestRecentPatientsEffectHandlerFactory: LatestRecentPatientsEffectHandler.Factory

  @Inject
  lateinit var latestRecentPatientsUiRendererFactory: LatestRecentPatientsUiRenderer.Factory

  @Inject
  lateinit var patientConfig: PatientConfig

  private val patientsTabLinkUiActions = object : PatientsTabLinkUiActions {
    override fun openMonthlyScreeningReports() {
      router.push(MonthlyReportsScreen.Key(MonthlyScreeningReports))
    }

    override fun openMonthlySuppliesReports() {
      router.push(MonthlyReportsScreen.Key(MonthlySuppliesReports))
    }

    override fun openPatientLineListDownloadDialog() {
      router.push(SelectLineListFormatDialog.Key())
    }

    override fun openDrugStockReports() {
      router.push(MonthlyReportsScreen.Key(DrugStockReports))
    }
  }

  private val latestRecentPatientsUiActions = object : LatestRecentPatientsUiActions {
    override fun openPatientSummary(patientUuid: UUID) {
      router.push(
          PatientSummaryScreenKey(
              patientUuid = patientUuid,
              intention = OpenIntention.ViewExistingPatient,
              screenCreatedTimestamp = Instant.now(utcClock)
          )
      )
    }

    override fun openRecentPatientsScreen() {
      router.push(RecentPatientsScreen.Key())
    }
  }

  private val deferredEvents = DeferredEventSource<PatientsTabEvent>()

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private val composeView
    get() = binding.composeView

  private var homeCard by mutableStateOf<PatientsTabHomeCard?>(null)
  private var appStalenessInMonths by mutableStateOf<Int?>(null)
  private var showSyncIndicator by mutableStateOf(true)
  private var userStatus by mutableStateOf(PatientsTabUserStatus.Hidden)

  override fun defaultModel() = PatientsTabModel.create()

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenPatientsBinding.inflate(layoutInflater, container, false)

  override fun uiRenderer() = PatientsTabUiRenderer(
      ui = this,
      currentDate = LocalDate.now(userClock)
  )

  override fun viewEffectHandler() = PatientsTabViewEffectHandler(this)

  override fun events() = Observable
      .mergeArray(
          activityResumes(),
          composeUiEvents,
      )
      .compose<UiEvent>(RequestPermissions(runtimePermissions, screenResults.streamResults().ofType()))
      .compose(runtimeNetworkStatus::apply)
      .compose(ReportAnalyticsEvents())
      .cast<PatientsTabEvent>()

  override fun createUpdate() = PatientsTabUpdate(features.isEnabled(NotifyAppUpdateAvailableV2), country)

  override fun createInit() = PatientsInit(
      isNotifyAppUpdateAvailableV2Enabled = features.isEnabled(NotifyAppUpdateAvailableV2),
      isMonthlyDrugStockReportReminderEnabledInIndia = country.isoCountryCode == Country.INDIA,
  )

  override fun createEffectHandler(viewEffectsConsumer: Consumer<PatientsTabViewEffect>) = effectHandlerFactory.create(
      viewEffectsConsumer = viewEffectsConsumer
  ).build()

  override fun additionalEventSources() = listOf(deferredEvents)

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
          PatientsTabScreenView(
              homeCard = homeCard,
              appStalenessInMonths = appStalenessInMonths,
              showSyncIndicator = showSyncIndicator,
              userStatus = userStatus,
              onSearchPatientsClick = { composeUiEvents.onNext(NewPatientClicked) },
              onScanSimpleCardClick = { composeUiEvents.onNext(ScanCardIdButtonClicked()) },
              onUpdateNowClick = { composeUiEvents.onNext(UpdateNowButtonClicked) },
              onEnterDrugStockClick = { composeUiEvents.onNext(EnterDrugStockButtonClicked()) },
              onDismissApprovedStatusClick = { composeUiEvents.onNext(UserApprovedStatusDismissed()) },
              onEnterCodeClick = { composeUiEvents.onNext(PatientsEnterCodeManuallyClicked()) },
              syncIndicator = {
                SyncIndicator(
                    effectHandlerFactory = syncIndicatorEffectHandlerFactory,
                    syncInterval = frequentSyncConfig.syncInterval,
                    onShowErrorDialog = ::showSyncErrorDialog
                )
              },
              links = {
                PatientsTabLinks(
                    effectHandlerFactory = patientsTabLinkEffectHandlerFactory,
                    uiRendererFactory = patientsTabLinkUiRendererFactory,
                    isPatientLineListEnabled = country.isoCountryCode == Country.INDIA,
                    uiActions = patientsTabLinkUiActions
                )
              },
              recentPatients = {
                RecentPatients(
                    effectHandlerFactory = latestRecentPatientsEffectHandlerFactory,
                    uiRendererFactory = latestRecentPatientsUiRendererFactory,
                    patientConfig = patientConfig,
                    isPatientReassignmentFeatureEnabled = features.isEnabled(PatientReassignment),
                    uiActions = latestRecentPatientsUiActions
                )
              }
          )
        }
      }
    }

    val isMonthlyDrugStockReminderEnabledInIndia = country.isoCountryCode == Country.INDIA
    if (isMonthlyDrugStockReminderEnabledInIndia) {
      drugStockNotificationScheduler.schedule()
    }
  }

  private fun showSyncErrorDialog(errorType: ResolvedError) {
    val message = when (errorType) {
      is ResolvedError.NetworkRelated -> getString(R.string.syncindicator_dialog_error_network)
      is ResolvedError.Unexpected,
      is ResolvedError.Unauthenticated,
      is ResolvedError.ServerError -> getString(R.string.syncindicator_dialog_error_server)
    }
    SyncIndicatorFailureDialog.show(fragmentManager = activity.supportFragmentManager, message = message)
  }

  private fun illustrationResourceId(): Int =
      when (country.isoCountryCode) {
        Country.INDIA -> R.drawable.illustration_homescreen_india
        Country.BANGLADESH -> R.drawable.illustration_homescreen_bangladesh
        Country.ETHIOPIA -> R.drawable.illustration_homescreen_ethiopia
        Country.SRI_LANKA -> R.drawable.illustration_homescreen_sri_lanka
        else -> R.drawable.illustration_homescreen_default
      }

  private fun activityResumes() = activityLifecycle
      .ofType<Resumed>()
      .map { ActivityResumed }

  override fun openPatientSearchScreen(additionalIdentifier: Identifier?) {
    val screenKey = InstantSearchScreenKey(
        additionalIdentifier = additionalIdentifier,
        initialSearchQuery = null)

    router.push(screenKey)
  }

  override fun showUserStatusAsWaitingForApproval() {
    userStatus = PatientsTabUserStatus.AwaitingApproval
  }

  override fun renderAppUpdateReason(appStalenessInMonths: Int) {
    this.appStalenessInMonths = appStalenessInMonths
  }

  override fun showUserStatusAsApproved() {
    userStatus = PatientsTabUserStatus.Approved
  }

  override fun showUserStatusAsPendingVerification() {
    userStatus = PatientsTabUserStatus.AwaitingSmsVerification
  }

  override fun hideUserAccountStatus() {
    userStatus = PatientsTabUserStatus.Hidden
  }

  override fun openEnterCodeManuallyScreen() {
    router.push(EnterOtpScreen.Key())
  }

  override fun openScanSimpleIdCardScreen() {
    router.push(ScanSimpleIdScreenKey(OpenedFrom.PatientsTabScreen))
  }

  override fun hideSyncIndicator() {
    showSyncIndicator = false
  }

  override fun showSyncIndicator() {
    showSyncIndicator = true
  }

  override fun showAppUpdateDialog() {
    AppUpdateDialog.show(activity.supportFragmentManager)
  }

  override fun openPatientSummary(patientId: UUID) {
    router.push(PatientSummaryScreenKey(patientId, OpenIntention.ViewExistingPatient, Instant.now(utcClock)))
  }

  override fun openSimpleOnPlaystore() {
    val packageManager = requireContext().packageManager
    val intent = Intent(Intent.ACTION_VIEW, PLAY_STORE_URL_FOR_SIMPLE.toUri())

    if (intent.resolveActivity(packageManager) != null) {
      requireContext().startActivity(intent)
    } else {
      CrashReporter.report(ActivityNotFoundException("Unable to open play store url because no supporting apps were found."))
    }
  }

  override fun showCriticalAppUpdateDialog(appUpdateNudgePriority: AppUpdateNudgePriority) {
    router.push(CriticalAppUpdateDialog.Key(appUpdateNudgePriority))
  }

  override fun openEnterDrugStockScreen() {
    router.push(EnterDrugStockScreen.Key())
  }

  override fun showNoActiveNetworkConnectionDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.drug_stock_reminder_no_active_network_connection_dialog_title)
        .setMessage(R.string.drug_stock_reminder__no_active_network_connection_dialog_message)
        .setPositiveButton(R.string.drug_stock_reminder__no_active_network_connection_dialog_positive_button, null)
        .show()
  }

  override fun openDrugStockReportsForm() {
    router.push(MonthlyReportsScreen.Key(DrugStockReports))
  }

  override fun showIllustration() {
    homeCard = PatientsTabHomeCard.Illustration(illustrationResourceId())
  }

  override fun showCriticalAppUpdateCard() {
    homeCard = PatientsTabHomeCard.CriticalAppUpdate
  }

  override fun showDrugStockReminderCard() {
    homeCard = PatientsTabHomeCard.DrugStockReminder(previousMonthAndYear())
  }

  private fun previousMonthAndYear(): String {
    val localDate = LocalDate.now(userClock).minusMonths(1)
    return monthYearDateFormatter.format(localDate)
  }

  interface Injector {
    fun inject(target: PatientsTabScreen)
  }

  @Parcelize
  class Key : ScreenKey() {

    override val analyticsName = "Patients"

    override fun instantiateFragment() = PatientsTabScreen()
  }
}
