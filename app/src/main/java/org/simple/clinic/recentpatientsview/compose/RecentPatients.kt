package org.simple.clinic.recentpatientsview.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.patient.PatientConfig
import org.simple.clinic.recentpatient.compose.RecentPatientCard
import org.simple.clinic.recentpatient.compose.previewRecentPatientUiModel
import org.simple.clinic.recentpatientsview.LatestRecentPatientsEffectHandler
import org.simple.clinic.recentpatientsview.LatestRecentPatientsEvent
import org.simple.clinic.recentpatientsview.LatestRecentPatientsInit
import org.simple.clinic.recentpatientsview.LatestRecentPatientsModel
import org.simple.clinic.recentpatientsview.LatestRecentPatientsUi
import org.simple.clinic.recentpatientsview.LatestRecentPatientsUiActions
import org.simple.clinic.recentpatientsview.LatestRecentPatientsUiRenderer
import org.simple.clinic.recentpatientsview.LatestRecentPatientsUpdate
import org.simple.clinic.recentpatientsview.RecentPatientItem
import org.simple.clinic.recentpatientsview.RecentPatientItemClicked
import org.simple.clinic.recentpatientsview.RecentPatientItemType
import org.simple.clinic.recentpatientsview.SeeAllItem
import org.simple.clinic.recentpatientsview.SeeAllItemClicked
import org.simple.clinic.widgets.UiEvent
import java.util.UUID
import org.simple.clinic.common.ui.components.TextButton
import androidx.compose.material.ButtonDefaults
import androidx.compose.foundation.layout.defaultMinSize

const val NO_RECENT_PATIENTS_TEST_TAG = "NO_RECENT_PATIENTS"
const val SEE_ALL_RECENT_PATIENTS_TEST_TAG = "SEE_ALL_RECENT_PATIENTS"

@Composable
fun RecentPatients(
    effectHandlerFactory: LatestRecentPatientsEffectHandler.Factory,
    uiRendererFactory: LatestRecentPatientsUiRenderer.Factory,
    patientConfig: PatientConfig,
    isPatientReassignmentFeatureEnabled: Boolean,
    uiActions: LatestRecentPatientsUiActions,
    modifier: Modifier = Modifier,
) {
  val itemClicks = remember { PublishSubject.create<UiEvent>() }
  val state = remember { RecentPatientsViewState() }
  val uiRenderer = remember(uiRendererFactory, patientConfig, isPatientReassignmentFeatureEnabled) {
    uiRendererFactory.create(
        state,
        patientConfig.recentPatientLimit,
        isPatientReassignmentFeatureEnabled = isPatientReassignmentFeatureEnabled
    )
  }
  val events = remember {
    itemClicks
        .compose(ReportAnalyticsEvents())
        .share()
        .cast<LatestRecentPatientsEvent>()
  }
  val currentUiActions by rememberUpdatedState(uiActions)

  MobiusLoopEffect(
      defaultModel = LatestRecentPatientsModel.create(),
      init = LatestRecentPatientsInit.create(patientConfig),
      update = LatestRecentPatientsUpdate(),
      createEffectHandler = {
        val delegatingUiActions = object : LatestRecentPatientsUiActions {
          override fun openPatientSummary(patientUuid: UUID) = currentUiActions.openPatientSummary(patientUuid)
          override fun openRecentPatientsScreen() = currentUiActions.openRecentPatientsScreen()
        }
        effectHandlerFactory.create(delegatingUiActions).build()
      },
      events = events,
      onModelUpdate = uiRenderer::render,
      effectHandlerFactory, uiRenderer, patientConfig
  )

  RecentPatientsContent(
      modifier = modifier,
      recentPatients = state.recentPatients,
      showRecentPatients = state.showRecentPatients,
      onRecentPatientClick = { itemClicks.onNext(RecentPatientItemClicked(patientUuid = it)) },
      onSeeAllClick = { itemClicks.onNext(SeeAllItemClicked) }
  )
}

private class RecentPatientsViewState : LatestRecentPatientsUi {

  var recentPatients by mutableStateOf<List<RecentPatientItemType>>(emptyList())
    private set

  var showRecentPatients by mutableStateOf(true)
    private set

  override fun updateRecentPatients(recentPatients: List<RecentPatientItemType>) {
    this.recentPatients = recentPatients
  }

  override fun showOrHideRecentPatients(isVisible: Boolean) {
    showRecentPatients = isVisible
  }
}

@Composable
fun RecentPatientsContent(
    recentPatients: List<RecentPatientItemType>,
    showRecentPatients: Boolean,
    onRecentPatientClick: (UUID) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    if (showRecentPatients) {
      recentPatients.forEach { item ->
        when (item) {
          is RecentPatientItem -> key(item.uuid) {
            RecentPatientCard(
                modifier = Modifier.padding(
                    start = dimensionResource(R.dimen.spacing_8),
                    end = dimensionResource(R.dimen.spacing_8),
                    bottom = dimensionResource(R.dimen.spacing_8)
                ),
                model = item.model,
                onClick = onRecentPatientClick
            )
          }

          SeeAllItem -> key(SeeAllItem) {
            TextButton(
                modifier = Modifier
                    .defaultMinSize(minHeight = ButtonDefaults.MinHeight)
                    .testTag(SEE_ALL_RECENT_PATIENTS_TEST_TAG)
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.spacing_4)),
                onClick = onSeeAllClick
            ) {
              Text(text = stringResource(R.string.patients_recentpatients_see_all).uppercase())
            }
          }
        }
      }
    } else {
      Text(
          modifier = Modifier
              .testTag(NO_RECENT_PATIENTS_TEST_TAG)
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_8),
                  end = dimensionResource(R.dimen.spacing_8),
                  bottom = 104.dp
              )
              .background(
                  color = SimpleTheme.colors.material.surface,
                  shape = RoundedCornerShape(4.dp)
              )
              .padding(dimensionResource(R.dimen.spacing_16)),
          text = stringResource(R.string.patients_recentpatients_no_recent_patients),
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.subtitle1,
          color = SimpleTheme.colors.onSurface67
      )
    }
  }
}

@Preview
@Composable
private fun RecentPatientsContentPreview() {
  SimpleTheme {
    RecentPatientsContent(
        recentPatients = listOf(
            RecentPatientItem(previewRecentPatientUiModel()),
            RecentPatientItem(
                previewRecentPatientUiModel(
                    uuid = UUID.fromString("2f0c4b8e-1a77-4d3e-8b16-7c0b6f5e9a22"),
                    name = "Ramesh Murthy",
                    isNewRegistration = false
                )
            ),
            SeeAllItem
        ),
        showRecentPatients = true,
        onRecentPatientClick = {},
        onSeeAllClick = {}
    )
  }
}

@Preview
@Composable
private fun RecentPatientsContentLongTextPreview() {
  SimpleTheme {
    RecentPatientsContent(
        recentPatients = listOf(
            RecentPatientItem(
                previewRecentPatientUiModel(
                    name = "Anisha Ramachandran Venkataraghavan Subramaniam",
                    isEligibleForReassignment = true,
                    isSuspectedForHypertension = true,
                    isSuspectedForDiabetes = true
                )
            ),
            SeeAllItem
        ),
        showRecentPatients = true,
        onRecentPatientClick = {},
        onSeeAllClick = {}
    )
  }
}

@Preview
@Composable
private fun NoRecentPatientsPreview() {
  SimpleTheme {
    RecentPatientsContent(
        recentPatients = emptyList(),
        showRecentPatients = false,
        onRecentPatientClick = {},
        onSeeAllClick = {}
    )
  }
}
