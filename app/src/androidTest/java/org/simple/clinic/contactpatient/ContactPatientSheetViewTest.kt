package org.simple.clinic.contactpatient

import androidx.activity.ComponentActivity
import androidx.annotation.ColorRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.contactpatient.compose.CALL_PATIENT_AGREED_TO_VISIT_TEST_TAG
import org.simple.clinic.contactpatient.compose.CALL_PATIENT_CALL_RESULT_OUTCOME_TEST_TAG
import org.simple.clinic.contactpatient.compose.CALL_PATIENT_DIED_STATUS_TEST_TAG
import org.simple.clinic.contactpatient.compose.CALL_PATIENT_NORMAL_CALL_TEST_TAG
import org.simple.clinic.contactpatient.compose.CALL_PATIENT_NO_PHONE_NUMBER_TEST_TAG
import org.simple.clinic.contactpatient.compose.CALL_PATIENT_REMIND_TO_CALL_LATER_TEST_TAG
import org.simple.clinic.contactpatient.compose.CALL_PATIENT_REMOVE_FROM_OVERDUE_LIST_TEST_TAG
import org.simple.clinic.contactpatient.compose.CALL_PATIENT_SECURE_CALL_TEST_TAG
import org.simple.clinic.contactpatient.compose.CONTACT_PATIENT_PROGRESS_TEST_TAG
import org.simple.clinic.contactpatient.compose.CallResultOutcomeType
import org.simple.clinic.contactpatient.compose.CallPatientViewState
import org.simple.clinic.contactpatient.compose.ContactPatientSheetView
import org.simple.clinic.contactpatient.compose.SET_APPOINTMENT_REMINDER_CHANGE_TEST_TAG
import org.simple.clinic.contactpatient.compose.SET_APPOINTMENT_REMINDER_DONE_TEST_TAG
import org.simple.clinic.contactpatient.compose.SET_APPOINTMENT_REMINDER_NEXT_DATE_TEST_TAG
import org.simple.clinic.contactpatient.compose.SET_APPOINTMENT_REMINDER_PREVIOUS_DATE_TEST_TAG
import org.simple.clinic.contactpatient.compose.SetAppointmentReminderViewState

class ContactPatientSheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val clicks = mutableListOf<String>()

  private val patientWithPhoneNumberAndAppointment = CallPatientViewState(
      name = "Anish Acharya, M, 43",
      phoneNumber = "9898989898",
      diagnosis = "Hypertension",
      showPatientWithPhoneNumberLayout = true,
      resultOfCallLabelVisible = true,
      agreedToVisitVisible = true,
      remindToCallLaterVisible = true,
      removeFromOverdueListVisible = true
  )

  @Test
  fun theProgressIndicatorShouldBeShownWhileLoading() {
    setContent(uiMode = null, showProgress = true)

    composeRule.onNodeWithTag(CONTACT_PATIENT_PROGRESS_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun thePatientDetailsShouldBeShown() {
    setContent(callPatientViewState = patientWithPhoneNumberAndAppointment)

    composeRule.onNodeWithText("Anish Acharya, M, 43").assertIsDisplayed()
    composeRule.onNodeWithText("9898989898").assertIsDisplayed()
    composeRule.onNodeWithText("Hypertension").assertIsDisplayed()
  }

  @Test
  fun clickingOnTheCallResultsShouldNotifyTheirCallbacks() {
    setContent(callPatientViewState = patientWithPhoneNumberAndAppointment)

    composeRule.onNodeWithTag(CALL_PATIENT_AGREED_TO_VISIT_TEST_TAG).performClick()
    composeRule.onNodeWithTag(CALL_PATIENT_REMIND_TO_CALL_LATER_TEST_TAG).performClick()
    composeRule.onNodeWithTag(CALL_PATIENT_REMOVE_FROM_OVERDUE_LIST_TEST_TAG).performClick()

    assertThat(clicks).containsExactly("agreed", "remind", "remove").inOrder()
  }

  @Test
  fun clickingOnTheCallButtonsShouldNotifyTheirCallbacks() {
    setContent(callPatientViewState = patientWithPhoneNumberAndAppointment.copy(secureCallingSectionVisible = true))

    composeRule.onNodeWithTag(CALL_PATIENT_NORMAL_CALL_TEST_TAG).performClick()
    composeRule.onNodeWithTag(CALL_PATIENT_SECURE_CALL_TEST_TAG).performClick()

    assertThat(clicks).containsExactly("normal", "secure").inOrder()
  }

  @Test
  fun theSecureCallButtonShouldNotBeShownWhenSecureCallingIsDisabled() {
    setContent(callPatientViewState = patientWithPhoneNumberAndAppointment.copy(
        secureCallingSectionVisible = false,
        normalCallButtonText = R.string.contactpatient_call
    ))

    composeRule.onNodeWithTag(CALL_PATIENT_SECURE_CALL_TEST_TAG).assertDoesNotExist()
    val callText = composeRule.activity.getString(R.string.contactpatient_call).uppercase()
    composeRule.onNodeWithText(callText).assertIsDisplayed()
  }

  @Test
  fun theNoPhoneNumberMessageShouldBeShownForPatientsWithoutAPhoneNumber() {
    setContent(callPatientViewState = CallPatientViewState(
        name = "Anish Acharya, M, 43",
        address = "Guru Gobind Singh Nagar, Bhatinda",
        showPatientWithNoPhoneNumberLayout = true
    ))

    composeRule.onNodeWithTag(CALL_PATIENT_NO_PHONE_NUMBER_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText("Guru Gobind Singh Nagar, Bhatinda").assertIsDisplayed()
    composeRule.onNodeWithTag(CALL_PATIENT_NORMAL_CALL_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theDiedStatusShouldBeShownForDeadPatients() {
    setContent(callPatientViewState = patientWithPhoneNumberAndAppointment.copy(showPatientDiedStatus = true))

    composeRule.onNodeWithTag(CALL_PATIENT_DIED_STATUS_TEST_TAG).assertIsDisplayed()
  }

  @Test
  fun clickingOnTheReminderControlsShouldNotifyTheirCallbacks() {
    setContent(
        uiMode = UiMode.SetAppointmentReminder,
        setAppointmentReminderViewState = SetAppointmentReminderViewState(
            selectedAppointmentRelativeDate = "4 weeks",
            selectedAppointmentActualDate = "11-Nov-2019"
        )
    )

    composeRule.onNodeWithText("4 weeks").assertIsDisplayed()
    composeRule.onNodeWithText("11-Nov-2019").assertIsDisplayed()

    composeRule.onNodeWithTag(SET_APPOINTMENT_REMINDER_PREVIOUS_DATE_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SET_APPOINTMENT_REMINDER_NEXT_DATE_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SET_APPOINTMENT_REMINDER_CHANGE_TEST_TAG).performClick()
    composeRule.onNodeWithTag(SET_APPOINTMENT_REMINDER_DONE_TEST_TAG).performClick()

    assertThat(clicks).containsExactly("previous", "next", "change", "done").inOrder()
  }

  @Test
  fun disabledReminderDateSteppersShouldNotBeClickable() {
    setContent(
        uiMode = UiMode.SetAppointmentReminder,
        setAppointmentReminderViewState = SetAppointmentReminderViewState(
            previousDateStepperEnabled = false,
            nextDateStepperEnabled = true
        )
    )

    composeRule.onNodeWithTag(SET_APPOINTMENT_REMINDER_PREVIOUS_DATE_TEST_TAG).assertIsNotEnabled()
    composeRule.onNodeWithTag(SET_APPOINTMENT_REMINDER_NEXT_DATE_TEST_TAG).assertIsEnabled()
  }

  @Test
  fun theAgreedToVisitCallResultShouldBeShownWithItsLastUpdatedDate() {
    assertCallResultOutcomeIsShown(
        type = CallResultOutcomeType.AgreedToVisit,
        text = "Agreed to visit",
        backgroundColor = R.color.simple_green_100
    )
  }

  @Test
  fun theRemindToCallLaterCallResultShouldBeShownWithItsLastUpdatedDate() {
    assertCallResultOutcomeIsShown(
        type = CallResultOutcomeType.RemindToCallLater,
        text = "Remind to call on 12-Jun-2026",
        backgroundColor = R.color.simple_yellow_100
    )
  }

  @Test
  fun theRemovedFromListCallResultShouldBeShownWithItsLastUpdatedDate() {
    assertCallResultOutcomeIsShown(
        type = CallResultOutcomeType.RemovedFromList,
        text = "Removed from list: Moved to private",
        backgroundColor = R.color.simple_red_100
    )
  }

  @Test
  fun theCallResultShouldNotBeShownWhenItIsHidden() {
    setContent(callPatientViewState = patientWithPhoneNumberAndAppointment.copy(callResultOutcomeVisible = false))

    composeRule.onNodeWithTag(CALL_PATIENT_CALL_RESULT_OUTCOME_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun theResultOfCallLabelShouldBeShown() {
    setContent(
        callPatientViewState = patientWithPhoneNumberAndAppointment.copy(resultOfCallLabel = R.string.contactpatient_result_of_call)
    )

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.contactpatient_result_of_call).uppercase()).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.contactpatient_result).uppercase()).assertDoesNotExist()
  }

  @Test
  fun theResultLabelShouldBeShown() {
    setContent(
        callPatientViewState = patientWithPhoneNumberAndAppointment.copy(resultOfCallLabel = R.string.contactpatient_result)
    )

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.contactpatient_result).uppercase()).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.contactpatient_result_of_call).uppercase()).assertDoesNotExist()
  }

  @Test
  fun theResultOfCallLabelShouldNotBeShownWhenItIsHidden() {
    setContent(callPatientViewState = patientWithPhoneNumberAndAppointment.copy(resultOfCallLabelVisible = false))

    composeRule.onNodeWithText(composeRule.activity.getString(R.string.contactpatient_result_of_call).uppercase()).assertDoesNotExist()
  }

  private fun assertCallResultOutcomeIsShown(
      type: CallResultOutcomeType,
      text: String,
      @ColorRes backgroundColor: Int
  ) {
    setContent(
        callPatientViewState = patientWithPhoneNumberAndAppointment.copy(
            callResultOutcomeVisible = true,
            callResultOutcomeType = type,
            callResultOutcomeText = text,
            callResultLastUpdatedDate = "Saved on 10-Jun-2026"
        )
    )

    composeRule.onNodeWithTag(CALL_PATIENT_CALL_RESULT_OUTCOME_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(text).assertIsDisplayed()
    composeRule.onNodeWithText("Saved on 10-Jun-2026").assertIsDisplayed()

    val expectedBackground = Color(ContextCompat.getColor(composeRule.activity, backgroundColor))
    val pixels = composeRule.onNodeWithTag(CALL_PATIENT_CALL_RESULT_OUTCOME_TEST_TAG).captureToImage().toPixelMap()
    val insetFromEnd = with(composeRule.density) { 8.dp.roundToPx() }
    val backgroundPixel = pixels[pixels.width - insetFromEnd, pixels.height / 2]
    assertThat(backgroundPixel).isEqualTo(expectedBackground)
  }

  private fun setContent(
      uiMode: UiMode? = UiMode.CallPatient,
      showProgress: Boolean = false,
      callPatientViewState: CallPatientViewState = CallPatientViewState(),
      setAppointmentReminderViewState: SetAppointmentReminderViewState = SetAppointmentReminderViewState()
  ) {
    composeRule.setContent {
      SimpleTheme {
        ContactPatientSheetView(
            uiMode = uiMode,
            showProgress = showProgress,
            callPatientViewState = callPatientViewState,
            setAppointmentReminderViewState = setAppointmentReminderViewState,
            onAgreedToVisitClick = { clicks.add("agreed") },
            onRemindToCallLaterClick = { clicks.add("remind") },
            onRemoveFromOverdueListClick = { clicks.add("remove") },
            onNormalCallClick = { clicks.add("normal") },
            onSecureCallClick = { clicks.add("secure") },
            onPreviousReminderDateClick = { clicks.add("previous") },
            onNextReminderDateClick = { clicks.add("next") },
            onAppointmentDateClick = { clicks.add("change") },
            onSaveReminderClick = { clicks.add("done") }
        )
      }
    }
  }
}
