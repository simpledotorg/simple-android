package org.simple.clinic.bp.history

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.flow.map
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.bp.entry.BloodPressureEntrySheet
import org.simple.clinic.bp.history.adapter.BloodPressureHistoryListItem
import org.simple.clinic.bp.history.compose.BloodPressureHistoryScreenView
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenBpHistoryBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.navigation.v2.keyprovider.ScreenKeyProvider
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.Patient
import org.simple.clinic.patient.displayLetterRes
import org.simple.clinic.summary.PatientSummaryConfig
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

class BloodPressureHistoryScreen : BaseScreen<
    BloodPressureHistoryScreen.Key,
    ScreenBpHistoryBinding,
    BloodPressureHistoryScreenModel,
    BloodPressureHistoryScreenEvent,
    BloodPressureHistoryScreenEffect,
    BloodPressureHistoryViewEffect>(), BloodPressureHistoryScreenUi, BloodPressureHistoryScreenUiActions {

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var config: PatientSummaryConfig

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandler: BloodPressureHistoryScreenEffectHandler.Factory

  @Inject
  @Named("full_date")
  lateinit var dateFormatter: DateTimeFormatter

  @Inject
  @Named("time_for_measurement_history")
  lateinit var timeFormatter: DateTimeFormatter

  @Inject
  lateinit var screenKeyProvider: ScreenKeyProvider

  private val composeView
    get() = binding.composeView

  private val composeUiEvents = PublishSubject.create<BloodPressureHistoryScreenEvent>()

  private val submittedBloodPressures = MutableStateFlow<PagingData<BloodPressureHistoryListItem>?>(null)
  private val bloodPressures by lazy {
    submittedBloodPressures
        .filterNotNull()
        .map(BloodPressureHistoryListItem::from)
        .cachedIn(lifecycleScope)
  }

  private var title by mutableStateOf("")

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<BloodPressureHistoryScreenEvent>()

  override fun defaultModel() = BloodPressureHistoryScreenModel.create(screenKey.patientId)

  override fun createInit() = BloodPressureHistoryScreenInit()

  override fun createUpdate() = BloodPressureHistoryScreenUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<BloodPressureHistoryViewEffect>) = effectHandler
      .create(
          viewEffectsConsumer = viewEffectsConsumer,
          pagingCacheScope = { lifecycleScope }
      )
      .build()

  override fun uiRenderer() = BloodPressureHistoryScreenUiRenderer(this)

  override fun viewEffectHandler() = BloodPressureHistoryViewEffectHandler(uiActions = this)

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenBpHistoryBinding.inflate(layoutInflater, container, false)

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
          BloodPressureHistoryScreenView(
              title = title,
              bloodPressures = bloodPressures.collectAsLazyPagingItems(),
              onBackClick = { router.pop() },
              onNewBpClick = { composeUiEvents.onNext(NewBloodPressureClicked) },
              onBloodPressureClick = { composeUiEvents.onNext(BloodPressureClicked(it)) }
          )
        }
      }
    }
  }

  override fun showPatientInformation(patient: Patient) {
    val ageValue = patient.ageDetails.estimateAge(userClock)
    displayNameGenderAge(patient.fullName, patient.gender, ageValue)
  }

  override fun openBloodPressureEntrySheet(patientUuid: UUID) {
    val intent = BloodPressureEntrySheet.intentForNewBp(requireContext(), patientUuid)
    requireContext().startActivity(intent)
  }

  override fun openBloodPressureUpdateSheet(bpUuid: UUID) {
    val intent = BloodPressureEntrySheet.intentForUpdateBp(requireContext(), bpUuid)
    requireContext().startActivity(intent)
  }

  override fun showBloodPressures(bloodPressures: PagingData<BloodPressureHistoryListItem>) {
    submittedBloodPressures.value = bloodPressures
  }

  private fun displayNameGenderAge(name: String, gender: Gender, age: Int) {
    val genderLetter = resources.getString(gender.displayLetterRes)
    title = resources.getString(R.string.bloodpressurehistory_toolbar_title, name, genderLetter, age.toString())
  }

  @Parcelize
  data class Key(
      val patientId: UUID,
      override val analyticsName: String = "Blood Pressure History"
  ) : ScreenKey() {

    override fun instantiateFragment() = BloodPressureHistoryScreen()
  }

  interface Injector {
    fun inject(target: BloodPressureHistoryScreen)
  }
}
