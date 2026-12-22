package org.simple.clinic.appupdate.criticalupdatedialog.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.ContactType
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleRedTheme
import org.simple.clinic.common.ui.theme.SimpleTheme
import androidx.compose.material.Button as MaterialButton

const val CRITICAL_UPDATE_REASON_TEST_TAG = "CRITICAL_UPDATE_REASON"
const val CRITICAL_UPDATE_NOW_TEST_TAG = "CRITICAL_UPDATE_NOW"
const val CRITICAL_UPDATE_HELP_SECTION_TEST_TAG = "CRITICAL_UPDATE_HELP_SECTION"
const val CRITICAL_UPDATE_CONTACT_SUPPORT_TEST_TAG = "CRITICAL_UPDATE_CONTACT_SUPPORT"

private val DividerColor = Color(0xFFDADDE0)

sealed interface CriticalUpdateReason {

  data class AppStaleness(val months: Int) : CriticalUpdateReason

  data object Security : CriticalUpdateReason
}

data class SupportContact(
    val displayText: String,
    val contactType: ContactType
)

@Composable
fun CriticalAppUpdateDialogView(
    reason: CriticalUpdateReason?,
    supportContact: SupportContact?,
    onUpdateNowClick: () -> Unit,
    onContactSupportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(dimensionResource(R.dimen.spacing_24))
  ) {
    Image(
        painter = painterResource(R.drawable.ic_critical_update_dialog_icon),
        contentDescription = null
    )

    Text(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_24)),
        text = stringResource(R.string.critical_update_required_dialog_title),
        style = SimpleTheme.typography.body0Medium,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_16)),
        text = stringResource(R.string.critical_update_required_dialog_content),
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.onSurface67
    )

    if (reason != null) {
      val reasonText = when (reason) {
        is CriticalUpdateReason.AppStaleness -> stringResource(R.string.critical_update_required_reason, reason.months)
        CriticalUpdateReason.Security -> stringResource(R.string.critical_security_update_required_reason)
      }

      Text(
          modifier = Modifier
              .padding(top = dimensionResource(R.dimen.spacing_16))
              .testTag(CRITICAL_UPDATE_REASON_TEST_TAG),
          text = reasonText,
          style = SimpleTheme.typography.material.body1,
          color = SimpleTheme.colors.material.error
      )
    }

    SimpleRedTheme {
      FilledButton(
          modifier = Modifier
              .fillMaxWidth()
              .padding(top = dimensionResource(R.dimen.spacing_32))
              .testTag(CRITICAL_UPDATE_NOW_TEST_TAG),
          onClick = onUpdateNowClick
      ) {
        Text(text = stringResource(R.string.critical_update_required_dialog_update_button_text).uppercase())
      }
    }

    if (supportContact != null) {
      HelpSection(
          supportContact = supportContact,
          onContactSupportClick = onContactSupportClick
      )
    }
  }
}

@Composable
private fun HelpSection(
    supportContact: SupportContact,
    onContactSupportClick: () -> Unit,
) {
  Column(modifier = Modifier.testTag(CRITICAL_UPDATE_HELP_SECTION_TEST_TAG)) {
    Box(
        modifier = Modifier
            .padding(top = dimensionResource(R.dimen.spacing_24))
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.spacing_1))
            .background(DividerColor)
    )

    Text(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_24)),
        text = stringResource(R.string.critical_update_required_dialog_help_section_title),
        style = SimpleTheme.typography.body0Medium,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_16)),
        text = stringResource(R.string.critical_update_required_dialog_help_section_content),
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.onSurface67
    )

    ContactSupportButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_16))
            .testTag(CRITICAL_UPDATE_CONTACT_SUPPORT_TEST_TAG),
        supportContact = supportContact,
        onClick = onContactSupportClick
    )
  }
}

@Composable
private fun ContactSupportButton(
    supportContact: SupportContact,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val (backgroundColor, contentColor, icon) = when (supportContact.contactType) {
    ContactType.WhatsApp -> Triple(R.color.simple_green_100, R.color.simple_green_500, R.drawable.ic_whatsapp_logo)
    ContactType.Telegram -> Triple(R.color.simple_light_blue_100, R.color.simple_light_blue_500, R.drawable.ic_telegram_logo)
    is ContactType.Unknown -> Triple(R.color.simple_light_blue_100, R.color.simple_light_blue_500, null)
  }

  MaterialButton(
      modifier = modifier.heightIn(min = dimensionResource(R.dimen.spacing_48)),
      onClick = onClick,
      colors = ButtonDefaults.buttonColors(
          backgroundColor = colorResource(backgroundColor),
          contentColor = colorResource(contentColor)
      )
  ) {
    if (icon != null) {
      Icon(
          modifier = Modifier.padding(end = dimensionResource(R.dimen.spacing_8)),
          painter = painterResource(icon),
          contentDescription = null,
          tint = Color.Unspecified
      )
    }
    Text(
        text = supportContact.displayText.uppercase(),
        style = SimpleTheme.typography.buttonBig
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun CriticalAppUpdateDialogViewPreview() {
  SimpleTheme {
    CriticalAppUpdateDialogView(
        reason = CriticalUpdateReason.AppStaleness(months = 6),
        supportContact = SupportContact(displayText = "+91 98765 43210", contactType = ContactType.WhatsApp),
        onUpdateNowClick = {},
        onContactSupportClick = {}
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun CriticalAppUpdateDialogViewWithoutHelpPreview() {
  SimpleTheme {
    CriticalAppUpdateDialogView(
        reason = CriticalUpdateReason.Security,
        supportContact = null,
        onUpdateNowClick = {},
        onContactSupportClick = {}
    )
  }
}

@Preview(showBackground = true, locale = "bn-rBD")
@Composable
private fun CriticalAppUpdateDialogViewLongTextPreview() {
  SimpleTheme {
    CriticalAppUpdateDialogView(
        reason = CriticalUpdateReason.AppStaleness(months = 11),
        supportContact = SupportContact(
            displayText = "Simple Support Team Telegram Channel For Bangladesh",
            contactType = ContactType.Telegram
        ),
        onUpdateNowClick = {},
        onContactSupportClick = {}
    )
  }
}
