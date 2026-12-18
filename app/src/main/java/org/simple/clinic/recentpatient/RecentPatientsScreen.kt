package org.simple.clinic.recentpatient

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.lifecycleScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenRecentPatientsBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.patient.RecentPatient
import org.simple.clinic.recentpatient.compose.RecentPatientsScreenView
import org.simple.clinic.summary.OpenIntention
import org.simple.clinic.summary.PatientSummaryScreenKey
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import org.simple.clinic.widgets.UiEvent
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

class RecentPatientsScreen : BaseScreen<
    RecentPatientsScreen.Key,
    ScreenRecentPatientsBinding,
    AllRecentPatientsModel,
    AllRecentPatientsEvent,
    AllRecentPatientsEffect,
    AllRecentPatientsViewEffect>(), AllRecentPatientsUiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var effectHandlerFactory: AllRecentPatientsEffectHandler.Factory

  @Named("full_date")
  @Inject
  lateinit var fullDateFormatter: DateTimeFormatter

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private val composeView
    get() = binding.composeView

  private val submittedRecentPatients = MutableStateFlow<PagingData<RecentPatientItem>?>(null)
  private val recentPatients by lazy {
    submittedRecentPatients
        .filterNotNull()
        .cachedIn(lifecycleScope)
  }

  override fun events(): Observable<AllRecentPatientsEvent> {
    return composeUiEvents
        .compose(ReportAnalyticsEvents())
        .cast()
  }

  override fun createInit() = AllRecentPatientsInit()

  override fun createUpdate() = AllRecentPatientsUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<AllRecentPatientsViewEffect>) = effectHandlerFactory
      .create(
          viewEffectsConsumer = viewEffectsConsumer
      )
      .build()

  override fun viewEffectHandler() = AllRecentPatientViewEffectHandler(this)

  override fun defaultModel() = AllRecentPatientsModel

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenRecentPatientsBinding.inflate(layoutInflater, container, false)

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
          RecentPatientsScreenView(
              recentPatients = recentPatients.collectAsLazyPagingItems(),
              onBackClick = { router.pop() },
              onRecentPatientClick = { composeUiEvents.onNext(RecentPatientItemClicked(patientUuid = it)) }
          )
        }
      }
    }
  }

  override fun openPatientSummary(patientUuid: UUID) {
    router.push(
        PatientSummaryScreenKey(
            patientUuid = patientUuid,
            intention = OpenIntention.ViewExistingPatient,
            screenCreatedTimestamp = Instant.now(utcClock)
        )
    )
  }

  override fun showRecentPatients(recentPatients: PagingData<RecentPatient>) {
    submittedRecentPatients.value = RecentPatientItem.create(recentPatients, userClock, fullDateFormatter)
  }

  interface Injector {
    fun inject(target: RecentPatientsScreen)
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Recent Patient Screen"
  ) : ScreenKey() {

    override fun instantiateFragment() = RecentPatientsScreen()
  }
}
