package org.simple.clinic.home.patients.compose

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.ButtonSize
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.theme.SimpleInverseTheme
import org.simple.clinic.common.ui.theme.SimpleRedTheme
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.TextButton
import androidx.compose.foundation.layout.defaultMinSize
import org.simple.clinic.common.ui.components.ErrorText

const val SEARCH_PATIENTS_BUTTON_TEST_TAG = "PATIENTS_TAB_SEARCH_PATIENTS_BUTTON"
const val SCAN_SIMPLE_CARD_BUTTON_TEST_TAG = "PATIENTS_TAB_SCAN_SIMPLE_CARD_BUTTON"
const val HOME_ILLUSTRATION_TEST_TAG = "PATIENTS_TAB_HOME_ILLUSTRATION"
const val APP_UPDATE_CARD_TEST_TAG = "PATIENTS_TAB_APP_UPDATE_CARD"
const val UPDATE_NOW_BUTTON_TEST_TAG = "PATIENTS_TAB_UPDATE_NOW_BUTTON"
const val DRUG_STOCK_REMINDER_CARD_TEST_TAG = "PATIENTS_TAB_DRUG_STOCK_REMINDER_CARD"
const val ENTER_DRUG_STOCK_BUTTON_TEST_TAG = "PATIENTS_TAB_ENTER_DRUG_STOCK_BUTTON"
const val USER_STATUS_AWAITING_APPROVAL_TEST_TAG = "PATIENTS_TAB_USER_STATUS_AWAITING_APPROVAL"
const val USER_STATUS_APPROVED_TEST_TAG = "PATIENTS_TAB_USER_STATUS_APPROVED"
const val USER_STATUS_AWAITING_SMS_VERIFICATION_TEST_TAG = "PATIENTS_TAB_USER_STATUS_AWAITING_SMS_VERIFICATION"
const val DISMISS_APPROVED_STATUS_BUTTON_TEST_TAG = "PATIENTS_TAB_DISMISS_APPROVED_STATUS_BUTTON"
const val ENTER_CODE_BUTTON_TEST_TAG = "enterCodeButton"

private const val USER_STATUS_ANIMATION_DURATION_MILLIS = 250

sealed interface PatientsTabHomeCard {
  data class Illustration(@DrawableRes val illustrationRes: Int) : PatientsTabHomeCard
  data object CriticalAppUpdate : PatientsTabHomeCard
  data class DrugStockReminder(val previousMonthAndYear: String) : PatientsTabHomeCard
}

enum class PatientsTabUserStatus {
  Hidden,
  AwaitingApproval,
  Approved,
  AwaitingSmsVerification
}

@Composable
fun PatientsTabScreenView(
    homeCard: PatientsTabHomeCard?,
    appStalenessInMonths: Int?,
    showSyncIndicator: Boolean,
    userStatus: PatientsTabUserStatus,
    onSearchPatientsClick: () -> Unit,
    onScanSimpleCardClick: () -> Unit,
    onUpdateNowClick: () -> Unit,
    onEnterDrugStockClick: () -> Unit,
    onDismissApprovedStatusClick: () -> Unit,
    onEnterCodeClick: () -> Unit,
    modifier: Modifier = Modifier,
    syncIndicator: @Composable () -> Unit = {},
    links: @Composable () -> Unit = {},
    recentPatients: @Composable () -> Unit = {},
) {
  val backgroundColor = SimpleTheme.colors.material.background

  Box(modifier = modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
      OutlinedButton(
          modifier = Modifier
              .testTag(SEARCH_PATIENTS_BUTTON_TEST_TAG)
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_16)
              ),
          buttonSize = ButtonSize.Big,
          icon = {
            Icon(
                painter = painterResource(R.drawable.ic_search_24dp),
                contentDescription = null
            )
          },
          onClick = onSearchPatientsClick
      ) {
        Text(
            text = stringResource(R.string.home_search_patient_name_phone),
            style = SimpleTheme.typography.body0
        )
      }

      FilledButton(
          modifier = Modifier
              .testTag(SCAN_SIMPLE_CARD_BUTTON_TEST_TAG)
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_16)
              ),
          buttonSize = ButtonSize.Big,
          icon = {
            Icon(
                painter = painterResource(R.drawable.patient_id_card),
                contentDescription = null
            )
          },
          onClick = onScanSimpleCardClick
      ) {
        Text(text = stringResource(R.string.patients_scan_simple_card).uppercase())
      }

      when (homeCard) {
        is PatientsTabHomeCard.Illustration -> HomeIllustration(
            modifier = Modifier.testTag(HOME_ILLUSTRATION_TEST_TAG),
            illustrationRes = homeCard.illustrationRes
        )
        PatientsTabHomeCard.CriticalAppUpdate -> AppUpdateCard(
            appStalenessInMonths = appStalenessInMonths,
            onUpdateNowClick = onUpdateNowClick
        )
        is PatientsTabHomeCard.DrugStockReminder -> DrugStockReminderCard(
            previousMonthAndYear = homeCard.previousMonthAndYear,
            onEnterDrugStockClick = onEnterDrugStockClick
        )
        null -> HomeIllustration(
            modifier = Modifier.alpha(0f),
            illustrationRes = R.drawable.illustration_homescreen_default
        )
      }

      Column(
          modifier = Modifier
              .fillMaxWidth()
              .background(backgroundColor)
              .padding(horizontal = dimensionResource(R.dimen.spacing_8))
      ) {
        if (showSyncIndicator) {
          Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
            syncIndicator()
          }
        }

        links()

        Text(
            modifier = Modifier
                .padding(vertical = dimensionResource(R.dimen.spacing_2))
                .padding(dimensionResource(R.dimen.spacing_8)),
            text = stringResource(R.string.patients_recentpatients_title).uppercase(),
            style = SimpleTheme.typography.tag,
            color = SimpleTheme.colors.onSurface67
        )
      }

      Box(
          modifier = Modifier
              .fillMaxWidth()
              .background(backgroundColor)
              .padding(
                  top = dimensionResource(R.dimen.spacing_8),
                  bottom = dimensionResource(R.dimen.spacing_16)
              )
      ) {
        recentPatients()
      }
    }

    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
    ) {
      AnimatedContent(
          targetState = userStatus,
          transitionSpec = {
            val animationSpec = tween<IntOffset>(
                durationMillis = USER_STATUS_ANIMATION_DURATION_MILLIS,
                easing = FastOutSlowInEasing
            )
            slideInVertically(animationSpec) { it } togetherWith slideOutVertically(animationSpec) { it }
          },
          contentAlignment = Alignment.BottomCenter,
          label = "UserStatus"
      ) { status ->
        UserStatus(
            userStatus = status,
            onDismissApprovedStatusClick = onDismissApprovedStatusClick,
            onEnterCodeClick = onEnterCodeClick
        )
      }
    }
  }
}

@Composable
private fun HomeIllustration(
    @DrawableRes illustrationRes: Int,
    modifier: Modifier = Modifier,
) {
  Image(
      modifier = modifier
          .fillMaxWidth()
          .padding(top = dimensionResource(R.dimen.spacing_16)),
      painter = painterResource(illustrationRes),
      contentDescription = null,
      contentScale = ContentScale.FillWidth
  )
}

@Composable
private fun HomeCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    extraContent: @Composable () -> Unit = {},
    button: @Composable () -> Unit,
) {
  Card(
      modifier = modifier
          .fillMaxWidth()
          .padding(dimensionResource(R.dimen.spacing_16)),
      shape = RoundedCornerShape(dimensionResource(R.dimen.spacing_4)),
      elevation = dimensionResource(R.dimen.spacing_0)
  ) {
    Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_16))) {
      Row {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = dimensionResource(R.dimen.spacing_16))
        ) {
          Text(
              text = title,
              style = SimpleTheme.typography.subtitle1Medium,
              color = SimpleTheme.colors.material.onSurface
          )
          Text(
              modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)),
              text = subtitle,
              style = SimpleTheme.typography.material.body2,
              color = SimpleTheme.colors.onSurface67
          )
          extraContent()
        }

        Image(
            painter = painterResource(iconRes),
            contentDescription = null
        )
      }

      Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_16)))

      button()
    }
  }
}

@Composable
private fun AppUpdateCard(
    appStalenessInMonths: Int?,
    onUpdateNowClick: () -> Unit,
) {
  HomeCard(
      modifier = Modifier.testTag(APP_UPDATE_CARD_TEST_TAG),
      title = stringResource(R.string.critical_update_required_card_title),
      subtitle = stringResource(R.string.critical_update_required_card_content),
      iconRes = R.drawable.ic_critical_update_dialog_icon,
      extraContent = {
        if (appStalenessInMonths != null) {
          ErrorText(
              modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)),
              text = stringResource(R.string.update_required_reason, appStalenessInMonths)
          )
        }
      }
  ) {
    SimpleRedTheme {
      FilledButton(
          modifier = Modifier
              .testTag(UPDATE_NOW_BUTTON_TEST_TAG)
              .fillMaxWidth(),
          onClick = onUpdateNowClick
      ) {
        Text(text = stringResource(R.string.critical_update_required_card_update_button_text).uppercase())
      }
    }
  }
}

@Composable
private fun DrugStockReminderCard(
    previousMonthAndYear: String,
    onEnterDrugStockClick: () -> Unit,
) {
  HomeCard(
      modifier = Modifier.testTag(DRUG_STOCK_REMINDER_CARD_TEST_TAG),
      title = stringResource(R.string.drug_stock_reminder_card_title),
      subtitle = stringResource(R.string.drug_stock_reminder_card_content, previousMonthAndYear),
      iconRes = R.drawable.drug_stock_reminder_icon
  ) {
    SimpleInverseTheme {
      FilledButton(
          modifier = Modifier
              .testTag(ENTER_DRUG_STOCK_BUTTON_TEST_TAG)
              .fillMaxWidth(),
          onClick = onEnterDrugStockClick
      ) {
        Text(text = stringResource(R.string.drug_stock_reminder_button_text).uppercase())
      }
    }
  }
}

@Composable
private fun UserStatus(
    userStatus: PatientsTabUserStatus,
    onDismissApprovedStatusClick: () -> Unit,
    onEnterCodeClick: () -> Unit,
) {
  when (userStatus) {
    PatientsTabUserStatus.Hidden -> Box(modifier = Modifier.fillMaxWidth())
    PatientsTabUserStatus.AwaitingApproval -> UserStatusSnackbar(
        modifier = Modifier.testTag(USER_STATUS_AWAITING_APPROVAL_TEST_TAG),
        title = stringResource(R.string.patients_user_awaiting_approval_title),
        message = stringResource(R.string.patients_user_awaiting_approval_message),
        leadingIcon = R.drawable.ic_access_time_24dp
    )
    PatientsTabUserStatus.Approved -> UserStatusSnackbar(
        modifier = Modifier.testTag(USER_STATUS_APPROVED_TEST_TAG),
        title = stringResource(R.string.patients_user_approved_title),
        message = stringResource(R.string.patients_user_approved_message),
        actionText = stringResource(R.string.patients_dismiss_user_approved_status),
        actionTestTag = DISMISS_APPROVED_STATUS_BUTTON_TEST_TAG,
        onActionClick = onDismissApprovedStatusClick
    )
    PatientsTabUserStatus.AwaitingSmsVerification -> UserStatusSnackbar(
        modifier = Modifier.testTag(USER_STATUS_AWAITING_SMS_VERIFICATION_TEST_TAG),
        title = stringResource(R.string.patients_awaiting_sms_verification_title),
        message = stringResource(R.string.patients_awaiting_sms_verification_message),
        actionText = stringResource(R.string.patients_enter_code),
        actionTestTag = ENTER_CODE_BUTTON_TEST_TAG,
        onActionClick = onEnterCodeClick
    )
  }
}

@Composable
private fun UserStatusSnackbar(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIcon: Int? = null,
    actionText: String? = null,
    actionTestTag: String = "",
    onActionClick: () -> Unit = {},
) {
  val onSnackbarColor = colorResource(org.simple.clinic.common.R.color.white)
  val spacing16 = dimensionResource(R.dimen.spacing_16)

  Row(
      modifier = modifier
          .fillMaxWidth()
          .background(colorResource(org.simple.clinic.common.R.color.simple_dark_grey))
          .padding(
              start = spacing16,
              top = spacing16,
              end = if (actionText != null) dimensionResource(R.dimen.spacing_8) else spacing16,
              bottom = spacing16
          ),
      verticalAlignment = if (actionText != null) Alignment.CenterVertically else Alignment.Top
  ) {
    if (leadingIcon != null) {
      Image(
          modifier = Modifier.padding(end = spacing16),
          painter = painterResource(leadingIcon),
          contentDescription = null
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
          text = title,
          style = SimpleTheme.typography.material.subtitle1,
          color = onSnackbarColor
      )
      Text(
          modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_4)),
          text = message,
          style = SimpleTheme.typography.material.body2,
          color = colorResource(org.simple.clinic.common.R.color.white_72)
      )
    }

    if (actionText != null) {
      TextButton(
          modifier = Modifier
              .defaultMinSize(minHeight = ButtonDefaults.MinHeight)
              .semantics { testTagsAsResourceId = true }
              .testTag(actionTestTag),
          colors = ButtonDefaults.textButtonColors(
              contentColor = colorResource(org.simple.clinic.common.R.color.simple_green_200)
          ),
          onClick = onActionClick
      ) {
        Text(text = actionText.uppercase())
      }
    }
  }
}

@Preview
@Composable
private fun PatientsTabScreenViewPreview() {
  SimpleTheme {
    PatientsTabScreenView(
        homeCard = PatientsTabHomeCard.Illustration(R.drawable.illustration_homescreen_default),
        appStalenessInMonths = null,
        showSyncIndicator = true,
        userStatus = PatientsTabUserStatus.Approved,
        onSearchPatientsClick = {},
        onScanSimpleCardClick = {},
        onUpdateNowClick = {},
        onEnterDrugStockClick = {},
        onDismissApprovedStatusClick = {},
        onEnterCodeClick = {}
    )
  }
}

@Preview
@Composable
private fun PatientsTabScreenViewAppUpdatePreview() {
  SimpleTheme {
    PatientsTabScreenView(
        homeCard = PatientsTabHomeCard.CriticalAppUpdate,
        appStalenessInMonths = 3,
        showSyncIndicator = true,
        userStatus = PatientsTabUserStatus.AwaitingApproval,
        onSearchPatientsClick = {},
        onScanSimpleCardClick = {},
        onUpdateNowClick = {},
        onEnterDrugStockClick = {},
        onDismissApprovedStatusClick = {},
        onEnterCodeClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun PatientsTabScreenViewLongTextPreview() {
  SimpleTheme {
    PatientsTabScreenView(
        homeCard = PatientsTabHomeCard.DrugStockReminder(previousMonthAndYear = "November 2026"),
        appStalenessInMonths = null,
        showSyncIndicator = true,
        userStatus = PatientsTabUserStatus.AwaitingSmsVerification,
        onSearchPatientsClick = {},
        onScanSimpleCardClick = {},
        onUpdateNowClick = {},
        onEnterDrugStockClick = {},
        onDismissApprovedStatusClick = {},
        onEnterCodeClick = {}
    )
  }
}
