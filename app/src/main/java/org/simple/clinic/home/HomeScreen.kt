package org.simple.clinic.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.activity.permissions.RequestPermissions
import org.simple.clinic.activity.permissions.RuntimePermissions
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenHomeBinding
import org.simple.clinic.deeplink.OpenPatientSummary
import org.simple.clinic.deeplink.OpenPatientSummaryWithTeleconsultLog
import org.simple.clinic.deeplink.ShowNoPatientUuid
import org.simple.clinic.deeplink.ShowPatientNotFound
import org.simple.clinic.deeplink.ShowTeleconsultNotAllowed
import org.simple.clinic.di.injector
import org.simple.clinic.facility.change.FacilityChangeScreen
import org.simple.clinic.feature.Features
import org.simple.clinic.home.HomeScreen.ScreenRequest.ChangeCurrentFacility
import org.simple.clinic.home.HomeTab.OVERDUE
import org.simple.clinic.home.HomeTab.PATIENTS
import org.simple.clinic.home.HomeTab.REPORTS
import org.simple.clinic.home.compose.HomeScreenTopBar
import org.simple.clinic.home.help.HelpScreen
import org.simple.clinic.home.report.ReportsScreen
import org.simple.clinic.main.TheActivity
import org.simple.clinic.navigation.v2.HandlesBack
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenResultBus
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.settings.SettingsScreen
import org.simple.clinic.summary.OpenIntention
import org.simple.clinic.summary.PatientSummaryScreenKey
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.exhaustive
import org.simple.clinic.widgets.UiEvent
import org.simple.clinic.widgets.findCurrentFragment
import org.simple.clinic.widgets.hideKeyboard
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

class HomeScreen :
    BaseScreen<
        HomeScreenKey,
        ScreenHomeBinding,
        HomeScreenModel,
        HomeScreenEvent,
        HomeScreenEffect,
        HomeScreenViewEffect>(),
    HomeScreenUi,
    HomeScreenUiActions,
    HandlesBack {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var screenResults: ScreenResultBus

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var effectHandlerFactory: HomeScreenEffectHandler.Factory

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var runtimePermissions: RuntimePermissions

  private val homeScreenRootLayout
    get() = binding.homeScreenRootLayout

  private val viewPager
    get() = binding.viewPager

  private val composeView
    get() = binding.composeView

  private val hotEvents = PublishSubject.create<HomeScreenEvent>()
  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private val tabs = listOf(PATIENTS, OVERDUE, REPORTS)

  private var facilityName by mutableStateOf("")
  private var selectedTabIndex by mutableIntStateOf(0)
  private var overdueAppointmentCount by mutableStateOf<Int?>(null)

  private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
    override fun onPageSelected(position: Int) {
      selectedTabIndex = position
    }
  }

  override fun defaultModel() = HomeScreenModel.create()

  override fun uiRenderer() = HomeScreenUiRenderer(this)

  override fun viewEffectHandler() = HomeScreenViewEffectHandler(this)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenHomeBinding.inflate(layoutInflater, container, false)

  override fun events() = Observable
      .mergeArray(
          composeUiEvents,
          hotEvents
      )
      .compose(RequestPermissions(runtimePermissions, screenResults.streamResults().ofType()))
      .compose(ReportAnalyticsEvents())
      .cast<HomeScreenEvent>()

  override fun createUpdate() = HomeScreenUpdate()

  override fun createInit() = HomeScreenInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<HomeScreenViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    setupTopBar()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      hotEvents.onNext(RequestNotificationPermission(
          permissionString = Manifest.permission.POST_NOTIFICATIONS
      ))
    }

    // Keyboard stays open after login finishes, not sure why.
    homeScreenRootLayout.hideKeyboard()

    viewPager.adapter = HomeScreenTabPagerAdapter(fragmentManager = childFragmentManager,
        lifecycle = viewLifecycleOwner.lifecycle,
        screens = tabs)
    selectedTabIndex = viewPager.currentItem
    viewPager.registerOnPageChangeCallback(pageChangeCallback)

    // The WebView in "Progress" tab is expensive to load. Pre-instantiating
    // it when the app starts reduces its time-to-display.
    viewPager.offscreenPageLimit = REPORTS.ordinal - PATIENTS.ordinal

    // Open deep links results at end of the queue, so that
    // existing fragment transactions can be finished, or else
    // the app crashes when `Router` executes pending transactions
    // in fragment manager.
    Handler(Looper.getMainLooper()).post {
      handleDeepLinkResult()
    }
  }

  override fun onDestroyView() {
    viewPager.unregisterOnPageChangeCallback(pageChangeCallback)
    viewPager.adapter = null
    super.onDestroyView()
  }

  override fun onBackPressed(): Boolean {
    val reportsScreen = viewPager.findCurrentFragment<ReportsScreen>(childFragmentManager)
    return reportsScreen?.handleBackPress() ?: false
  }

  fun overdueListCountUpdated(count: Int) {
    hotEvents.onNext(OverdueAppointmentCountUpdated(count))
  }

  private fun setupTopBar() {
    composeView.apply {
      consumeWindowInsets = false
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          HomeScreenTopBar(
              facilityName = facilityName,
              tabTitles = tabs.map { it.title },
              selectedTabIndex = selectedTabIndex,
              badgedTabIndex = tabs.indexOf(OVERDUE),
              badgeCount = overdueAppointmentCount,
              onFacilityClick = { composeUiEvents.onNext(HomeFacilitySelectionClicked) },
              onHelpClick = { router.push(HelpScreen.Key()) },
              onSettingsClick = { router.push(SettingsScreen.Key()) },
              onTabClick = { index -> viewPager.setCurrentItem(index, true) }
          )
        }
      }
    }
  }

  override fun setFacility(facilityName: String) {
    this.facilityName = facilityName
  }

  override fun openFacilitySelection() {
    router.pushExpectingResult(ChangeCurrentFacility, FacilityChangeScreen.Key())
  }

  override fun showNotificationPermissionDeniedDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.notification_permission_denied_title)
        .setMessage(R.string.notification_permission_denied_message)
        .setPositiveButton(R.string.notification_permission_denied_positive_button) { _, _ ->
          openAppInfo()
        }
        .setNegativeButton(R.string.notification_permission_denied_negetive_button, null)
        .show()
  }

  override fun showOverdueAppointmentCount(count: Int) {
    overdueAppointmentCount = count
  }

  override fun removeOverdueAppointmentCount() {
    overdueAppointmentCount = null
  }

  private fun handleDeepLinkResult() {
    getActivity()?.let { activity ->
      val deepLinkResult = TheActivity.readDeepLinkResult(intent = activity.intent)
      when (deepLinkResult) {
        is OpenPatientSummary -> showPatientSummary(deepLinkResult.patientUuid)
        is OpenPatientSummaryWithTeleconsultLog -> showPatientSummaryWithTeleconsultLog(deepLinkResult.patientUuid, deepLinkResult.teleconsultRecordId)
        ShowNoPatientUuid -> showNoPatientUuidErrorDialog()
        ShowPatientNotFound -> showPatientNotFoundErrorDialog()
        ShowTeleconsultNotAllowed -> showTeleconsultNotAllowedErrorDialog()
        null -> {
          //No-op
        }
      }.exhaustive()
    }
  }

  private fun showPatientSummary(patientUuid: UUID) {
    router.push(
        PatientSummaryScreenKey(
            patientUuid = patientUuid,
            intention = OpenIntention.ViewExistingPatient,
            screenCreatedTimestamp = Instant.now(utcClock)
        )
    )
  }

  private fun showPatientSummaryWithTeleconsultLog(patientUuid: UUID, teleconsultRecordId: UUID) {
    router.push(
        PatientSummaryScreenKey(
            patientUuid = patientUuid,
            intention = OpenIntention.ViewExistingPatientWithTeleconsultLog(teleconsultRecordId),
            screenCreatedTimestamp = Instant.now(utcClock)
        )
    )
  }

  private fun showPatientNotFoundErrorDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.deeplink_patient_profile_not_found)
        .setMessage(R.string.deeplink_patient_profile_not_found_desc)
        .setPositiveButton(R.string.deeplink_patient_profile_not_found_positive_action, null)
        .show()
  }

  private fun showNoPatientUuidErrorDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.deeplink_no_patient)
        .setMessage(R.string.deeplink_no_patient_desc)
        .setPositiveButton(R.string.deeplink_no_patient_positive_action, null)
        .show()
  }

  private fun showTeleconsultNotAllowedErrorDialog() {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.deeplink_medical_officer_not_authorised_to_log_teleconsult)
        .setMessage(R.string.deeplink_please_check_with_your_supervisor)
        .setPositiveButton(R.string.deeplink_okay_positive_action, null)
        .show()
  }

  private fun openAppInfo() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    intent.data = Uri.fromParts("package", requireContext().packageName, null)
    startActivity(intent)
  }

  interface Injector {
    fun inject(target: HomeScreen)
  }

  sealed class ScreenRequest : Parcelable {

    @Parcelize
    data object ChangeCurrentFacility : ScreenRequest()
  }
}
