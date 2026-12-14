package org.simple.clinic.teleconsultlog.teleconsultrecord.screen.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultationType

const val TELECONSULT_RECORD_BACK_TEST_TAG = "TELECONSULT_RECORD_BACK"
const val TELECONSULT_RECORD_TITLE_TEST_TAG = "TELECONSULT_RECORD_TITLE"
const val TELECONSULT_RECORD_AUDIO_TEST_TAG = "TELECONSULT_RECORD_AUDIO"
const val TELECONSULT_RECORD_VIDEO_TEST_TAG = "TELECONSULT_RECORD_VIDEO"
const val TELECONSULT_RECORD_MESSAGE_TEST_TAG = "TELECONSULT_RECORD_MESSAGE"
const val TELECONSULT_RECORD_PATIENT_TOOK_MEDICINES_TEST_TAG = "TELECONSULT_RECORD_PATIENT_TOOK_MEDICINES"
const val TELECONSULT_RECORD_PATIENT_CONSENTED_TEST_TAG = "TELECONSULT_RECORD_PATIENT_CONSENTED"
const val TELECONSULT_RECORD_DONE_TEST_TAG = "TELECONSULT_RECORD_DONE"
const val TELECONSULT_RECORD_DONE_PROGRESS_TEST_TAG = "TELECONSULT_RECORD_DONE_PROGRESS"

@Composable
fun TeleconsultRecordScreenView(
    title: String,
    teleconsultationType: TeleconsultationType?,
    patientTookMedicines: Boolean,
    patientConsented: Boolean,
    isDoneInProgress: Boolean,
    onBackClick: () -> Unit,
    onTeleconsultationTypeSelected: (TeleconsultationType) -> Unit,
    onPatientTookMedicinesChange: (Boolean) -> Unit,
    onPatientConsentedChange: (Boolean) -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(TELECONSULT_RECORD_BACK_TEST_TAG),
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
              modifier = Modifier.testTag(TELECONSULT_RECORD_TITLE_TEST_TAG),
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
    ) {
      Text(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_16),
                  end = dimensionResource(R.dimen.spacing_16)
              ),
          text = stringResource(R.string.screen_teleconsult_record).uppercase(),
          style = SimpleTheme.typography.tag,
          color = SimpleTheme.colors.onSurface67
      )

      Card(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_8),
                  top = dimensionResource(R.dimen.spacing_12),
                  end = dimensionResource(R.dimen.spacing_8)
              )
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(
                      start = dimensionResource(R.dimen.spacing_16),
                      top = dimensionResource(R.dimen.spacing_16)
                  ),
              text = stringResource(R.string.screen_teleconsult_record_type),
              style = SimpleTheme.typography.subtitle1Medium,
              color = SimpleTheme.colors.material.onSurface
          )

          Column(
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(
                      start = dimensionResource(R.dimen.spacing_8),
                      top = dimensionResource(R.dimen.spacing_8),
                      end = dimensionResource(R.dimen.spacing_16),
                      bottom = dimensionResource(R.dimen.spacing_8)
                  )
                  .selectableGroup()
          ) {
            TeleconsultationTypeRadioButton(
                modifier = Modifier.testTag(TELECONSULT_RECORD_AUDIO_TEST_TAG),
                text = stringResource(R.string.screen_teleconsult_record_type_audio),
                selected = teleconsultationType == TeleconsultationType.Audio,
                onClick = { onTeleconsultationTypeSelected(TeleconsultationType.Audio) }
            )
            TeleconsultationTypeRadioButton(
                modifier = Modifier.testTag(TELECONSULT_RECORD_VIDEO_TEST_TAG),
                text = stringResource(R.string.screen_teleconsult_record_type_video),
                selected = teleconsultationType == TeleconsultationType.Video,
                onClick = { onTeleconsultationTypeSelected(TeleconsultationType.Video) }
            )
            TeleconsultationTypeRadioButton(
                modifier = Modifier.testTag(TELECONSULT_RECORD_MESSAGE_TEST_TAG),
                text = stringResource(R.string.screen_teleconsult_record_type_message),
                selected = teleconsultationType == TeleconsultationType.Message,
                onClick = { onTeleconsultationTypeSelected(TeleconsultationType.Message) }
            )
          }
        }
      }

      Card(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_8),
                  top = dimensionResource(R.dimen.spacing_8),
                  end = dimensionResource(R.dimen.spacing_8),
                  bottom = dimensionResource(R.dimen.spacing_8)
              )
      ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimensionResource(R.dimen.spacing_8),
                    top = dimensionResource(R.dimen.spacing_16),
                    end = dimensionResource(R.dimen.spacing_16),
                    bottom = dimensionResource(R.dimen.spacing_16)
                )
        ) {
          LabelledCheckbox(
              modifier = Modifier.testTag(TELECONSULT_RECORD_PATIENT_TOOK_MEDICINES_TEST_TAG),
              text = stringResource(R.string.screen_teleconsult_record_patient_took_medicine),
              checked = patientTookMedicines,
              onCheckedChange = onPatientTookMedicinesChange
          )
          LabelledCheckbox(
              modifier = Modifier
                  .padding(top = dimensionResource(R.dimen.spacing_16))
                  .testTag(TELECONSULT_RECORD_PATIENT_CONSENTED_TEST_TAG),
              text = stringResource(R.string.screen_teleconsult_record_patient_consented),
              checked = patientConsented,
              onCheckedChange = onPatientConsentedChange
          )
        }
      }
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
              .testTag(TELECONSULT_RECORD_DONE_TEST_TAG),
          onClick = {
            if (!isDoneInProgress) onDoneClick()
          }
      ) {
        if (isDoneInProgress) {
          CircularProgressIndicator(
              modifier = Modifier
                  .size(dimensionResource(R.dimen.spacing_24))
                  .testTag(TELECONSULT_RECORD_DONE_PROGRESS_TEST_TAG),
              color = SimpleTheme.colors.material.onPrimary
          )
        } else {
          Icon(
              painter = painterResource(R.drawable.ic_done_24dp),
              contentDescription = null
          )
          Spacer(modifier = Modifier.size(dimensionResource(R.dimen.spacing_8)))
          Text(text = stringResource(R.string.screen_teleconsult_record_done).uppercase())
        }
      }
    }
  }
}

@Composable
private fun TeleconsultationTypeRadioButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
      verticalAlignment = Alignment.CenterVertically
  ) {
    RadioButton(
        selected = selected,
        onClick = null,
        colors = RadioButtonDefaults.colors(selectedColor = colorResource(R.color.simple_light_blue_500))
    )
    Text(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_8)),
        text = text,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

@Composable
private fun LabelledCheckbox(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Checkbox(
        checked = checked,
        onCheckedChange = null,
        colors = CheckboxDefaults.colors(checkedColor = colorResource(R.color.simple_light_blue_500))
    )
    Text(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_8)),
        text = text,
        style = SimpleTheme.typography.material.body1,
        color = SimpleTheme.colors.material.onSurface
    )
  }
}

@Preview
@Composable
private fun TeleconsultRecordScreenViewPreview() {
  SimpleTheme {
    Surface {
      TeleconsultRecordScreenView(
          title = "Anish Acharya, M, 47",
          teleconsultationType = TeleconsultationType.Audio,
          patientTookMedicines = true,
          patientConsented = true,
          isDoneInProgress = false,
          onBackClick = {},
          onTeleconsultationTypeSelected = {},
          onPatientTookMedicinesChange = {},
          onPatientConsentedChange = {},
          onDoneClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun TeleconsultRecordScreenViewLongTextPreview() {
  SimpleTheme {
    Surface {
      TeleconsultRecordScreenView(
          title = "Venkata Subrahmanya Lakshminarayana Chakravarthy Ramaswamy, M, 47",
          teleconsultationType = TeleconsultationType.Message,
          patientTookMedicines = false,
          patientConsented = true,
          isDoneInProgress = true,
          onBackClick = {},
          onTeleconsultationTypeSelected = {},
          onPatientTookMedicinesChange = {},
          onPatientConsentedChange = {},
          onDoneClick = {}
      )
    }
  }
}
