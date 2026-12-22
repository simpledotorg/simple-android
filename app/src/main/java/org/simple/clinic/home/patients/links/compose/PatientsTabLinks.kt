package org.simple.clinic.home.patients.links.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.home.patients.links.DownloadPatientLineListClicked
import org.simple.clinic.home.patients.links.MonthlyDrugStockReportsClicked
import org.simple.clinic.home.patients.links.MonthlyScreeningReportsClicked
import org.simple.clinic.home.patients.links.MonthlySuppliesReportsClicked
import org.simple.clinic.home.patients.links.PatientsTabLinkEffectHandler
import org.simple.clinic.home.patients.links.PatientsTabLinkEvent
import org.simple.clinic.home.patients.links.PatientsTabLinkInit
import org.simple.clinic.home.patients.links.PatientsTabLinkModel
import org.simple.clinic.home.patients.links.PatientsTabLinkUi
import org.simple.clinic.home.patients.links.PatientsTabLinkUiActions
import org.simple.clinic.home.patients.links.PatientsTabLinkUiRenderer
import org.simple.clinic.home.patients.links.PatientsTabLinkUpdate
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.widgets.UiEvent

const val PATIENTS_TAB_LINKS_TEST_TAG = "PATIENTS_TAB_LINKS"
const val MONTHLY_DRUG_STOCK_REPORTS_LINK_TEST_TAG = "MONTHLY_DRUG_STOCK_REPORTS_LINK"
const val MONTHLY_SCREENING_REPORTS_LINK_TEST_TAG = "MONTHLY_SCREENING_REPORTS_LINK"
const val MONTHLY_SUPPLIES_REPORTS_LINK_TEST_TAG = "MONTHLY_SUPPLIES_REPORTS_LINK"
const val DOWNLOAD_PATIENT_LINE_LIST_LINK_TEST_TAG = "DOWNLOAD_PATIENT_LINE_LIST_LINK"

@Composable
fun PatientsTabLinks(
    effectHandlerFactory: PatientsTabLinkEffectHandler.Factory,
    uiRendererFactory: PatientsTabLinkUiRenderer.Factory,
    isPatientLineListEnabled: Boolean,
    uiActions: PatientsTabLinkUiActions,
    modifier: Modifier = Modifier,
) {
  val linkClicks = remember { PublishSubject.create<UiEvent>() }
  val state = remember { PatientsTabLinksViewState() }
  val uiRenderer = remember(uiRendererFactory, isPatientLineListEnabled) {
    uiRendererFactory.create(state, isPatientLineListEnabled)
  }
  val events = remember {
    linkClicks
        .compose(ReportAnalyticsEvents())
        .cast<PatientsTabLinkEvent>()
  }
  val currentUiActions by rememberUpdatedState(uiActions)

  MobiusLoopEffect(
      defaultModel = PatientsTabLinkModel.default(),
      init = PatientsTabLinkInit(),
      update = PatientsTabLinkUpdate(),
      createEffectHandler = {
        val delegatingUiActions = object : PatientsTabLinkUiActions {
          override fun openMonthlyScreeningReports() = currentUiActions.openMonthlyScreeningReports()
          override fun openMonthlySuppliesReports() = currentUiActions.openMonthlySuppliesReports()
          override fun openPatientLineListDownloadDialog() = currentUiActions.openPatientLineListDownloadDialog()
          override fun openDrugStockReports() = currentUiActions.openDrugStockReports()
        }
        effectHandlerFactory.create(delegatingUiActions).build()
      },
      events = events,
      onModelUpdate = uiRenderer::render,
      effectHandlerFactory, uiRenderer
  )

  PatientsTabLinksContent(
      modifier = modifier,
      showLinks = state.showLinks,
      showMonthlyScreeningReports = state.showMonthlyScreeningReports,
      showMonthlySuppliesReports = state.showMonthlySuppliesReports,
      showPatientLineListDownload = state.showPatientLineListDownload,
      showDrugStockReports = state.showDrugStockReports,
      onMonthlyScreeningReportsClick = { linkClicks.onNext(MonthlyScreeningReportsClicked) },
      onMonthlySuppliesReportsClick = { linkClicks.onNext(MonthlySuppliesReportsClicked) },
      onDownloadPatientLineListClick = { linkClicks.onNext(DownloadPatientLineListClicked()) },
      onDrugStockReportsClick = { linkClicks.onNext(MonthlyDrugStockReportsClicked) }
  )
}

private class PatientsTabLinksViewState : PatientsTabLinkUi {

  var showLinks by mutableStateOf(false)
    private set

  var showMonthlyScreeningReports by mutableStateOf(false)
    private set

  var showMonthlySuppliesReports by mutableStateOf(false)
    private set

  var showPatientLineListDownload by mutableStateOf(false)
    private set

  var showDrugStockReports by mutableStateOf(false)
    private set

  override fun showOrHideMonthlyScreeningReportsView(isVisible: Boolean) {
    showMonthlyScreeningReports = isVisible
  }

  override fun showOrHideMonthlySuppliesReportsView(isVisible: Boolean) {
    showMonthlySuppliesReports = isVisible
  }

  override fun showOrHideLinkView(isVisible: Boolean) {
    showLinks = isVisible
  }

  override fun showOrHidePatientLineListDownload(isVisible: Boolean) {
    showPatientLineListDownload = isVisible
  }

  override fun showOrHideDrugStockReportsButton(isVisible: Boolean) {
    showDrugStockReports = isVisible
  }
}

@Composable
fun PatientsTabLinksContent(
    showLinks: Boolean,
    showMonthlyScreeningReports: Boolean,
    showMonthlySuppliesReports: Boolean,
    showPatientLineListDownload: Boolean,
    showDrugStockReports: Boolean,
    onMonthlyScreeningReportsClick: () -> Unit,
    onMonthlySuppliesReportsClick: () -> Unit,
    onDownloadPatientLineListClick: () -> Unit,
    onDrugStockReportsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  if (!showLinks) return

  Column(
      modifier = modifier
          .testTag(PATIENTS_TAB_LINKS_TEST_TAG)
          .fillMaxWidth()
          .padding(bottom = dimensionResource(R.dimen.spacing_18))
          .padding(dimensionResource(R.dimen.spacing_8))
  ) {
    Text(
        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_10)),
        text = stringResource(R.string.patients_links_title).uppercase(),
        style = SimpleTheme.typography.tag,
        color = SimpleTheme.colors.onSurface67
    )

    LinkDivider()

    if (showDrugStockReports) {
      LinkRow(
          modifier = Modifier.testTag(MONTHLY_DRUG_STOCK_REPORTS_LINK_TEST_TAG),
          text = stringResource(R.string.monthly_drug_stock_report),
          icon = { LinkImage(R.drawable.ic_pill) },
          onClick = onDrugStockReportsClick
      )
    }

    if (showMonthlyScreeningReports) {
      LinkRow(
          modifier = Modifier.testTag(MONTHLY_SCREENING_REPORTS_LINK_TEST_TAG),
          text = stringResource(R.string.monthly_screening_report),
          icon = { LinkImage(R.drawable.ic_form) },
          onClick = onMonthlyScreeningReportsClick
      )
    }

    if (showMonthlySuppliesReports) {
      LinkRow(
          modifier = Modifier.testTag(MONTHLY_SUPPLIES_REPORTS_LINK_TEST_TAG),
          text = stringResource(R.string.monthly_supplies_report),
          icon = { LinkImage(R.drawable.ic_supplies_report) },
          onClick = onMonthlySuppliesReportsClick
      )
    }

    if (showPatientLineListDownload) {
      LinkRow(
          modifier = Modifier.testTag(DOWNLOAD_PATIENT_LINE_LIST_LINK_TEST_TAG),
          text = stringResource(R.string.patient_line_list_download_link),
          icon = {
            Icon(
                painter = painterResource(R.drawable.ic_download_24dp),
                contentDescription = null,
                tint = SimpleTheme.colors.material.primary
            )
          },
          onClick = onDownloadPatientLineListClick
      )
    }
  }
}

@Composable
private fun LinkRow(
    text: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .clickable(onClick = onClick)
  ) {
    Row(
        modifier = Modifier.padding(
            top = dimensionResource(R.dimen.spacing_18) + dimensionResource(R.dimen.spacing_1),
            bottom = dimensionResource(R.dimen.spacing_18)
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
      icon()
      Text(
          modifier = Modifier
              .weight(1f)
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_16)
              ),
          text = text,
          style = SimpleTheme.typography.material.subtitle1,
          color = SimpleTheme.colors.material.primary
      )
    }

    LinkDivider()
  }
}

@Composable
private fun LinkImage(@DrawableRes iconRes: Int) {
  Image(
      painter = painterResource(iconRes),
      contentDescription = null
  )
}

@Composable
private fun LinkDivider() {
  Divider(
      thickness = dimensionResource(R.dimen.spacing_1),
      color = SimpleTheme.colors.onSurface11
  )
}

@Preview
@Composable
private fun PatientsTabLinksContentPreview() {
  SimpleTheme {
    PatientsTabLinksContent(
        showLinks = true,
        showMonthlyScreeningReports = true,
        showMonthlySuppliesReports = true,
        showPatientLineListDownload = true,
        showDrugStockReports = true,
        onMonthlyScreeningReportsClick = {},
        onMonthlySuppliesReportsClick = {},
        onDownloadPatientLineListClick = {},
        onDrugStockReportsClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun PatientsTabLinksContentLongTextPreview() {
  SimpleTheme {
    PatientsTabLinksContent(
        showLinks = true,
        showMonthlyScreeningReports = true,
        showMonthlySuppliesReports = true,
        showPatientLineListDownload = true,
        showDrugStockReports = true,
        onMonthlyScreeningReportsClick = {},
        onMonthlySuppliesReportsClick = {},
        onDownloadPatientLineListClick = {},
        onDrugStockReportsClick = {}
    )
  }
}
