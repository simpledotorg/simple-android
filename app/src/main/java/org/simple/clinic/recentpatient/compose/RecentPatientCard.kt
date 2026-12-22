package org.simple.clinic.recentpatient.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.displayIconRes
import org.simple.clinic.recentpatient.RecentPatientUiModel
import org.simple.clinic.util.RealUserClock
import org.simple.clinic.util.toLocalDateAtZone
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID

@Composable
fun RecentPatientCard(
    model: RecentPatientUiModel,
    onClick: (UUID) -> Unit,
    modifier: Modifier = Modifier,
) {
  val green = colorResource(org.simple.clinic.common.R.color.simple_green_500)
  val secondaryColor = SimpleTheme.colors.onSurface67

  Card(
      modifier = modifier
          .fillMaxWidth()
          .clickable { onClick(model.uuid) }
  ) {
    Row(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_16))) {
      Image(
          painter = painterResource(model.gender.displayIconRes),
          contentDescription = null
      )

      Column(
          modifier = Modifier
              .weight(1f)
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_16)
              )
      ) {
        Text(
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_4)),
            text = stringResource(R.string.patients_recentpatients_nameage, model.name, model.age.toString()),
            style = SimpleTheme.typography.material.subtitle1.matchingTextViewHeight(),
            color = SimpleTheme.colors.material.primary
        )

        val statusText = statusText(model)
        if (statusText != null) {
          Text(
              modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_12)),
              text = statusText,
              style = SimpleTheme.typography.material.body2.matchingTextViewHeight(),
              color = green
          )
        }

        if (model.isEligibleForReassignment) {
          Row(
              modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_12)),
              verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
                modifier = Modifier.size(dimensionResource(R.dimen.spacing_16)),
                painter = painterResource(R.drawable.ic_facility_reassignment),
                contentDescription = null,
                tint = green
            )
            Text(
                modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_4)),
                text = stringResource(R.string.patient_facility_reassignment),
                style = SimpleTheme.typography.material.body2.matchingTextViewHeight(),
                color = green
            )
          }
        }

        Row {
          Text(
              modifier = Modifier.alignByBaseline(),
              text = stringResource(R.string.recent_patients_itemview_last_seen).uppercase(),
              style = SimpleTheme.typography.tag.matchingTextViewHeight(),
              color = secondaryColor
          )
          Text(
              modifier = Modifier.alignByBaseline(),
              text = model.dateFormatter.format(model.updatedAt.toLocalDateAtZone(model.clock.zone)),
              style = SimpleTheme.typography.material.body2.matchingTextViewHeight(),
              color = secondaryColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

@Composable
private fun statusText(model: RecentPatientUiModel): String? {
  return when {
    model.isSuspectedForHypertension && model.isSuspectedForDiabetes ->
      stringResource(R.string.recent_patients_itemview_suspected_for_hypertension_and_diabetes)

    model.isSuspectedForHypertension ->
      stringResource(R.string.recent_patients_itemview_suspected_for_hypertension)

    model.isSuspectedForDiabetes ->
      stringResource(R.string.recent_patients_itemview_suspected_for_diabetes)

    model.isNewRegistration ->
      stringResource(R.string.recent_patients_itemview_new_registration)

    else -> null
  }
}

private val textViewLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.LastLineBottom
)

private fun TextStyle.matchingTextViewHeight() = copy(lineHeightStyle = textViewLineHeightStyle)

@Preview
@Composable
private fun RecentPatientCardPreview() {
  SimpleTheme {
    RecentPatientCard(
        model = previewRecentPatientUiModel(),
        onClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun RecentPatientCardLongTextPreview() {
  SimpleTheme {
    RecentPatientCard(
        model = previewRecentPatientUiModel(
            name = "Anisha Ramachandran Venkataraghavan Subramaniam",
            isNewRegistration = false,
            isEligibleForReassignment = true,
            isSuspectedForHypertension = true,
            isSuspectedForDiabetes = true
        ),
        onClick = {}
    )
  }
}

internal fun previewRecentPatientUiModel(
    uuid: UUID = UUID.fromString("b2a0a0e4-3e8c-4f7e-9c79-3a1f0f6b2c11"),
    name: String = "Anish Acharya",
    isNewRegistration: Boolean = true,
    isEligibleForReassignment: Boolean = false,
    isSuspectedForHypertension: Boolean = false,
    isSuspectedForDiabetes: Boolean = false,
) = RecentPatientUiModel(
    uuid = uuid,
    name = name,
    age = 43,
    gender = Gender.Male,
    updatedAt = Instant.parse("2026-12-01T10:00:00Z"),
    dateFormatter = DateTimeFormatter.ofPattern("d-MMM-yyyy"),
    clock = RealUserClock(ZoneOffset.UTC),
    isNewRegistration = isNewRegistration,
    isEligibleForReassignment = isEligibleForReassignment,
    isSuspectedForHypertension = isSuspectedForHypertension,
    isSuspectedForDiabetes = isSuspectedForDiabetes
)
