package org.simple.clinic.summary.assignedfacility

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.simple.clinic.AppDatabase
import org.simple.clinic.R
import org.simple.clinic.TestClinicApp
import org.simple.clinic.TestData
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.PatientRepository
import org.simple.clinic.patient.SyncStatus
import org.simple.clinic.rules.LocalAuthenticationRule
import org.simple.clinic.summary.assignedfacility.compose.AssignedFacilityCard
import org.simple.clinic.util.Rules
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject

class AssignedFacilityCardTest {

  private val composeRule = createAndroidComposeRule<ComponentActivity>()

  @get:Rule
  val ruleChain: RuleChain = Rules
      .global()
      .around(LocalAuthenticationRule())
      .around(composeRule)

  @Inject
  lateinit var effectHandlerFactory: AssignedFacilityEffectHandler.Factory

  @Inject
  lateinit var appDatabase: AppDatabase

  @Inject
  lateinit var patientRepository: PatientRepository

  private val patientUuid = UUID.fromString("5b0c3a4e-8f1d-4c2b-9a7e-6d5f4e3c2b1a")
  private val assignedFacility = TestData.facility(
      uuid = UUID.fromString("9e8d7c6b-5a4f-4e3d-8c2b-1a0f9e8d7c6b"),
      name = "PHC Obvious"
  )
  private val newFacility = TestData.facility(
      uuid = UUID.fromString("1f2e3d4c-5b6a-4978-8a6b-5c4d3e2f1a0b"),
      name = "CHC Bagta"
  )

  private val events = PublishSubject.create<AssignedFacilityEvent>()
  private val modelUpdates = CopyOnWriteArrayList<AssignedFacilityModel>()
  private val changeClicks = AtomicInteger(0)
  private val assignedFacilityChanges = AtomicInteger(0)
  private var visible by mutableStateOf(true)

  @Before
  fun setUp() {
    TestClinicApp.appComponent().inject(this)

    appDatabase.facilityDao().save(listOf(assignedFacility, newFacility))
    patientRepository.save(listOf(TestData.patientProfile(
        patientUuid = patientUuid,
        patientAssignedFacilityId = assignedFacility.uuid,
        syncStatus = SyncStatus.DONE,
        generatePhoneNumber = false,
        generateBusinessId = false
    )))
  }

  @Test
  fun theAssignedFacilityShouldBeLoadedAndShown() {
    setContent()

    waitForAssignedFacility(assignedFacility.uuid)

    assertThat(modelUpdates.last().readyToRender()).isTrue()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.assigned_facility_view_title)).assertIsDisplayed()
    composeRule.onNodeWithText(assignedFacility.name).assertIsDisplayed()
  }

  @Test
  fun clickingOnChangeShouldNotify() {
    setContent()
    waitForAssignedFacility(assignedFacility.uuid)

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.assigned_facility_view_change).uppercase()).performClick()

    composeRule.runOnIdle { assertThat(changeClicks.get()).isEqualTo(1) }
  }

  @Test
  fun selectingAFacilityThroughTheEventsShouldSaveItShowItAndNotify() {
    setContent()
    waitForAssignedFacility(assignedFacility.uuid)

    events.onNext(AssignedFacilitySelected(newFacility))

    composeRule.waitUntil(TIMEOUT_MILLIS) { assignedFacilityChanges.get() == 1 }
    composeRule.onNodeWithText(newFacility.name).assertIsDisplayed()
    composeRule.onNodeWithText(assignedFacility.name).assertDoesNotExist()
    assertThat(patientRepository.patientImmediate(patientUuid)!!.assignedFacilityId).isEqualTo(newFacility.uuid)
  }

  @Test
  fun aHiddenCardShouldKeepItsLoopRunningAndShowTheLatestFacilityWhenShown() {
    visible = false
    setContent()

    waitForAssignedFacility(assignedFacility.uuid)
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.assigned_facility_view_title)).assertDoesNotExist()
    composeRule.onNodeWithText(assignedFacility.name).assertDoesNotExist()

    events.onNext(AssignedFacilitySelected(newFacility))

    composeRule.waitUntil(TIMEOUT_MILLIS) { assignedFacilityChanges.get() == 1 }
    assertThat(modelUpdates.last().assignedFacility?.uuid).isEqualTo(newFacility.uuid)
    composeRule.onNodeWithText(newFacility.name).assertDoesNotExist()

    composeRule.runOnIdle { visible = true }

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.assigned_facility_view_title)).assertIsDisplayed()
    composeRule.onNodeWithText(newFacility.name).assertIsDisplayed()
  }

  private fun waitForAssignedFacility(facilityUuid: UUID) {
    composeRule.waitUntil(TIMEOUT_MILLIS) {
      modelUpdates.any { it.assignedFacility?.uuid == facilityUuid }
    }
  }

  private fun setContent() {
    composeRule.setContent {
      SimpleTheme {
        AssignedFacilityCard(
            patientUuid = patientUuid,
            effectHandlerFactory = effectHandlerFactory,
            events = events,
            onModelUpdate = { modelUpdates.add(it) },
            onChangeClick = { changeClicks.incrementAndGet() },
            onAssignedFacilityChanged = { assignedFacilityChanges.incrementAndGet() },
            visible = visible
        )
      }
    }
  }

  companion object {
    private const val TIMEOUT_MILLIS = 5_000L
  }
}
