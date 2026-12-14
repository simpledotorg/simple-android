package org.simple.clinic.teleconsultlog.prescription.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.prescription.patientinfo.compose.TeleconsultPatientInfoContent

const val TELECONSULT_PRESCRIPTION_BACK_TEST_TAG = "TELECONSULT_PRESCRIPTION_BACK"
const val TELECONSULT_PRESCRIPTION_TITLE_TEST_TAG = "TELECONSULT_PRESCRIPTION_TITLE"
const val TELECONSULT_PRESCRIPTION_NEXT_TEST_TAG = "TELECONSULT_PRESCRIPTION_NEXT"

@Composable
fun TeleconsultPrescriptionScreenView(
    title: String,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    patientInfo: @Composable () -> Unit,
    medicines: @Composable () -> Unit,
    doctorInfo: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(TELECONSULT_PRESCRIPTION_BACK_TEST_TAG),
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
              modifier = Modifier.testTag(TELECONSULT_PRESCRIPTION_TITLE_TEST_TAG),
              text = title,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
        }
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.spacing_8)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_8))
    ) {
      patientInfo()
      medicines()
      doctorInfo()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(SimpleTheme.colors.material.primaryVariant)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(dimensionResource(R.dimen.spacing_12))
    ) {
      FilledButton(
          modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = dimensionResource(R.dimen.spacing_8))
              .testTag(TELECONSULT_PRESCRIPTION_NEXT_TEST_TAG),
          onClick = onNextClick
      ) {
        Text(text = stringResource(R.string.screen_teleconsult_prescription_next).uppercase())
      }
    }
  }
}

@Preview
@Composable
private fun TeleconsultPrescriptionScreenViewPreview() {
  SimpleTheme {
    Surface {
      TeleconsultPrescriptionScreenView(
          title = "Anish Acharya, M, 56",
          onBackClick = {},
          onNextClick = {},
          patientInfo = {
            TeleconsultPatientInfoContent(
                patientNameGenderAge = "Anish Acharya, M, 56",
                patientAddress = "House No. 14, Street No. 10/11, Guru Gobind Singh Nagar",
                prescriptionDate = "15-Sep-2020"
            )
          },
          medicines = {},
          doctorInfo = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun TeleconsultPrescriptionScreenViewLongTextPreview() {
  SimpleTheme {
    Surface {
      TeleconsultPrescriptionScreenView(
          title = "Venkata Subrahmanya Lakshminarayana Chakravarthy Ramaswamy, M, 56",
          onBackClick = {},
          onNextClick = {},
          patientInfo = {
            TeleconsultPatientInfoContent(
                patientNameGenderAge = "Venkata Subrahmanya Lakshminarayana Chakravarthy Ramaswamy, M, 56",
                patientAddress = "House No. 14, Street No. 10/11, Guru Gobind Singh Nagar, Near the old water tank",
                prescriptionDate = "15-Sep-2020"
            )
          },
          medicines = {},
          doctorInfo = {}
      )
    }
  }
}
