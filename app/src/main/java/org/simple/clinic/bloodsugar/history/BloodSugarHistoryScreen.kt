package org.simple.clinic.bloodsugar.history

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
import androidx.lifecycle.lifecycleScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import com.spotify.mobius.functions.Consumer
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.cast
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.bloodsugar.BloodSugarMeasurement
import org.simple.clinic.bloodsugar.entry.BloodSugarEntrySheet
import org.simple.clinic.bloodsugar.history.adapter.BloodSugarHistoryListItem
import org.simple.clinic.bloodsugar.history.compose.BloodSugarHistoryScreenView
import org.simple.clinic.bloodsugar.selection.type.BloodSugarTypePickerSheet
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenBloodSugarHistoryBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.ActivityResult
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.ScreenResultBus
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.navigation.v2.keyprovider.ScreenKeyProvider
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.Patient
import org.simple.clinic.patient.displayLetterRes
import org.simple.clinic.summary.TYPE_PICKER_SHEET
import org.simple.clinic.summary.bloodsugar.BloodSugarSummaryConfig
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.extractSuccessful
import org.simple.clinic.widgets.UiEvent
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

class BloodSugarHistoryScreen : BaseScreen<
    BloodSugarHistoryScreen.Key,
    ScreenBloodSugarHistoryBinding,
    BloodSugarHistoryScreenModel,
    BloodSugarHistoryScreenEvent,
    BloodSugarHistoryScreenEffect,
    BloodSugarHistoryScreenViewEffect>(), BloodSugarHistoryScreenUi, BloodSugarHistoryScreenUiActions {

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var userClock: UserClock

  @Inject
  @Named("full_date")
  lateinit var dateFormatter: DateTimeFormatter

  @Inject
  @Named("time_for_measurement_history")
  lateinit var timeFormatter: DateTimeFormatter

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var screenResults: ScreenResultBus

  @Inject
  lateinit var effectHandlerFactory: BloodSugarHistoryScreenEffectHandler.Factory

  @Inject
  lateinit var config: BloodSugarSummaryConfig

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  lateinit var screenKeyProvider: ScreenKeyProvider

  private val composeView
    get() = binding.composeView

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var title by mutableStateOf("")

  private val submittedBloodSugars = MutableStateFlow<PagingData<BloodSugarHistoryListItem>?>(null)
  private val bloodSugars by lazy {
    submittedBloodSugars
        .filterNotNull()
        .map(BloodSugarHistoryListItem::from)
        .cachedIn(lifecycleScope)
  }

  private val disposable = CompositeDisposable()

  override fun defaultModel() = BloodSugarHistoryScreenModel.create(screenKey.patientId)

  override fun createInit() = BloodSugarHistoryScreenInit()

  override fun createUpdate() = BloodSugarHistoryScreenUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<BloodSugarHistoryScreenViewEffect>) = effectHandlerFactory.create(
      viewEffectsConsumer = viewEffectsConsumer,
      pagingCacheScope = { lifecycleScope }
  ).build()

  override fun viewEffectHandler() = BloodSugarHistoryScreenViewEffectHandler(this)

  override fun uiRenderer() = BloodSugarHistoryScreenUiRenderer(this)

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<BloodSugarHistoryScreenEvent>()

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenBloodSugarHistoryBinding.inflate(layoutInflater, container, false)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    openEntrySheetAfterTypeIsSelected()

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          BloodSugarHistoryScreenView(
              title = title,
              bloodSugars = bloodSugars.collectAsLazyPagingItems(),
              onBackClick = { router.pop() },
              onNewBloodSugarClick = { composeUiEvents.onNext(AddNewBloodSugarClicked) },
              onBloodSugarClick = { composeUiEvents.onNext(BloodSugarClicked(it)) }
          )
        }
      }
    }
  }

  override fun onDestroyView() {
    super.onDestroyView()
    disposable.dispose()
    disposable.clear()
  }

  override fun showPatientInformation(patient: Patient) {
    val ageValue = patient.ageDetails.estimateAge(userClock)
    displayNameGenderAge(patient.fullName, patient.gender, ageValue)
  }

  override fun showBloodSugars(bloodSugars: PagingData<BloodSugarHistoryListItem>) {
    submittedBloodSugars.value = bloodSugars
  }

  override fun openBloodSugarEntrySheet(patientUuid: UUID) {
    val intent = BloodSugarTypePickerSheet.intent(requireContext())
    activity.startActivityForResult(intent, TYPE_PICKER_SHEET)
  }

  override fun openBloodSugarUpdateSheet(measurement: BloodSugarMeasurement) {
    router.push(BloodSugarEntrySheet.Key.forUpdateBloodSugar(
        bloodSugarMeasurementUuid = measurement.uuid,
        measurementType = measurement.reading.type
    ))
  }

  private fun displayNameGenderAge(name: String, gender: Gender, age: Int) {
    val genderLetter = resources.getString(gender.displayLetterRes)
    title = resources.getString(R.string.bloodsugarhistory_toolbar_title, name, genderLetter, age.toString())
  }

  private fun openEntrySheetAfterTypeIsSelected() {
    disposable.add(screenResults
        .streamResults()
        .ofType<ActivityResult>()
        .extractSuccessful(TYPE_PICKER_SHEET) { intent -> intent }
        .subscribe(::showBloodSugarEntrySheet))
  }

  private fun showBloodSugarEntrySheet(intent: Intent) {
    val patientUuid = screenKey.patientId

    router.push(BloodSugarEntrySheet.Key.forNewBloodSugar(
        patientUuid = patientUuid,
        measurementType = BloodSugarTypePickerSheet.selectedBloodSugarType(intent)
    ))
  }

  @Parcelize
  data class Key(
      val patientId: UUID,
      override val analyticsName: String = "Blood Sugar History"
  ) : ScreenKey() {

    override fun instantiateFragment() = BloodSugarHistoryScreen()
  }

  interface Injector {
    fun inject(target: BloodSugarHistoryScreen)
  }
}
