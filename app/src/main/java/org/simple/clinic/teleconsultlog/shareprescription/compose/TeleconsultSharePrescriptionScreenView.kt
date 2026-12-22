package org.simple.clinic.teleconsultlog.shareprescription.compose

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.launch
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleGreenTheme
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.patient.SyncStatus
import org.simple.clinic.storage.Timestamps
import org.simple.clinic.teleconsultlog.compose.previewSignature
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency
import org.simple.clinic.teleconsultlog.shareprescription.TeleconsultSharePrescriptionItem
import org.simple.clinic.common.ui.components.ProgressFilledButton
import org.simple.clinic.common.ui.components.OutlinedButton
import org.simple.clinic.common.ui.components.ButtonFrame
import java.time.Duration
import java.time.Instant
import java.util.UUID

const val TELECONSULT_SHARE_PRESCRIPTION_BACK_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_BACK"
const val TELECONSULT_SHARE_PRESCRIPTION_CONTENT_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_CONTENT"
const val TELECONSULT_SHARE_PRESCRIPTION_PATIENT_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_PATIENT"
const val TELECONSULT_SHARE_PRESCRIPTION_ADDRESS_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_ADDRESS"
const val TELECONSULT_SHARE_PRESCRIPTION_DATE_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_DATE"
const val TELECONSULT_SHARE_PRESCRIPTION_INSTRUCTIONS_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_INSTRUCTIONS"
const val TELECONSULT_SHARE_PRESCRIPTION_SIGNATURE_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_SIGNATURE"
const val TELECONSULT_SHARE_PRESCRIPTION_REGISTRATION_ID_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_REGISTRATION_ID"
const val TELECONSULT_SHARE_PRESCRIPTION_DOWNLOAD_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_DOWNLOAD"
const val TELECONSULT_SHARE_PRESCRIPTION_SHARE_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_SHARE"
const val TELECONSULT_SHARE_PRESCRIPTION_DONE_TEST_TAG = "TELECONSULT_SHARE_PRESCRIPTION_DONE"

fun teleconsultSharePrescriptionMedicineTestTag(index: Int) = "TELECONSULT_SHARE_PRESCRIPTION_MEDICINE_$index"

private const val PRESCRIPTION_IMAGE_WIDTH = 1500f

@Composable
fun TeleconsultSharePrescriptionScreenView(
    patientNameGenderAge: String?,
    patientAddress: String?,
    prescriptionDate: String?,
    medicines: List<TeleconsultSharePrescriptionItem>,
    instructions: String,
    signature: ImageBitmap?,
    medicalRegistrationId: String?,
    isDownloadInProgress: Boolean,
    isShareInProgress: Boolean,
    onBackClick: () -> Unit,
    onDownloadClick: (Bitmap) -> Unit,
    onShareClick: (Bitmap) -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val prescriptionLayer = rememberGraphicsLayer()
  val coroutineScope = rememberCoroutineScope()

  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(TELECONSULT_SHARE_PRESCRIPTION_BACK_TEST_TAG),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null
            )
          }
        },
        title = {
          Text(
              text = stringResource(R.string.screen_teleconsult_share_prescription_title),
              maxLines = 1
          )
        }
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_16),
                end = dimensionResource(R.dimen.spacing_24),
                bottom = dimensionResource(R.dimen.spacing_16)
            )
    ) {
      Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(dimensionResource(R.dimen.spacing_4)),
          elevation = dimensionResource(R.dimen.spacing_2)
      ) {
        PrescriptionContent(
            modifier = Modifier
                .drawWithContent {
                  prescriptionLayer.record {
                    this@drawWithContent.drawContent()
                  }
                  drawLayer(prescriptionLayer)
                }
                .testTag(TELECONSULT_SHARE_PRESCRIPTION_CONTENT_TEST_TAG),
            patientNameGenderAge = patientNameGenderAge,
            patientAddress = patientAddress,
            prescriptionDate = prescriptionDate,
            medicines = medicines,
            instructions = instructions,
            signature = signature,
            medicalRegistrationId = medicalRegistrationId
        )
      }
    }

    ButtonFrame {
      Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top
      ) {
        ProgressButton(
            modifier = Modifier
                .weight(1f)
                .padding(
                    start = dimensionResource(R.dimen.spacing_16),
                    end = dimensionResource(R.dimen.spacing_8)
                )
                .testTag(TELECONSULT_SHARE_PRESCRIPTION_DOWNLOAD_TEST_TAG),
            text = stringResource(R.string.screen_teleconsult_share_prescription_download),
            iconRes = R.drawable.ic_prescription_download,
            isInProgress = isDownloadInProgress,
            onClick = {
              coroutineScope.launch { onDownloadClick(prescriptionBitmap(prescriptionLayer)) }
            }
        )

        SimpleGreenTheme {
          ProgressButton(
              modifier = Modifier
                  .weight(1f)
                  .padding(
                      start = dimensionResource(R.dimen.spacing_8),
                      end = dimensionResource(R.dimen.spacing_16),
                      bottom = dimensionResource(R.dimen.spacing_16)
                  )
                  .testTag(TELECONSULT_SHARE_PRESCRIPTION_SHARE_TEST_TAG),
              text = stringResource(R.string.screen_teleconsult_share_prescription_share),
              iconRes = R.drawable.ic_whatsapp,
              isInProgress = isShareInProgress,
              onClick = {
                coroutineScope.launch { onShareClick(prescriptionBitmap(prescriptionLayer)) }
              }
          )
        }
      }

      OutlinedButton(
          modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = dimensionResource(R.dimen.spacing_16))
              .testTag(TELECONSULT_SHARE_PRESCRIPTION_DONE_TEST_TAG),
          onClick = onDoneClick,
          colors = ButtonDefaults.outlinedButtonColors(backgroundColor = ComposeColor.Transparent),
          contentPadding = buttonContentPadding()
      ) {
        Text(
            text = stringResource(R.string.screen_teleconsult_share_prescription_done).uppercase(),
            textAlign = TextAlign.Center
        )
      }
    }
  }
}

@Composable
private fun PrescriptionContent(
    patientNameGenderAge: String?,
    patientAddress: String?,
    prescriptionDate: String?,
    medicines: List<TeleconsultSharePrescriptionItem>,
    instructions: String,
    signature: ImageBitmap?,
    medicalRegistrationId: String?,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .padding(dimensionResource(R.dimen.spacing_16))
  ) {
    Text(
        text = stringResource(R.string.screen_teleconsult_share_prescription_teleconsult_prescription).uppercase(),
        style = SimpleTheme.typography.tag,
        color = SimpleTheme.colors.onSurface67
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_12))
            .testTag(TELECONSULT_SHARE_PRESCRIPTION_PATIENT_TEST_TAG),
        text = patientNameGenderAge.orEmpty(),
        style = SimpleTheme.typography.body0Medium,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_4))
            .testTag(TELECONSULT_SHARE_PRESCRIPTION_ADDRESS_TEST_TAG),
        text = patientAddress.orEmpty(),
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.onSurface67
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_12))
            .testTag(TELECONSULT_SHARE_PRESCRIPTION_DATE_TEST_TAG),
        text = prescriptionDate.orEmpty(),
        style = SimpleTheme.typography.body2Bold,
        color = SimpleTheme.colors.onSurface67
    )

    PrescriptionDivider()

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_12)),
        text = stringResource(R.string.screen_teleconsult_share_prescription_medicines),
        style = SimpleTheme.typography.body0Medium,
        color = SimpleTheme.colors.material.onSurface
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_8))
    ) {
      medicines.forEachIndexed { index, item ->
        MedicineRow(
            modifier = Modifier.testTag(teleconsultSharePrescriptionMedicineTestTag(index)),
            item = item
        )
      }
    }

    PrescriptionDivider()

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_12)),
        text = stringResource(R.string.screen_teleconsult_share_prescription_instructions),
        style = SimpleTheme.typography.body0Medium,
        color = SimpleTheme.colors.material.onSurface
    )

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_8))
            .testTag(TELECONSULT_SHARE_PRESCRIPTION_INSTRUCTIONS_TEST_TAG),
        text = instructions,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.onSurface67
    )

    PrescriptionDivider()

    val signatureModifier = Modifier
        .align(Alignment.CenterHorizontally)
        .padding(top = dimensionResource(R.dimen.spacing_16))
        .height(dimensionResource(R.dimen.spacing_32))

    if (signature != null) {
      Image(
          modifier = signatureModifier.testTag(TELECONSULT_SHARE_PRESCRIPTION_SIGNATURE_TEST_TAG),
          bitmap = signature,
          contentDescription = null,
          contentScale = ContentScale.Fit
      )
    } else {
      Spacer(modifier = signatureModifier)
    }

    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.spacing_16))
            .testTag(TELECONSULT_SHARE_PRESCRIPTION_REGISTRATION_ID_TEST_TAG),
        text = if (medicalRegistrationId != null) {
          stringResource(R.string.screen_teleconsult_share_prescription_medical_registration_id, medicalRegistrationId)
        } else {
          ""
        },
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.onSurface67
    )
  }
}

@Composable
private fun PrescriptionDivider() {
  Divider(
      modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_12)),
      color = SimpleTheme.colors.onSurface11
  )
}

@Composable
private fun MedicineRow(
    item: TeleconsultSharePrescriptionItem,
    modifier: Modifier = Modifier,
) {
  val prescribedDrug = item.prescribedDrug
  val frequency = prescribedDrug.frequency ?: item.defaultFrequency
  val durationInDays = prescribedDrug.durationInDays ?: item.defaultDuration.toDays().toInt()

  Row(modifier = modifier.fillMaxWidth()) {
    Text(
        text = stringResource(R.string.list_item_teleconsult_share_prescription_medicines_icon),
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )
    Text(
        modifier = Modifier
            .weight(1f)
            .padding(start = dimensionResource(R.dimen.spacing_8)),
        text = stringResource(
            R.string.list_item_teleconsult_share_prescription_medicines_name,
            prescribedDrug.name,
            prescribedDrug.dosage.toString(),
            frequency,
            durationInDays.toString()
        ),
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

@Composable
private fun ProgressButton(
    text: String,
    @DrawableRes iconRes: Int,
    isInProgress: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  ProgressFilledButton(
      modifier = modifier,
      isInProgress = isInProgress,
      contentPadding = buttonContentPadding(),
      onClick = onClick
  ) {
    Icon(
        painter = painterResource(iconRes),
        contentDescription = null
    )
    Spacer(modifier = Modifier.size(dimensionResource(R.dimen.spacing_8)))
    Text(
        text = text.uppercase(),
        textAlign = TextAlign.Center
    )
  }
}

@Composable
private fun buttonContentPadding() = PaddingValues(
    horizontal = dimensionResource(R.dimen.spacing_16),
    vertical = dimensionResource(R.dimen.spacing_4)
)

private suspend fun prescriptionBitmap(layer: GraphicsLayer): Bitmap {
  val source = layer.toImageBitmap().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
  return scaledPrescriptionBitmap(source)
}

private fun scaledPrescriptionBitmap(source: Bitmap): Bitmap {
  val sourceWidth = source.width.toFloat()
  val sourceHeight = source.height.toFloat()
  val scaleFactor = PRESCRIPTION_IMAGE_WIDTH / sourceWidth

  val bitmapWidth = (sourceWidth * scaleFactor).toInt()
  val bitmapHeight = (sourceHeight * scaleFactor).toInt()
  val bitmap = createBitmap(bitmapWidth, bitmapHeight)
  val canvas = Canvas(bitmap).apply {
    drawColor(Color.WHITE)
  }

  val matrix = Matrix().apply {
    postScale(scaleFactor, scaleFactor)
  }

  canvas.drawBitmap(source, matrix, null)
  return bitmap
}

@Preview
@Composable
private fun TeleconsultSharePrescriptionScreenViewPreview() {
  SimpleTheme {
    Surface {
      TeleconsultSharePrescriptionScreenView(
          patientNameGenderAge = "Anish Acharya, M, 56",
          patientAddress = "House No. 14, Street No. 10/11, Guru Gobind Singh Nagar",
          prescriptionDate = "15-Sep-2020",
          medicines = previewMedicines(),
          instructions = "Remind to come back in 30 days",
          signature = remember { previewSignature() },
          medicalRegistrationId = "637835171",
          isDownloadInProgress = false,
          isShareInProgress = false,
          onBackClick = {},
          onDownloadClick = {},
          onShareClick = {},
          onDoneClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun TeleconsultSharePrescriptionScreenViewLongTextPreview() {
  SimpleTheme {
    Surface {
      TeleconsultSharePrescriptionScreenView(
          patientNameGenderAge = "Venkata Subrahmanya Lakshminarayana Chakravarthy Ramaswamy, M, 56",
          patientAddress = "House No. 14, Street No. 10/11, Guru Gobind Singh Nagar, Near the old water tank, Bathinda",
          prescriptionDate = "15-Sep-2020",
          medicines = previewMedicines(),
          instructions = "Take the medicines after food every day, and come back for a blood pressure check after 30 days",
          signature = null,
          medicalRegistrationId = "637835171",
          isDownloadInProgress = true,
          isShareInProgress = false,
          onBackClick = {},
          onDownloadClick = {},
          onShareClick = {},
          onDoneClick = {}
      )
    }
  }
}

private fun previewMedicines(): List<TeleconsultSharePrescriptionItem> = TeleconsultSharePrescriptionItem.from(
    medicines = listOf(
        previewDrug(uuid = "3f1b2c4d-5e6f-4a7b-8c9d-0e1f2a3b4c01", name = "Amlodipine", dosage = "5 mg", durationInDays = 30),
        previewDrug(uuid = "3f1b2c4d-5e6f-4a7b-8c9d-0e1f2a3b4c02", name = "Telmisartan", dosage = "40 mg", durationInDays = null)
    ),
    defaultDuration = Duration.ofDays(30),
    defaultFrequency = MedicineFrequency.OD
)

private fun previewDrug(uuid: String, name: String, dosage: String, durationInDays: Int?) = PrescribedDrug(
    uuid = UUID.fromString(uuid),
    name = name,
    dosage = dosage,
    rxNormCode = null,
    isDeleted = false,
    isProtocolDrug = true,
    patientUuid = UUID.fromString("7b4a5f1f-3a4f-4b7e-9d2c-1f1d6c8f6a01"),
    facilityUuid = UUID.fromString("0f2a1e5b-8c3d-4e6f-9a1b-2c3d4e5f6a02"),
    syncStatus = SyncStatus.DONE,
    timestamps = Timestamps(
        createdAt = Instant.parse("2020-09-15T00:00:00Z"),
        updatedAt = Instant.parse("2020-09-15T00:00:00Z"),
        deletedAt = null
    ),
    frequency = MedicineFrequency.BD,
    durationInDays = durationInDays,
    teleconsultationId = null
)
