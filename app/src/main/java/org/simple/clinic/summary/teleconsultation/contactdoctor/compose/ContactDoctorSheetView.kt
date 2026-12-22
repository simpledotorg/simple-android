package org.simple.clinic.summary.teleconsultation.contactdoctor.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.teleconsultation.contactdoctor.DoctorListItem
import java.util.UUID
import org.simple.clinic.common.ui.components.SheetHeader

const val CONTACT_DOCTOR_TITLE_TEST_TAG = "CONTACT_DOCTOR_TITLE"

fun contactDoctorWhatsAppTestTag(doctorId: UUID) = "CONTACT_DOCTOR_WHATSAPP_$doctorId"

fun contactDoctorSmsTestTag(doctorId: UUID) = "CONTACT_DOCTOR_SMS_$doctorId"

@Composable
fun ContactDoctorSheetView(
    doctors: List<DoctorListItem>,
    onWhatsAppClick: (DoctorListItem) -> Unit,
    onSmsClick: (DoctorListItem) -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    SheetHeader(
        title = stringResource(R.string.contactdoctor_new_title),
        description = stringResource(R.string.contactdoctor_new_subtitle),
        descriptionColor = SimpleTheme.colors.onSurface67,
        titleTestTag = CONTACT_DOCTOR_TITLE_TEST_TAG
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false),
        contentPadding = PaddingValues(
            top = dimensionResource(R.dimen.spacing_16),
            bottom = dimensionResource(R.dimen.spacing_8)
        )
    ) {
      itemsIndexed(
          items = doctors,
          key = { _, doctor -> doctor.doctorId }
      ) { index, doctor ->
        DoctorItem(
            doctor = doctor,
            onWhatsAppClick = { onWhatsAppClick(doctor) },
            onSmsClick = { onSmsClick(doctor) }
        )

        if (index < doctors.lastIndex) {
          Divider(
              modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_16)),
              color = SimpleTheme.colors.onSurface11
          )
        }
      }
    }
  }
}

@Composable
private fun DoctorItem(
    doctor: DoctorListItem,
    onWhatsAppClick: () -> Unit,
    onSmsClick: () -> Unit,
) {
  Row(
      modifier = Modifier
          .fillMaxWidth()
          .padding(
              horizontal = dimensionResource(R.dimen.spacing_24),
              vertical = dimensionResource(R.dimen.spacing_8)
          ),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
          text = doctor.name,
          style = SimpleTheme.typography.body0Medium.withTextViewMetrics(),
          color = SimpleTheme.colors.material.onSurface
      )
      Text(
          text = doctor.number,
          style = SimpleTheme.typography.body2Numeric.withTextViewMetrics(),
          color = SimpleTheme.colors.onSurface67
      )
    }

    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

    CircularImageButton(
        modifier = Modifier.testTag(contactDoctorWhatsAppTestTag(doctor.doctorId)),
        iconRes = R.drawable.ic_whatsapp_circular,
        onClick = onWhatsAppClick
    )

    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_16)))

    CircularImageButton(
        modifier = Modifier.testTag(contactDoctorSmsTestTag(doctor.doctorId)),
        iconRes = R.drawable.ic_message_circular,
        onClick = onSmsClick
    )
  }
}

private fun TextStyle.withTextViewMetrics(): TextStyle = copy(
    lineHeight = TextUnit.Unspecified,
    platformStyle = PlatformTextStyle(includeFontPadding = true)
)

@Composable
private fun CircularImageButton(
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Image(
      modifier = modifier
          .clip(CircleShape)
          .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(bounded = false),
              onClick = onClick
          ),
      painter = painterResource(iconRes),
      contentDescription = null
  )
}

private val previewDoctors = listOf(
    DoctorListItem(
        doctorId = UUID.fromString("a1e8d2b6-5f5a-4d5e-9b3c-0e0b1f8d6c11"),
        name = "Dr Sunil Dhar",
        number = "+911111111111"
    ),
    DoctorListItem(
        doctorId = UUID.fromString("b2c1e3a4-6d7e-4f80-91a2-b3c4d5e6f701"),
        name = "Dr Manjeet Kaur",
        number = "+912222222222"
    )
)

@Preview
@Composable
private fun ContactDoctorSheetViewPreview() {
  SimpleTheme {
    Surface {
      ContactDoctorSheetView(
          doctors = previewDoctors,
          onWhatsAppClick = {},
          onSmsClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun ContactDoctorSheetViewLongTextPreview() {
  SimpleTheme {
    Surface {
      ContactDoctorSheetView(
          doctors = listOf(
              DoctorListItem(
                  doctorId = UUID.fromString("c3d2e1f0-7a8b-4c9d-8e0f-1a2b3c4d5e6f"),
                  name = "Dr Venkata Subrahmanya Lakshminarayana Chakravarthy Ramaswamy",
                  number = "+913333333333"
              )
          ) + previewDoctors,
          onWhatsAppClick = {},
          onSmsClick = {}
      )
    }
  }
}
