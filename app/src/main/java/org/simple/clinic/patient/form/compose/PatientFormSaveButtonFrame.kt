package org.simple.clinic.patient.form.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.ButtonFrame
import org.simple.clinic.common.ui.components.ProgressFilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun PatientFormSaveButtonFrame(
    text: String,
    isSaving: Boolean,
    onSaveClick: () -> Unit,
    buttonTestTag: String,
    progressTestTag: String,
) {
  ButtonFrame {
    ProgressFilledButton(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(buttonTestTag),
        progressModifier = Modifier.testTag(progressTestTag),
        isInProgress = isSaving,
        onClick = onSaveClick
    ) {
      Text(text = text.uppercase())
    }
  }
}

@Preview
@Composable
private fun PatientFormSaveButtonFramePreview() {
  SimpleTheme {
    PatientFormSaveButtonFrame(
        text = stringResource(R.string.patientedit_save_patient),
        isSaving = false,
        onSaveClick = {},
        buttonTestTag = "",
        progressTestTag = ""
    )
  }
}

@Preview
@Composable
private fun PatientFormSaveButtonFrameSavingPreview() {
  SimpleTheme {
    PatientFormSaveButtonFrame(
        text = stringResource(R.string.patientedit_save_patient),
        isSaving = true,
        onSaveClick = {},
        buttonTestTag = "",
        progressTestTag = ""
    )
  }
}
