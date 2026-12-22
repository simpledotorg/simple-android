package org.simple.clinic.patient.form.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.SimpleRadioButton
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.patient.Gender

fun patientFormGenderTestTag(gender: Gender) = "PATIENT_FORM_GENDER_${gender.javaClass.simpleName}"

@Immutable
data class GenderOption(
    val gender: Gender,
    val label: String,
)

@Composable
fun GenderRadioGroup(
    options: List<GenderOption>,
    selectedGender: Gender?,
    onGenderChange: (Gender) -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
  ) {
    options.forEachIndexed { index, (gender, label) ->
      val isSelected = gender == selectedGender
      val isTransgender = gender == Gender.Transgender

      Row(
          modifier = Modifier
              .then(if (isTransgender) Modifier.weight(1f, fill = false) else Modifier)
              .then(if (index == 0) Modifier.offset(x = -dimensionResource(R.dimen.spacing_2)) else Modifier.padding(start = dimensionResource(R.dimen.spacing_16)))
              .defaultMinSize(minHeight = dimensionResource(R.dimen.spacing_48))
              .selectable(
                  selected = isSelected,
                  role = Role.RadioButton,
                  onClick = {
                    if (!isSelected) onGenderChange(gender)
                  }
              )
              .testTag(patientFormGenderTestTag(gender)),
          verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
            modifier = Modifier.width(dimensionResource(R.dimen.spacing_32)),
            contentAlignment = Alignment.Center
        ) {
          SimpleRadioButton(
              selected = isSelected,
              onClick = null
          )
        }
        Text(
            text = label,
            style = SimpleTheme.typography.material.body2,
            color = if (isSelected) SimpleTheme.colors.material.onSurface else SimpleTheme.colors.onSurface67,
            maxLines = if (isTransgender) 1 else Int.MAX_VALUE,
            overflow = if (isTransgender) TextOverflow.Ellipsis else TextOverflow.Clip
        )
      }
    }
  }
}


@Preview
@Composable
private fun GenderRadioGroupPreview() {
  SimpleTheme {
    GenderRadioGroup(
        options = listOf(
            GenderOption(Gender.Female, stringResource(R.string.gender_female)),
            GenderOption(Gender.Male, stringResource(R.string.gender_male)),
            GenderOption(Gender.Transgender, stringResource(R.string.gender_transgender))
        ),
        selectedGender = Gender.Male,
        onGenderChange = {}
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun GenderRadioGroupBanglaPreview() {
  SimpleTheme {
    GenderRadioGroup(
        options = listOf(
            GenderOption(Gender.Female, stringResource(R.string.gender_female)),
            GenderOption(Gender.Male, stringResource(R.string.gender_male)),
            GenderOption(Gender.Transgender, stringResource(R.string.gender_transgender))
        ),
        selectedGender = Gender.Transgender,
        onGenderChange = {}
    )
  }
}
