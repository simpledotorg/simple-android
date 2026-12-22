package org.simple.clinic.summary.assignedfacility.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.reactivex.Observable
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.summary.assignedfacility.AssignedFacilityEffectHandler
import org.simple.clinic.summary.assignedfacility.AssignedFacilityEvent
import org.simple.clinic.summary.assignedfacility.AssignedFacilityInit
import org.simple.clinic.summary.assignedfacility.AssignedFacilityModel
import org.simple.clinic.summary.assignedfacility.AssignedFacilityUi
import org.simple.clinic.summary.assignedfacility.AssignedFacilityUiRenderer
import org.simple.clinic.summary.assignedfacility.AssignedFacilityUpdate
import org.simple.clinic.summary.assignedfacility.UiActions
import org.simple.clinic.summary.assignedfacility.ui.AssignedFacility
import java.util.UUID

class AssignedFacilityState : AssignedFacilityUi {

  var facilityName by mutableStateOf("")
    private set

  override fun renderAssignedFacilityName(facilityName: String) {
    this.facilityName = facilityName
  }
}

@Composable
fun AssignedFacilityCard(
    patientUuid: UUID,
    effectHandlerFactory: AssignedFacilityEffectHandler.Factory,
    events: Observable<AssignedFacilityEvent>,
    onModelUpdate: (AssignedFacilityModel) -> Unit,
    onChangeClick: () -> Unit,
    onAssignedFacilityChanged: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
  val state = remember { AssignedFacilityState() }
  val uiRenderer = remember(state) { AssignedFacilityUiRenderer(state) }
  val currentOnModelUpdate by rememberUpdatedState(onModelUpdate)
  val currentOnAssignedFacilityChanged by rememberUpdatedState(onAssignedFacilityChanged)

  MobiusLoopEffect(
      defaultModel = AssignedFacilityModel.create(patientUuid = patientUuid),
      init = AssignedFacilityInit(),
      update = AssignedFacilityUpdate(),
      createEffectHandler = {
        val uiActions = object : UiActions {
          override fun notifyAssignedFacilityChanged() {
            currentOnAssignedFacilityChanged()
          }
        }
        effectHandlerFactory.create(uiActions).build()
      },
      events = events,
      onModelUpdate = { model ->
        currentOnModelUpdate(model)
        uiRenderer.render(model)
      },
      patientUuid, effectHandlerFactory, events
  )

  if (visible) {
    AssignedFacility(
        modifier = modifier,
        facilityName = state.facilityName,
        onChangeClick = onChangeClick
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun AssignedFacilityCardLongTextPreview() {
  SimpleTheme {
    AssignedFacility(
        facilityName = "Community Health Centre Khardi, Shahapur Taluka, Thane District, Maharashtra"
    ) { }
  }
}
