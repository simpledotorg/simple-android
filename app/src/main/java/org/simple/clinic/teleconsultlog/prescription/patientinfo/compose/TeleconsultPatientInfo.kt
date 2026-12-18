package org.simple.clinic.teleconsultlog.prescription.patientinfo.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.reactivex.Observable
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.patient.PatientProfile
import org.simple.clinic.patient.displayLetterRes
import org.simple.clinic.teleconsultlog.prescription.patientinfo.TeleconsultPatientInfoEffectHandler
import org.simple.clinic.teleconsultlog.prescription.patientinfo.TeleconsultPatientInfoEvent
import org.simple.clinic.teleconsultlog.prescription.patientinfo.TeleconsultPatientInfoInit
import org.simple.clinic.teleconsultlog.prescription.patientinfo.TeleconsultPatientInfoModel
import org.simple.clinic.teleconsultlog.prescription.patientinfo.TeleconsultPatientInfoUi
import org.simple.clinic.teleconsultlog.prescription.patientinfo.TeleconsultPatientInfoUiRenderer
import org.simple.clinic.teleconsultlog.prescription.patientinfo.TeleconsultPatientInfoUpdate
import org.simple.clinic.util.UserClock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

const val TELECONSULT_PATIENT_INFO_NAME_TEST_TAG = "TELECONSULT_PATIENT_INFO_NAME"
const val TELECONSULT_PATIENT_INFO_ADDRESS_TEST_TAG = "TELECONSULT_PATIENT_INFO_ADDRESS"
const val TELECONSULT_PATIENT_INFO_DATE_TEST_TAG = "TELECONSULT_PATIENT_INFO_DATE"

@Composable
fun TeleconsultPatientInfo(
    patientUuid: UUID,
    effectHandler: TeleconsultPatientInfoEffectHandler,
    userClock: UserClock,
    dateFormatter: DateTimeFormatter,
    modifier: Modifier = Modifier,
) {
  val state = remember { TeleconsultPatientInfoState() }
  val uiRenderer = remember(state) { TeleconsultPatientInfoUiRenderer(state) }
  val events = remember { Observable.never<TeleconsultPatientInfoEvent>() }

  MobiusLoopEffect(
      defaultModel = TeleconsultPatientInfoModel.create(
          patientUuid = patientUuid,
          prescriptionDate = LocalDate.now(userClock)
      ),
      init = TeleconsultPatientInfoInit(),
      update = TeleconsultPatientInfoUpdate(),
      createEffectHandler = { effectHandler.build() },
      events = events,
      onModelUpdate = uiRenderer::render,
      patientUuid, effectHandler
  )

  val patientProfile = state.patientProfile
  val prescriptionDate = state.prescriptionDate

  TeleconsultPatientInfoContent(
      modifier = modifier,
      patientNameGenderAge = patientProfile?.let { profile ->
        val patient = profile.patient
        stringResource(
            R.string.view_teleconsult_patient_info,
            patient.fullName,
            stringResource(patient.gender.displayLetterRes),
            patient.ageDetails.estimateAge(userClock).toString()
        )
      },
      patientAddress = patientProfile?.address?.completeAddress,
      prescriptionDate = prescriptionDate?.let(dateFormatter::format)
  )
}

private class TeleconsultPatientInfoState : TeleconsultPatientInfoUi {

  var patientProfile by mutableStateOf<PatientProfile?>(null)
    private set

  var prescriptionDate by mutableStateOf<LocalDate?>(null)
    private set

  override fun renderPatientInformation(patientProfile: PatientProfile) {
    this.patientProfile = patientProfile
  }

  override fun renderPrescriptionDate(prescriptionDate: LocalDate) {
    this.prescriptionDate = prescriptionDate
  }
}

@Composable
fun TeleconsultPatientInfoContent(
    patientNameGenderAge: String?,
    patientAddress: String?,
    prescriptionDate: String?,
    modifier: Modifier = Modifier,
) {
  Card(modifier = modifier.fillMaxWidth()) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_16))
    ) {
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .testTag(TELECONSULT_PATIENT_INFO_NAME_TEST_TAG),
          text = patientNameGenderAge.orEmpty(),
          style = SimpleTheme.typography.body0Medium,
          color = SimpleTheme.colors.material.onSurface
      )
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(top = dimensionResource(R.dimen.spacing_4))
              .testTag(TELECONSULT_PATIENT_INFO_ADDRESS_TEST_TAG),
          text = patientAddress.orEmpty(),
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.onSurface67
      )
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(top = dimensionResource(R.dimen.spacing_12))
              .testTag(TELECONSULT_PATIENT_INFO_DATE_TEST_TAG),
          text = prescriptionDate.orEmpty(),
          style = SimpleTheme.typography.body2Bold,
          color = SimpleTheme.colors.onSurface67
      )
    }
  }
}

@Preview
@Composable
private fun TeleconsultPatientInfoContentPreview() {
  SimpleTheme {
    TeleconsultPatientInfoContent(
        patientNameGenderAge = "Anish Acharya, M, 56",
        patientAddress = "House No. 14, Street No. 10/11, Guru Gobind Singh Nagar",
        prescriptionDate = "15-Sep-2020"
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun TeleconsultPatientInfoContentLongTextPreview() {
  SimpleTheme {
    TeleconsultPatientInfoContent(
        patientNameGenderAge = "Venkata Subrahmanya Lakshminarayana Chakravarthy Ramaswamy, M, 56",
        patientAddress = "House No. 14, Street No. 10/11, Guru Gobind Singh Nagar, Near the old water tank, Bathinda, Punjab",
        prescriptionDate = "15-Sep-2020"
    )
  }
}
