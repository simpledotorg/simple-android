package org.simple.clinic.contactpatient.compose

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.contactpatient.UiMode

const val CONTACT_PATIENT_PROGRESS_TEST_TAG = "CONTACT_PATIENT_PROGRESS"

private const val SHARED_AXIS_DURATION_MILLIS = 150

@Composable
fun ContactPatientSheetView(
    uiMode: UiMode?,
    showProgress: Boolean,
    callPatientViewState: CallPatientViewState,
    setAppointmentReminderViewState: SetAppointmentReminderViewState,
    onAgreedToVisitClick: () -> Unit,
    onRemindToCallLaterClick: () -> Unit,
    onRemoveFromOverdueListClick: () -> Unit,
    onNormalCallClick: () -> Unit,
    onSecureCallClick: () -> Unit,
    onPreviousReminderDateClick: () -> Unit,
    onNextReminderDateClick: () -> Unit,
    onAppointmentDateClick: () -> Unit,
    onSaveReminderClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Box(
      modifier = modifier.fillMaxWidth(),
      contentAlignment = Alignment.BottomCenter
  ) {
    AnimatedContent(
        targetState = uiMode,
        transitionSpec = {
          if (initialState == UiMode.CallPatient && targetState == UiMode.SetAppointmentReminder) {
            (fadeIn(tween(SHARED_AXIS_DURATION_MILLIS)) + scaleIn(tween(SHARED_AXIS_DURATION_MILLIS), initialScale = 0.8f))
                .togetherWith(fadeOut(tween(SHARED_AXIS_DURATION_MILLIS)) + scaleOut(tween(SHARED_AXIS_DURATION_MILLIS), targetScale = 1.1f))
          } else {
            EnterTransition.None togetherWith ExitTransition.None
          }
        },
        label = "ContactPatientUiMode"
    ) { mode ->
      when (mode) {
        UiMode.CallPatient -> CallPatientView(
            state = callPatientViewState,
            onAgreedToVisitClick = onAgreedToVisitClick,
            onRemindToCallLaterClick = onRemindToCallLaterClick,
            onRemoveFromOverdueListClick = onRemoveFromOverdueListClick,
            onNormalCallClick = onNormalCallClick,
            onSecureCallClick = onSecureCallClick
        )
        UiMode.SetAppointmentReminder -> SetAppointmentReminderView(
            state = setAppointmentReminderViewState,
            onPreviousDateClick = onPreviousReminderDateClick,
            onNextDateClick = onNextReminderDateClick,
            onChangeClick = onAppointmentDateClick,
            onDoneClick = onSaveReminderClick
        )
        null -> Box(modifier = Modifier.fillMaxWidth())
      }
    }

    if (showProgress) {
      CircularProgressIndicator(
          modifier = Modifier
              .align(Alignment.Center)
              .testTag(CONTACT_PATIENT_PROGRESS_TEST_TAG)
      )
    }
  }
}

@Preview
@Composable
private fun ContactPatientSheetViewLoadingPreview() {
  SimpleTheme {
    Surface {
      ContactPatientSheetView(
          uiMode = null,
          showProgress = true,
          callPatientViewState = CallPatientViewState(),
          setAppointmentReminderViewState = SetAppointmentReminderViewState(),
          onAgreedToVisitClick = {},
          onRemindToCallLaterClick = {},
          onRemoveFromOverdueListClick = {},
          onNormalCallClick = {},
          onSecureCallClick = {},
          onPreviousReminderDateClick = {},
          onNextReminderDateClick = {},
          onAppointmentDateClick = {},
          onSaveReminderClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun ContactPatientSheetViewCallPatientPreview() {
  SimpleTheme {
    Surface {
      ContactPatientSheetView(
          uiMode = UiMode.CallPatient,
          showProgress = false,
          callPatientViewState = CallPatientViewState(
              name = "Anish Acharya, M, 43",
              phoneNumber = "9898989898",
              diagnosis = "Hypertension",
              lastVisited = "15-May-2021",
              showPatientWithPhoneNumberLayout = true,
              callResultsSeparatorVisible = false,
              normalCallButtonText = R.string.contactpatient_call
          ),
          setAppointmentReminderViewState = SetAppointmentReminderViewState(),
          onAgreedToVisitClick = {},
          onRemindToCallLaterClick = {},
          onRemoveFromOverdueListClick = {},
          onNormalCallClick = {},
          onSecureCallClick = {},
          onPreviousReminderDateClick = {},
          onNextReminderDateClick = {},
          onAppointmentDateClick = {},
          onSaveReminderClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun ContactPatientSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      ContactPatientSheetView(
          uiMode = UiMode.CallPatient,
          showProgress = false,
          callPatientViewState = CallPatientViewState(
              name = "Anish Kumar Venkatanarasimharajuvaripeta Acharya, M, 43",
              address = "House No. 14, Street No. 10/11, Guru Gobind Singh Nagar, Near the old water tank, Bhatinda",
              diagnosis = "Hypertension, Diabetes",
              registeredFacility = "Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe",
              showPatientWithNoPhoneNumberLayout = true,
          ),
          setAppointmentReminderViewState = SetAppointmentReminderViewState(),
          onAgreedToVisitClick = {},
          onRemindToCallLaterClick = {},
          onRemoveFromOverdueListClick = {},
          onNormalCallClick = {},
          onSecureCallClick = {},
          onPreviousReminderDateClick = {},
          onNextReminderDateClick = {},
          onAppointmentDateClick = {},
          onSaveReminderClick = {}
      )
    }
  }
}

@Preview(locale = "bn")
@Composable
private fun ContactPatientSheetViewBanglaPreview() {
  SimpleTheme {
    Surface {
      ContactPatientSheetView(
          uiMode = UiMode.CallPatient,
          showProgress = false,
          callPatientViewState = CallPatientViewState(
              name = "অনিশ কুমার বেঙ্কটনারসিংহরাজুভারিপেটা আচার্য, পু, ৪৩",
              phoneNumber = "৯৮৯৮৯৮৯৮৯৮",
              diagnosis = "উচ্চ রক্তচাপ, ডায়াবেটিস",
              registeredFacility = "কমিউনিটি হেলথ সেন্টার কল্যাণ সুখা ধনৌলা বার্নালা জেলা হাসপাতাল",
              lastVisited = "১৫-মে-২০২১",
              showPatientWithPhoneNumberLayout = true,
              secureCallingSectionVisible = true,
              resultOfCallLabelVisible = true,
              agreedToVisitVisible = true,
              remindToCallLaterVisible = true,
              removeFromOverdueListVisible = true
          ),
          setAppointmentReminderViewState = SetAppointmentReminderViewState(),
          onAgreedToVisitClick = {},
          onRemindToCallLaterClick = {},
          onRemoveFromOverdueListClick = {},
          onNormalCallClick = {},
          onSecureCallClick = {},
          onPreviousReminderDateClick = {},
          onNextReminderDateClick = {},
          onAppointmentDateClick = {},
          onSaveReminderClick = {}
      )
    }
  }
}
