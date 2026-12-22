package org.simple.clinic.contactpatient.compose

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleInverseTheme
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.widgets.compose.PatientStatusView

const val CALL_PATIENT_AGREED_TO_VISIT_TEST_TAG = "CALL_PATIENT_AGREED_TO_VISIT"
const val CALL_PATIENT_REMIND_TO_CALL_LATER_TEST_TAG = "CALL_PATIENT_REMIND_TO_CALL_LATER"
const val CALL_PATIENT_REMOVE_FROM_OVERDUE_LIST_TEST_TAG = "CALL_PATIENT_REMOVE_FROM_OVERDUE_LIST"
const val CALL_PATIENT_NORMAL_CALL_TEST_TAG = "CALL_PATIENT_NORMAL_CALL"
const val CALL_PATIENT_SECURE_CALL_TEST_TAG = "CALL_PATIENT_SECURE_CALL"
const val CALL_PATIENT_NO_PHONE_NUMBER_TEST_TAG = "CALL_PATIENT_NO_PHONE_NUMBER"
const val CALL_PATIENT_DIED_STATUS_TEST_TAG = "CALL_PATIENT_DIED_STATUS"
const val CALL_PATIENT_CALL_RESULT_OUTCOME_TEST_TAG = "CALL_PATIENT_CALL_RESULT_OUTCOME"

private val viewLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Top,
    trim = LineHeightStyle.Trim.LastLineBottom
)

private fun TextStyle.withViewLineHeight() = copy(
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = viewLineHeightStyle
)

enum class CallResultOutcomeType {
  AgreedToVisit,
  RemindToCallLater,
  RemovedFromList
}

data class CallPatientViewState(
    val name: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val diagnosis: String = "",
    val registeredFacility: String? = null,
    val lastVisited: String? = null,
    @StringRes val registeredFacilityLabel: Int = R.string.contactpatient_patient_registered_at,
    @StringRes val resultOfCallLabel: Int = R.string.contactpatient_result_of_call,
    @StringRes val normalCallButtonText: Int = R.string.contactpatient_call_normal,
    val secureCallingSectionVisible: Boolean = false,
    val showPatientWithPhoneNumberLayout: Boolean = false,
    val showPatientWithNoPhoneNumberLayout: Boolean = false,
    val resultOfCallLabelVisible: Boolean = false,
    val agreedToVisitVisible: Boolean = false,
    val remindToCallLaterVisible: Boolean = false,
    val callResultsSeparatorVisible: Boolean = true,
    val removeFromOverdueListVisible: Boolean = false,
    val showPatientDiedStatus: Boolean = false,
    val callResultOutcomeVisible: Boolean = false,
    val callResultOutcomeType: CallResultOutcomeType? = null,
    val callResultOutcomeText: String = "",
    val callResultLastUpdatedDate: String = ""
)

@Composable
fun CallPatientView(
    state: CallPatientViewState,
    onAgreedToVisitClick: () -> Unit,
    onRemindToCallLaterClick: () -> Unit,
    onRemoveFromOverdueListClick: () -> Unit,
    onNormalCallClick: () -> Unit,
    onSecureCallClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val labelColor = SimpleTheme.colors.onSurface67

  Column(modifier = modifier.fillMaxWidth()) {
    if (state.callResultOutcomeVisible) {
      CallResultOutcomeCard(
          type = state.callResultOutcomeType,
          text = state.callResultOutcomeText,
          lastUpdatedDate = state.callResultLastUpdatedDate
      )
    }

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_24)
            ),
        text = state.name,
        style = SimpleTheme.typography.material.h6.withViewLineHeight(),
        color = SimpleTheme.colors.material.onSurface
    )

    if (state.showPatientWithNoPhoneNumberLayout) {
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  end = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_8)
              ),
          text = state.address,
          maxLines = 2,
          style = SimpleTheme.typography.material.body2.withViewLineHeight(),
          color = labelColor
      )
    }

    if (state.showPatientWithPhoneNumberLayout) {
      PatientDetailRow(
          label = stringResource(R.string.contactpatient_phone),
          value = state.phoneNumber
      )
    }

    PatientDetailRow(
        label = stringResource(R.string.contactpatient_dx),
        value = state.diagnosis
    )

    if (state.registeredFacility != null) {
      PatientDetailRow(
          label = stringResource(state.registeredFacilityLabel),
          value = state.registeredFacility
      )
    }

    if (state.lastVisited != null) {
      PatientDetailRow(
          label = stringResource(R.string.contactpatient_visited),
          value = state.lastVisited
      )
    }

    Divider(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_16)),
        color = SimpleTheme.colors.onSurface11
    )

    if (state.showPatientDiedStatus) {
      PatientStatusView(
          modifier = Modifier
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  end = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_16)
              )
              .testTag(CALL_PATIENT_DIED_STATUS_TEST_TAG),
          text = stringResource(R.string.patient_status_died),
          icon = painterResource(R.drawable.ic_patient_dead_24dp),
          textStyle = SimpleTheme.typography.body0Medium
      )
    }

    if (state.resultOfCallLabelVisible) {
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  end = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_16)
              ),
          text = stringResource(state.resultOfCallLabel).uppercase(),
          style = SimpleTheme.typography.tag.withViewLineHeight(),
          color = labelColor
      )
    }

    if (state.agreedToVisitVisible) {
      CallResultItem(
          modifier = Modifier
              .padding(top = dimensionResource(R.dimen.spacing_8))
              .testTag(CALL_PATIENT_AGREED_TO_VISIT_TEST_TAG),
          text = stringResource(R.string.contactpatient_agreed_to_visit),
          icon = R.drawable.ic_radio_button_unchecked_green,
          onClick = onAgreedToVisitClick
      )
    }

    if (state.remindToCallLaterVisible) {
      CallResultItem(
          modifier = Modifier.testTag(CALL_PATIENT_REMIND_TO_CALL_LATER_TEST_TAG),
          text = stringResource(R.string.contactpatient_remind_call_later),
          icon = R.drawable.ic_radio_button_unchecked_yellow,
          onClick = onRemindToCallLaterClick
      )
    }

    if (state.removeFromOverdueListVisible) {
      CallResultItem(
          modifier = Modifier.testTag(CALL_PATIENT_REMOVE_FROM_OVERDUE_LIST_TEST_TAG),
          text = stringResource(R.string.contactpatient_remove_from_list),
          icon = R.drawable.ic_radio_button_unchecked_red,
          onClick = onRemoveFromOverdueListClick
      )
    }

    if (state.callResultsSeparatorVisible) {
      Divider(
          modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_16)),
          color = SimpleTheme.colors.onSurface11
      )
    }

    if (state.showPatientWithPhoneNumberLayout) {
      Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_16)))

      if (state.secureCallingSectionVisible) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimensionResource(R.dimen.spacing_16),
                    end = dimensionResource(R.dimen.spacing_16)
                ),
            text = stringResource(R.string.contactpatient_help_text),
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.body2,
            color = labelColor
        )
      }

      CallButtons(
          normalCallButtonText = stringResource(state.normalCallButtonText),
          secureCallingSectionVisible = state.secureCallingSectionVisible,
          onNormalCallClick = onNormalCallClick,
          onSecureCallClick = onSecureCallClick
      )
    }

    if (state.showPatientWithNoPhoneNumberLayout) {
      NoPhoneNumberBottomView()
    }
  }
}

@Composable
private fun CallResultOutcomeCard(
    type: CallResultOutcomeType?,
    text: String,
    lastUpdatedDate: String,
) {
  val backgroundColor = when (type) {
    CallResultOutcomeType.AgreedToVisit -> colorResource(R.color.simple_green_100)
    CallResultOutcomeType.RemindToCallLater -> colorResource(R.color.simple_yellow_100)
    CallResultOutcomeType.RemovedFromList -> colorResource(R.color.simple_red_100)
    null -> SimpleTheme.colors.material.surface
  }
  val contentColor = when (type) {
    CallResultOutcomeType.AgreedToVisit -> colorResource(R.color.simple_green_600)
    CallResultOutcomeType.RemindToCallLater -> colorResource(R.color.simple_yellow_600)
    CallResultOutcomeType.RemovedFromList -> colorResource(R.color.simple_red_600)
    null -> SimpleTheme.colors.material.onSurface
  }
  val icon = when (type) {
    CallResultOutcomeType.AgreedToVisit -> R.drawable.ic_check_circle_outline
    CallResultOutcomeType.RemindToCallLater -> R.drawable.ic_access_alarm_24px
    CallResultOutcomeType.RemovedFromList -> R.drawable.ic_remove_circle_outline_24px
    null -> null
  }
  val strokeColor = if (type == null) Color.Transparent else contentColor

  Card(
      modifier = Modifier
          .fillMaxWidth()
          .padding(dimensionResource(R.dimen.spacing_16))
          .testTag(CALL_PATIENT_CALL_RESULT_OUTCOME_TEST_TAG),
      shape = RoundedCornerShape(dimensionResource(R.dimen.spacing_4)),
      elevation = dimensionResource(R.dimen.spacing_0),
      backgroundColor = backgroundColor,
      border = BorderStroke(dimensionResource(R.dimen.spacing_1), strokeColor)
  ) {
    Row(
        modifier = Modifier.padding(
            horizontal = dimensionResource(R.dimen.spacing_16),
            vertical = dimensionResource(R.dimen.spacing_12)
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
      if (icon != null) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = contentColor
        )
      }

      Column(
          modifier = Modifier
              .weight(1f)
              .padding(horizontal = dimensionResource(R.dimen.spacing_8))
      ) {
        Text(
            text = text,
            style = SimpleTheme.typography.material.subtitle2,
            color = contentColor
        )
        Text(
            modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_2)),
            text = lastUpdatedDate,
            style = SimpleTheme.typography.material.body2,
            color = contentColor
        )
      }
    }
  }
}

@Composable
private fun PatientDetailRow(
    label: String,
    value: String,
) {
  Row(
      modifier = Modifier
          .fillMaxWidth()
          .padding(
              start = dimensionResource(R.dimen.spacing_24),
              end = dimensionResource(R.dimen.spacing_24),
              top = dimensionResource(R.dimen.spacing_8)
          )
  ) {
    Text(
        text = label,
        maxLines = 1,
        style = SimpleTheme.typography.body2Bold.withViewLineHeight(),
        color = SimpleTheme.colors.onSurface67
    )
    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
    Text(
        modifier = Modifier.weight(1f),
        text = value,
        maxLines = 1,
        style = SimpleTheme.typography.material.body2.withViewLineHeight(),
        color = SimpleTheme.colors.onSurface67
    )
  }
}

@Composable
private fun CallResultItem(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .clickable(onClick = onClick)
          .padding(
              horizontal = dimensionResource(R.dimen.spacing_24),
              vertical = dimensionResource(R.dimen.spacing_8)
          ),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Image(
        painter = painterResource(icon),
        contentDescription = null
    )
    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
    Text(
        modifier = Modifier.weight(1f),
        text = text,
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.material.primary
    )
  }
}

@Composable
private fun CallButtons(
    normalCallButtonText: String,
    secureCallingSectionVisible: Boolean,
    onNormalCallClick: () -> Unit,
    onSecureCallClick: () -> Unit,
) {
  Row(
      modifier = Modifier
          .fillMaxWidth()
          .padding(
              start = dimensionResource(R.dimen.spacing_16),
              end = dimensionResource(R.dimen.spacing_16),
              top = if (secureCallingSectionVisible) dimensionResource(R.dimen.spacing_8) else dimensionResource(R.dimen.spacing_0),
              bottom = dimensionResource(R.dimen.spacing_12)
          ),
      horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_16))
  ) {
    SimpleInverseTheme {
      FilledButton(
          modifier = Modifier
              .weight(1f)
              .testTag(CALL_PATIENT_NORMAL_CALL_TEST_TAG),
          icon = {
            Icon(
                painter = painterResource(R.drawable.ic_call_24dp),
                contentDescription = null
            )
          },
          onClick = onNormalCallClick
      ) {
        Text(text = normalCallButtonText.uppercase())
      }
    }

    if (secureCallingSectionVisible) {
      FilledButton(
          modifier = Modifier
              .weight(1f)
              .testTag(CALL_PATIENT_SECURE_CALL_TEST_TAG),
          icon = {
            Icon(
                painter = painterResource(R.drawable.ic_call_24dp),
                contentDescription = null
            )
          },
          onClick = onSecureCallClick
      ) {
        Text(text = stringResource(R.string.contactpatient_call_secure).uppercase())
      }
    }
  }
}

@Composable
private fun NoPhoneNumberBottomView() {
  Box(
      modifier = Modifier
          .fillMaxWidth()
          .padding(top = dimensionResource(R.dimen.spacing_24))
          .height(dimensionResource(R.dimen.spacing_60))
          .background(SimpleTheme.colors.material.background)
          .testTag(CALL_PATIENT_NO_PHONE_NUMBER_TEST_TAG),
      contentAlignment = Alignment.Center
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Image(
          painter = painterResource(R.drawable.ic_contact_patient_bottom_sheet_no_phone_number),
          contentDescription = null
      )
      Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
      Text(
          text = stringResource(R.string.contactpatient_no_phone_number),
          style = SimpleTheme.typography.buttonBig,
          color = SimpleTheme.colors.onSurface67
      )
    }
  }
}

private val previewState = CallPatientViewState(
    name = "Anish Acharya, M, 43",
    phoneNumber = "9898989898",
    address = "House No. 14, Street No. 10/11, Guru Gobind Singh Nagar, Bhatinda",
    diagnosis = "Hypertension, Diabetes",
    registeredFacility = "CHC Bhatinda",
    lastVisited = "15-May-2021",
    showPatientWithPhoneNumberLayout = true,
    resultOfCallLabelVisible = true,
    agreedToVisitVisible = true,
    remindToCallLaterVisible = true,
    removeFromOverdueListVisible = true,
    callResultOutcomeVisible = true,
    callResultOutcomeType = CallResultOutcomeType.AgreedToVisit,
    callResultOutcomeText = "Agreed to visit",
    callResultLastUpdatedDate = "Saved 29-Mar-2022"
)

@Preview
@Composable
private fun CallPatientViewPreview() {
  SimpleTheme {
    Surface {
      CallPatientView(
          state = previewState.copy(
              secureCallingSectionVisible = true,
              normalCallButtonText = R.string.contactpatient_call_normal
          ),
          onAgreedToVisitClick = {},
          onRemindToCallLaterClick = {},
          onRemoveFromOverdueListClick = {},
          onNormalCallClick = {},
          onSecureCallClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun CallPatientViewNoPhoneNumberPreview() {
  SimpleTheme {
    Surface {
      CallPatientView(
          state = previewState.copy(
              showPatientWithPhoneNumberLayout = false,
              showPatientWithNoPhoneNumberLayout = true,
              remindToCallLaterVisible = false,
              callResultsSeparatorVisible = false,
              resultOfCallLabel = R.string.contactpatient_result,
              callResultOutcomeVisible = false
          ),
          onAgreedToVisitClick = {},
          onRemindToCallLaterClick = {},
          onRemoveFromOverdueListClick = {},
          onNormalCallClick = {},
          onSecureCallClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun CallPatientViewDiedPreview() {
  SimpleTheme {
    Surface {
      CallPatientView(
          state = previewState.copy(
              resultOfCallLabelVisible = false,
              agreedToVisitVisible = false,
              remindToCallLaterVisible = false,
              removeFromOverdueListVisible = false,
              callResultsSeparatorVisible = false,
              showPatientDiedStatus = true,
              callResultOutcomeVisible = false,
              normalCallButtonText = R.string.contactpatient_call
          ),
          onAgreedToVisitClick = {},
          onRemindToCallLaterClick = {},
          onRemoveFromOverdueListClick = {},
          onNormalCallClick = {},
          onSecureCallClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun CallPatientViewLongTextPreview() {
  SimpleTheme {
    Surface {
      CallPatientView(
          state = previewState.copy(
              name = "Anish Kumar Venkatanarasimharajuvaripeta Acharya, M, 43",
              diagnosis = "Hypertension, Diabetes, and a very long list of other conditions",
              registeredFacility = "Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe",
              secureCallingSectionVisible = true,
              callResultOutcomeType = CallResultOutcomeType.RemindToCallLater,
              callResultOutcomeText = "Remind to call later on 29-Mar-2022, after the patient returns from their village",
          ),
          onAgreedToVisitClick = {},
          onRemindToCallLaterClick = {},
          onRemoveFromOverdueListClick = {},
          onNormalCallClick = {},
          onSecureCallClick = {}
      )
    }
  }
}

@Preview(locale = "bn")
@Composable
private fun CallPatientViewBanglaPreview() {
  SimpleTheme {
    Surface {
      CallPatientView(
          state = previewState.copy(
              name = "অনিশ কুমার বেঙ্কটনারসিংহরাজুভারিপেটা আচার্য, পু, ৪৩",
              address = "বাড়ি নং ১৪, রাস্তা নং ১০/১১, গুরু গোবিন্দ সিং নগর, ভাটিন্ডা",
              diagnosis = "উচ্চ রক্তচাপ, ডায়াবেটিস",
              registeredFacility = "কমিউনিটি হেলথ সেন্টার কল্যাণ সুখা ধনৌলা বার্নালা জেলা হাসপাতাল",
              secureCallingSectionVisible = true,
              callResultOutcomeType = CallResultOutcomeType.RemindToCallLater,
              callResultOutcomeText = "পরে কল করার কথা মনে করিয়ে দিন",
              callResultLastUpdatedDate = "সংরক্ষিত ২৯-মার্চ-২০২২"
          ),
          onAgreedToVisitClick = {},
          onRemindToCallLaterClick = {},
          onRemoveFromOverdueListClick = {},
          onNormalCallClick = {},
          onSecureCallClick = {}
      )
    }
  }
}
