package org.simple.clinic.summary.bloodsugar

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.f2prateek.rx.preferences2.Preference
import com.google.common.truth.Truth.assertThat
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.simple.clinic.R
import org.simple.clinic.TestClinicApp
import org.simple.clinic.TestData
import org.simple.clinic.bloodsugar.BloodSugarMeasurementType
import org.simple.clinic.bloodsugar.BloodSugarReading
import org.simple.clinic.bloodsugar.BloodSugarRepository
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.Random
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.facility.Facility
import org.simple.clinic.feature.Features
import org.simple.clinic.rules.LocalAuthenticationRule
import org.simple.clinic.summary.bloodsugar.compose.BloodSugarSummaryCard
import org.simple.clinic.summary.bloodsugar.compose.BloodSugarSummaryState
import org.simple.clinic.util.Rules
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Inject
import javax.inject.Named

class BloodSugarSummaryCardTest {

  private val composeRule = createAndroidComposeRule<ComponentActivity>()

  @get:Rule
  val ruleChain: RuleChain = Rules
      .global()
      .around(LocalAuthenticationRule())
      .around(composeRule)

  @Inject
  lateinit var effectHandlerFactory: BloodSugarSummaryViewEffectHandler.Factory

  @Inject
  lateinit var config: BloodSugarSummaryConfig

  @Inject
  lateinit var bloodSugarRepository: BloodSugarRepository

  @Inject
  lateinit var currentFacility: Facility

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  lateinit var userClock: UserClock

  @Inject
  @Named("full_date")
  lateinit var dateFormatter: DateTimeFormatter

  @Inject
  @Named("time_for_measurement_history")
  lateinit var timeFormatter: DateTimeFormatter

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var bloodSugarUnitPreference: Preference<BloodSugarUnitPreference>

  private val patientUuid = UUID.fromString("7a6b5c4d-3e2f-4a1b-8c9d-0e1f2a3b4c5d")

  private val events = PublishSubject.create<BloodSugarSummaryViewEvent>()
  private val receivedEvents = CopyOnWriteArrayList<BloodSugarSummaryViewEvent>()
  private val modelUpdates = CopyOnWriteArrayList<BloodSugarSummaryViewModel>()
  private val typeSelectorFacilities = CopyOnWriteArrayList<Facility>()
  private val historyScreenPatients = CopyOnWriteArrayList<UUID>()
  private var visible by mutableStateOf(true)

  private val uiActions = object : UiActions {
    override fun showBloodSugarTypeSelector(currentFacility: Facility) {
      typeSelectorFacilities.add(currentFacility)
    }

    override fun showBloodSugarHistoryScreen(patientUuid: UUID) {
      historyScreenPatients.add(patientUuid)
    }

    override fun openBloodSugarUpdateSheet(
        bloodSugarMeasurementUuid: UUID,
        measurementType: BloodSugarMeasurementType
    ) {
    }
  }

  @Before
  fun setUp() {
    TestClinicApp.appComponent().inject(this)
    events.subscribe { receivedEvents.add(it) }
  }

  @Test
  fun theLoadedBloodSugarsShouldBeShownAndTheModelShouldBecomeReadyToRender() {
    saveBloodSugar(value = "182", recordedAt = Instant.parse("2026-01-01T10:00:00Z"))
    setContent()

    waitForBloodSugars(count = 1)

    composeRule.onNodeWithText("182", substring = true).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodsugarsummaryview_no_blood_sugars)).assertDoesNotExist()
  }

  @Test
  fun clickingOnAddShouldSendTheEventToTheLoopAndOpenTheTypeSelector() {
    setContent()
    waitForBloodSugars(count = 0)
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodsugarsummaryview_no_blood_sugars)).assertIsDisplayed()

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodsugarsummaryview_add_blood_sugar_button).uppercase()).performClick()

    composeRule.waitUntil(TIMEOUT_MILLIS) { typeSelectorFacilities.isNotEmpty() }
    assertThat(receivedEvents).containsExactly(NewBloodSugarClicked)
    assertThat(typeSelectorFacilities).containsExactly(currentFacility)
  }

  @Test
  fun clickingOnSeeAllShouldSendTheEventToTheLoopAndOpenTheHistory() {
    repeat(config.numberOfBloodSugarsToDisplay + 1) { index ->
      saveBloodSugar(value = "${100 + index}", recordedAt = Instant.parse("2026-01-01T10:00:00Z").plusSeconds(index * 86_400L))
    }
    setContent()
    waitForBloodSugars(count = config.numberOfBloodSugarsToDisplay)

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodpressuresummaryview_see_all_button).uppercase()).performClick()

    composeRule.waitUntil(TIMEOUT_MILLIS) { historyScreenPatients.isNotEmpty() }
    assertThat(receivedEvents).containsExactly(SeeAllClicked)
    assertThat(historyScreenPatients).containsExactly(patientUuid)
  }

  @Test
  fun aHiddenCardShouldKeepItsLoopRunningAndShowTheLatestBloodSugarsWhenShown() {
    visible = false
    saveBloodSugar(value = "182", recordedAt = Instant.parse("2026-01-01T10:00:00Z"))
    setContent()

    waitForBloodSugars(count = 1)
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.bloodsugarsummaryview_add_blood_sugar_button).uppercase()).assertDoesNotExist()
    composeRule.onNodeWithText("182", substring = true).assertDoesNotExist()

    saveBloodSugar(value = "97", recordedAt = Instant.parse("2026-01-02T10:00:00Z"))

    waitForBloodSugars(count = 2)
    composeRule.onNodeWithText("97", substring = true).assertDoesNotExist()

    composeRule.runOnIdle { visible = true }

    composeRule.onNodeWithText("182", substring = true).assertIsDisplayed()
    composeRule.onNodeWithText("97", substring = true).assertIsDisplayed()
  }

  private fun saveBloodSugar(value: String, recordedAt: Instant) {
    bloodSugarRepository.save(listOf(TestData.bloodSugarMeasurement(
        patientUuid = patientUuid,
        reading = BloodSugarReading(value = value, type = Random),
        recordedAt = recordedAt,
        facilityUuid = currentFacility.uuid
    )))
  }

  private fun waitForBloodSugars(count: Int) {
    composeRule.waitUntil(TIMEOUT_MILLIS) {
      val model = modelUpdates.lastOrNull()
      model != null && model.readyToRender() && model.measurements!!.size == count
    }
  }

  private fun setContent() {
    val state = BloodSugarSummaryState(
        bloodSugarSummaryConfig = config,
        utcClock = utcClock,
        userClock = userClock,
        dateFormatter = dateFormatter,
        timeFormatter = timeFormatter,
        features = features,
        bloodSugarUnitPreference = bloodSugarUnitPreference
    )

    composeRule.setContent {
      SimpleTheme {
        BloodSugarSummaryCard(
            patientUuid = patientUuid,
            state = state,
            config = config,
            effectHandlerFactory = effectHandlerFactory,
            events = events,
            uiActions = uiActions,
            onModelUpdate = { modelUpdates.add(it) },
            visible = visible
        )
      }
    }
  }

  companion object {
    private const val TIMEOUT_MILLIS = 5_000L
  }
}
