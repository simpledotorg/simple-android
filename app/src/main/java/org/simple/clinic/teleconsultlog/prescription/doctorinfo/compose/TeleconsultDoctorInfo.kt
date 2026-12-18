package org.simple.clinic.teleconsultlog.prescription.doctorinfo.compose

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.OutlinedButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.activity.ActivityLifecycle
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.mobius.compose.MobiusLoopEffect
import org.simple.clinic.signature.SignatureActivity
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.ActivityResumed
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.AddSignatureClicked
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.MedicalInstructionsChanged
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.MedicalRegistrationIdChanged
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoEffectHandler
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoEvent
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoInit
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoModel
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoUi
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoUiActions
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoUiRenderer
import org.simple.clinic.teleconsultlog.prescription.doctorinfo.TeleconsultDoctorInfoUpdate
import org.simple.clinic.user.User
import org.simple.clinic.widgets.UiEvent

const val TELECONSULT_DOCTOR_INFO_INSTRUCTIONS_TEST_TAG = "TELECONSULT_DOCTOR_INFO_INSTRUCTIONS"
const val TELECONSULT_DOCTOR_INFO_REGISTRATION_ID_TEST_TAG = "TELECONSULT_DOCTOR_INFO_REGISTRATION_ID"
const val TELECONSULT_DOCTOR_INFO_SIGNATURE_TEST_TAG = "TELECONSULT_DOCTOR_INFO_SIGNATURE"
const val TELECONSULT_DOCTOR_INFO_ADD_SIGNATURE_TEST_TAG = "TELECONSULT_DOCTOR_INFO_ADD_SIGNATURE"
const val TELECONSULT_DOCTOR_INFO_SIGNATURE_ERROR_TEST_TAG = "TELECONSULT_DOCTOR_INFO_SIGNATURE_ERROR"
const val TELECONSULT_DOCTOR_INFO_ACKNOWLEDGEMENT_TEST_TAG = "TELECONSULT_DOCTOR_INFO_ACKNOWLEDGEMENT"

class TeleconsultDoctorInfoState(
    initialInstructions: String = "",
    initialMedicalRegistrationId: String = ""
) : TeleconsultDoctorInfoUi {

  var instructions by mutableStateOf(textFieldValue(initialInstructions))
    private set

  var medicalRegistrationIdText by mutableStateOf(textFieldValue(initialMedicalRegistrationId))
    private set

  var signatureBitmap by mutableStateOf<Bitmap?>(null)
    private set

  var showSignatureError by mutableStateOf(false)
    private set

  var doctorName by mutableStateOf<String?>(null)
    private set

  private var currentModel: TeleconsultDoctorInfoModel? = null

  val medicalInstructions: String
    get() = currentModel?.instructions.orEmpty()

  val medicalRegistrationId: String
    get() = currentModel?.medicalRegistrationId.orEmpty()

  internal val instructionChanges = PublishSubject.create<UiEvent>()

  internal val medicalRegistrationIdChanges = PublishSubject.create<UiEvent>()

  fun showSignatureError() {
    showSignatureError = true
  }

  internal fun onModelUpdated(model: TeleconsultDoctorInfoModel) {
    currentModel = model
  }

  internal fun onInstructionsChanged(value: TextFieldValue) {
    val textChanged = value.text != instructions.text
    instructions = value
    if (textChanged) {
      instructionChanges.onNext(MedicalInstructionsChanged(value.text))
    }
  }

  internal fun onMedicalRegistrationIdChanged(value: TextFieldValue) {
    val textChanged = value.text != medicalRegistrationIdText.text
    medicalRegistrationIdText = value
    if (textChanged) {
      medicalRegistrationIdChanges.onNext(MedicalRegistrationIdChanged(value.text))
    }
  }

  internal fun setMedicalRegistrationId(medicalRegistrationId: String) {
    medicalRegistrationIdText = textFieldValue(medicalRegistrationId)
    medicalRegistrationIdChanges.onNext(MedicalRegistrationIdChanged(medicalRegistrationId))
  }

  internal fun setSignatureBitmap(bitmap: Bitmap) {
    signatureBitmap = bitmap
    showSignatureError = false
  }

  internal fun showAddSignatureButton() {
    signatureBitmap = null
    showSignatureError = false
  }

  override fun renderDoctorAcknowledgement(user: User) {
    doctorName = user.fullName
  }

  private fun textFieldValue(text: String) = TextFieldValue(text = text, selection = TextRange(text.length))
}

@Composable
fun TeleconsultDoctorInfo(
    state: TeleconsultDoctorInfoState,
    effectHandlerFactory: TeleconsultDoctorInfoEffectHandler.Factory,
    activityLifecycle: Observable<ActivityLifecycle>,
    modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val signatureClicks = remember { PublishSubject.create<UiEvent>() }
  val uiRenderer = remember(state) { TeleconsultDoctorInfoUiRenderer(state) }
  val events = remember(state, activityLifecycle) {
    Observable
        .mergeArray(
            Observable.defer { state.instructionChanges.startWith(MedicalInstructionsChanged(state.instructions.text)) },
            Observable.defer { state.medicalRegistrationIdChanges.startWith(MedicalRegistrationIdChanged(state.medicalRegistrationIdText.text)) },
            signatureClicks,
            activityLifecycle.ofType<ActivityLifecycle.Resumed>().map { ActivityResumed }
        )
        .compose(ReportAnalyticsEvents())
        .cast<TeleconsultDoctorInfoEvent>()
  }

  MobiusLoopEffect(
      defaultModel = TeleconsultDoctorInfoModel.create(),
      init = TeleconsultDoctorInfoInit(),
      update = TeleconsultDoctorInfoUpdate(),
      createEffectHandler = {
        val uiActions = object : TeleconsultDoctorInfoUiActions {
          override fun setMedicalRegistrationId(medicalRegistrationId: String) {
            state.setMedicalRegistrationId(medicalRegistrationId)
          }

          override fun setSignatureBitmap(bitmap: Bitmap) {
            state.setSignatureBitmap(bitmap)
          }

          override fun showAddSignatureDialog() {
            context.startActivity(SignatureActivity.intent(context))
          }

          override fun showAddSignatureButton() {
            state.showAddSignatureButton()
          }
        }
        effectHandlerFactory.create(uiActions).build()
      },
      events = events,
      onModelUpdate = { model ->
        state.onModelUpdated(model)
        uiRenderer.render(model)
      },
      state, effectHandlerFactory, activityLifecycle
  )

  val signatureBitmap = state.signatureBitmap
  val signatureImage = remember(signatureBitmap) { signatureBitmap?.asImageBitmap() }

  TeleconsultDoctorInfoContent(
      modifier = modifier,
      instructions = state.instructions,
      medicalRegistrationId = state.medicalRegistrationIdText,
      signature = signatureImage,
      showSignatureError = state.showSignatureError,
      doctorName = state.doctorName,
      onInstructionsChange = state::onInstructionsChanged,
      onMedicalRegistrationIdChange = state::onMedicalRegistrationIdChanged,
      onAddSignatureClick = { signatureClicks.onNext(AddSignatureClicked) }
  )
}

@Composable
fun TeleconsultDoctorInfoContent(
    instructions: TextFieldValue,
    medicalRegistrationId: TextFieldValue,
    signature: ImageBitmap?,
    showSignatureError: Boolean,
    doctorName: String?,
    onInstructionsChange: (TextFieldValue) -> Unit,
    onMedicalRegistrationIdChange: (TextFieldValue) -> Unit,
    onAddSignatureClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Card(modifier = modifier.fillMaxWidth()) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_16))
    ) {
      OutlinedTextField(
          modifier = Modifier
              .fillMaxWidth()
              .testTag(TELECONSULT_DOCTOR_INFO_INSTRUCTIONS_TEST_TAG),
          value = instructions,
          onValueChange = onInstructionsChange,
          label = { Text(text = stringResource(R.string.view_teleconsult_doctor_info_instructions)) },
          textStyle = SimpleTheme.typography.material.body1
      )

      OutlinedTextField(
          modifier = Modifier
              .fillMaxWidth()
              .padding(top = dimensionResource(R.dimen.spacing_16))
              .testTag(TELECONSULT_DOCTOR_INFO_REGISTRATION_ID_TEST_TAG),
          value = medicalRegistrationId,
          onValueChange = onMedicalRegistrationIdChange,
          label = { Text(text = stringResource(R.string.view_teleconsult_doctor_info_registration_id)) },
          textStyle = SimpleTheme.typography.material.body1
      )

      val signatureShape = RoundedCornerShape(dimensionResource(R.dimen.spacing_4))
      val outlineColor = SimpleTheme.colors.material.onSurface.copy(alpha = 0.34f)

      if (signature != null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.spacing_16))
                .height(dimensionResource(R.dimen.spacing_48))
                .clip(signatureShape)
                .border(BorderStroke(1.dp, outlineColor), signatureShape)
                .clickable(onClick = onAddSignatureClick)
                .padding(vertical = dimensionResource(R.dimen.spacing_4))
                .testTag(TELECONSULT_DOCTOR_INFO_SIGNATURE_TEST_TAG)
        ) {
          Image(
              modifier = Modifier.fillMaxSize(),
              bitmap = signature,
              contentDescription = null,
              contentScale = ContentScale.Fit
          )
        }
      } else {
        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.spacing_16))
                .heightIn(min = 48.dp)
                .testTag(TELECONSULT_DOCTOR_INFO_ADD_SIGNATURE_TEST_TAG),
            border = BorderStroke(1.dp, outlineColor),
            onClick = onAddSignatureClick
        ) {
          Text(
              text = stringResource(R.string.view_teleconsult_doctor_info_add_signature).uppercase(),
              style = SimpleTheme.typography.buttonBig
          )
        }
      }

      if (showSignatureError) {
        Text(
            modifier = Modifier
                .padding(
                    start = dimensionResource(R.dimen.spacing_16),
                    top = dimensionResource(R.dimen.spacing_4)
                )
                .testTag(TELECONSULT_DOCTOR_INFO_SIGNATURE_ERROR_TEST_TAG),
            text = stringResource(R.string.view_teleconsult_doctor_info_signature_error),
            style = SimpleTheme.typography.material.body2,
            color = SimpleTheme.colors.material.error
        )
      }

      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(top = dimensionResource(R.dimen.spacing_8))
              .testTag(TELECONSULT_DOCTOR_INFO_ACKNOWLEDGEMENT_TEST_TAG),
          text = if (doctorName != null) stringResource(R.string.view_teleconsult_doctor_info_acknowledgement, doctorName) else "",
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.onSurface67
      )
    }
  }
}

@Preview
@Composable
private fun TeleconsultDoctorInfoContentPreview() {
  SimpleTheme {
    TeleconsultDoctorInfoContent(
        instructions = TextFieldValue(""),
        medicalRegistrationId = TextFieldValue("1111111111"),
        signature = null,
        showSignatureError = true,
        doctorName = "Dr. Manjeet Kaur",
        onInstructionsChange = {},
        onMedicalRegistrationIdChange = {},
        onAddSignatureClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun TeleconsultDoctorInfoContentLongTextPreview() {
  SimpleTheme {
    TeleconsultDoctorInfoContent(
        instructions = TextFieldValue("Take the medicines after food every day, and come back for a blood pressure check after 30 days"),
        medicalRegistrationId = TextFieldValue("1111111111"),
        signature = null,
        showSignatureError = false,
        doctorName = "Dr. Venkata Subrahmanya Lakshminarayana Chakravarthy Ramaswamy",
        onInstructionsChange = {},
        onMedicalRegistrationIdChange = {},
        onAddSignatureClick = {}
    )
  }
}
