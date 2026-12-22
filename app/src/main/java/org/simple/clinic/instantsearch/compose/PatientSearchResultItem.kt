package org.simple.clinic.instantsearch.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.instantsearch.PatientSearchResultViewModel
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.PatientAddress
import org.simple.clinic.patient.PatientAgeDetails
import org.simple.clinic.patient.PatientStatus
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.patient.businessid.Identifier.IdentifierType.BpPassport
import org.simple.clinic.patient.displayIconRes
import org.simple.clinic.patient.displayLetterRes
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Composable
fun PatientSearchResultItem(
    model: PatientSearchResultViewModel,
    currentFacilityId: UUID,
    searchQuery: String?,
    age: Int,
    dateOfBirth: String?,
    onClick: (UUID) -> Unit,
    modifier: Modifier = Modifier,
) {
  val highlightColor = colorResource(org.simple.clinic.common.R.color.search_query_highlight)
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
              .padding(start = dimensionResource(R.dimen.spacing_16))
      ) {
        val nameAgeGender = stringResource(
            R.string.patientsummary_toolbar_title,
            model.fullName,
            stringResource(model.gender.displayLetterRes),
            age.toString()
        )
        Text(
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_4)),
            text = nameHighlight(nameAgeGender, model.fullName, searchQuery, highlightColor),
            style = SimpleTheme.typography.body0Medium.matchingTextViewHeight(),
            color = SimpleTheme.colors.material.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = model.address.completeAddress,
            style = SimpleTheme.typography.material.body2.matchingTextViewHeight(),
            color = SimpleTheme.colors.material.onSurface
        )

        if (model.phoneNumber != null) {
          LabelledValue(
              label = stringResource(R.string.patientsearchresults_item_phone_number),
              value = phoneNumberHighlight(model.phoneNumber, searchQuery, highlightColor),
              valueStyle = SimpleTheme.typography.body2Numeric,
              color = secondaryColor
          )
        }

        if (dateOfBirth != null) {
          LabelledValue(
              label = stringResource(R.string.patientsearchresults_item_birthdate),
              value = AnnotatedString(dateOfBirth),
              valueStyle = SimpleTheme.typography.material.body2,
              color = secondaryColor
          )
        }

        if (model.identifier != null && searchQuery != null) {
          LabelledValue(
              label = stringResource(model.identifier.displayTypeResId()),
              value = identifierHighlight(model.identifier, searchQuery, highlightColor),
              valueStyle = SimpleTheme.typography.material.body2,
              color = secondaryColor,
              singleLineValue = true
          )
        }

        val isAtCurrentFacility = currentFacilityId == model.assignedFacilityId
        if (!model.assignedFacilityName.isNullOrBlank() && !isAtCurrentFacility) {
          Text(
              modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_12)),
              text = model.assignedFacilityName,
              style = SimpleTheme.typography.material.body2.matchingTextViewHeight(),
              color = SimpleTheme.colors.material.error,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
        }

        if (model.isEligibleForReassignment) {
          FacilityReassignmentLabel()
        }

        if (model.status == PatientStatus.Dead) {
          PatientDiedLabel()
        }
      }
    }
  }
}

@Composable
private fun LabelledValue(
    label: String,
    value: AnnotatedString,
    valueStyle: TextStyle,
    color: Color,
    singleLineValue: Boolean = false,
) {
  Row(modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_12))) {
    Text(
        text = label,
        style = SimpleTheme.typography.body2Bold.matchingTextViewHeight(),
        color = color
    )
    Text(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_8)),
        text = value,
        style = valueStyle.matchingTextViewHeight(),
        color = color,
        maxLines = if (singleLineValue) 1 else Int.MAX_VALUE,
        overflow = if (singleLineValue) TextOverflow.Ellipsis else TextOverflow.Clip
    )
  }
}

@Composable
private fun FacilityReassignmentLabel() {
  val color = colorResource(org.simple.clinic.common.R.color.simple_green_500)
  Row(
      modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_12)),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
        modifier = Modifier.size(dimensionResource(R.dimen.spacing_16)),
        painter = painterResource(R.drawable.ic_facility_reassignment),
        contentDescription = null,
        tint = color
    )
    Text(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_4)),
        text = stringResource(R.string.patient_facility_reassignment),
        style = SimpleTheme.typography.material.body2.matchingTextViewHeight(),
        color = color
    )
  }
}

@Composable
private fun PatientDiedLabel() {
  Row(
      modifier = Modifier
          .padding(top = dimensionResource(R.dimen.spacing_12))
          .background(
              color = SimpleTheme.colors.material.error,
              shape = RoundedCornerShape(dimensionResource(R.dimen.spacing_4))
          )
          .padding(
              horizontal = dimensionResource(R.dimen.spacing_8),
              vertical = dimensionResource(R.dimen.spacing_2)
          ),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Image(
        painter = painterResource(R.drawable.ic_do_not_disturb_16dp),
        contentDescription = null
    )
    Text(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_4)),
        text = stringResource(R.string.patient_status_died),
        style = SimpleTheme.typography.material.body2.matchingTextViewHeight(),
        color = SimpleTheme.colors.material.onError
    )
  }
}

private fun nameHighlight(
    nameAgeGender: String,
    fullName: String,
    searchQuery: String?,
    highlightColor: Color
): AnnotatedString {
  val canHighlight = !searchQuery.isNullOrBlank() && fullName.contains(searchQuery, ignoreCase = true)
  if (!canHighlight) return AnnotatedString(nameAgeGender)

  val start = fullName.indexOf(searchQuery!!, ignoreCase = true)
  return highlight(nameAgeGender, start, start + searchQuery.length, highlightColor)
}

private fun phoneNumberHighlight(
    phoneNumber: String,
    searchQuery: String?,
    highlightColor: Color
): AnnotatedString {
  val canHighlight = !searchQuery.isNullOrBlank() && phoneNumber.contains(searchQuery)
  if (!canHighlight) return AnnotatedString(phoneNumber)

  val start = phoneNumber.indexOf(searchQuery!!)
  return highlight(phoneNumber, start, start + searchQuery.length, highlightColor)
}

private fun identifierHighlight(
    identifier: Identifier,
    searchQuery: String,
    highlightColor: Color
): AnnotatedString {
  val id = when (identifier.type) {
    BpPassport -> BpPassport.shortCode(identifier)
    else -> identifier.value
  }
  val start = id.indexOf(searchQuery, ignoreCase = true)
  if (start < 0) return AnnotatedString(id)

  return highlight(id, start, start + searchQuery.length, highlightColor)
}

private fun highlight(
    text: String,
    start: Int,
    end: Int,
    highlightColor: Color
) = buildAnnotatedString {
  append(text)
  addStyle(SpanStyle(background = highlightColor), start, end)
}

private val textViewLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.LastLineBottom
)

private fun TextStyle.matchingTextViewHeight() = copy(lineHeightStyle = textViewLineHeightStyle)

@Preview
@Composable
private fun PatientSearchResultItemPreview() {
  SimpleTheme {
    PatientSearchResultItem(
        model = previewSearchResult(),
        currentFacilityId = UUID.fromString("5f6a4f62-6b42-4c6a-9b44-3c3f6c1e2a10"),
        searchQuery = "ani",
        age = 43,
        dateOfBirth = "24-Mar-1975",
        onClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun PatientSearchResultItemLongTextPreview() {
  SimpleTheme {
    PatientSearchResultItem(
        model = previewSearchResult().copy(
            fullName = "Anisha Ramachandran Venkataraghavan Subramaniam",
            assignedFacilityName = "Upazila Health Complex, Sreemangal, Moulvibazar",
            isEligibleForReassignment = true,
            status = PatientStatus.Dead
        ),
        currentFacilityId = UUID.fromString("5f6a4f62-6b42-4c6a-9b44-3c3f6c1e2a10"),
        searchQuery = null,
        age = 43,
        dateOfBirth = null,
        onClick = {}
    )
  }
}

internal fun previewSearchResult() = PatientSearchResultViewModel(
    uuid = UUID.fromString("0e8b4c1a-7f61-4d0f-a33e-4e0a5f0c2b11"),
    fullName = "Anish Acharya",
    gender = Gender.Male,
    ageDetails = PatientAgeDetails(
        ageValue = null,
        ageUpdatedAt = null,
        dateOfBirth = LocalDate.parse("1975-03-24")
    ),
    address = PatientAddress(
        uuid = UUID.fromString("9d2c6a1e-4b7a-4f3e-8c55-2f1e9b0d7a22"),
        streetAddress = "House No. 14, Street No. 10/11",
        colonyOrVillage = "Guru Gobind Singh Nagar",
        district = "Bathinda",
        zone = null,
        state = "Punjab",
        country = "India",
        createdAt = Instant.parse("2020-01-01T00:00:00Z"),
        updatedAt = Instant.parse("2020-01-01T00:00:00Z"),
        deletedAt = null
    ),
    phoneNumber = "9876543210",
    identifier = null,
    assignedFacilityId = UUID.fromString("7a1d3e5f-2c4b-4e6a-9f8d-1b3c5e7a9d33"),
    assignedFacilityName = "PHC Obvious",
    status = PatientStatus.Active,
    isEligibleForReassignment = false
)
