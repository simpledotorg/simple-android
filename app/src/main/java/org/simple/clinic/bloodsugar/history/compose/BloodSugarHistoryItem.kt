package org.simple.clinic.bloodsugar.history.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import org.simple.clinic.R
import org.simple.clinic.bloodsugar.BloodSugarReading
import org.simple.clinic.bloodsugar.BloodSugarUnitPreference
import org.simple.clinic.bloodsugar.Fasting
import org.simple.clinic.bloodsugar.HbA1c
import org.simple.clinic.bloodsugar.PostPrandial
import org.simple.clinic.bloodsugar.Random
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.common.ui.components.ErrorText

@Composable
fun BloodSugarHistoryItem(
    reading: BloodSugarReading,
    unitPreference: BloodSugarUnitPreference,
    date: String,
    time: String?,
    isEditable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .clickable(enabled = isEditable, onClick = onClick)
          .padding(
              horizontal = dimensionResource(R.dimen.spacing_12),
              vertical = dimensionResource(R.dimen.spacing_8)
          ),
      verticalAlignment = Alignment.CenterVertically
  ) {
    val iconRes = if (reading.isLow || reading.isHigh) {
      R.drawable.ic_blood_sugar_filled
    } else {
      R.drawable.ic_blood_sugar_outline
    }

    Image(
        modifier = Modifier.size(dimensionResource(R.dimen.spacing_16)),
        painter = painterResource(iconRes),
        contentDescription = null
    )

    FlowRow(
        modifier = Modifier
            .weight(1f)
            .padding(start = dimensionResource(R.dimen.spacing_12)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_8))
    ) {
      val displayUnit = stringResource(reading.displayUnit(unitPreference))
      val displayType = stringResource(reading.displayType)
      val readingPrefix = reading.displayValue(unitPreference)
      val readingSuffix = "$displayUnit $displayType"

      Text(
          modifier = Modifier.align(Alignment.CenterVertically),
          text = "$readingPrefix${reading.displayUnitSeparator}$readingSuffix",
          style = SimpleTheme.typography.material.body1.withTextViewMetrics(),
          color = SimpleTheme.colors.material.onSurface
      )

      val levelText = when {
        reading.isLow -> stringResource(R.string.bloodsugar_level_low)
        reading.isHigh -> stringResource(R.string.bloodsugar_level_high)
        else -> null
      }

      if (levelText != null) {
        ErrorText(
            modifier = Modifier.align(Alignment.CenterVertically),
            text = levelText
        )
      }

      if (isEditable) {
        Text(
            modifier = Modifier.align(Alignment.CenterVertically),
            text = stringResource(R.string.patientsummary_edit).uppercase(),
            style = SimpleTheme.typography.material.button,
            color = SimpleTheme.colors.material.primary
        )
      }
    }

    val dateTime = if (time != null) {
      stringResource(R.string.bloodsugarhistory_blood_sugar_date_time, date, time)
    } else {
      date
    }

    val captionStyle = SimpleTheme.typography.material.caption.toSpanStyle()
    val dateTimeText = if (time != null) {
      buildAnnotatedString { withStyle(captionStyle) { append(dateTime) } }
    } else {
      AnnotatedString(dateTime)
    }

    Text(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.spacing_8)),
        text = dateTimeText,
        textAlign = TextAlign.End,
        style = SimpleTheme.typography.material.body2.withTextViewMetrics(),
        color = SimpleTheme.colors.onSurface67
    )
  }
}

private fun TextStyle.withTextViewMetrics(): TextStyle = copy(
    lineHeight = TextUnit.Unspecified,
    platformStyle = PlatformTextStyle(includeFontPadding = true)
)

@Preview
@Composable
private fun BloodSugarHistoryItemPreview() {
  SimpleTheme {
    Surface {
      BloodSugarHistoryItem(
          reading = BloodSugarReading(value = "150", type = Random),
          unitPreference = BloodSugarUnitPreference.Mg,
          date = "10-Aug-2019",
          time = null,
          isEditable = false,
          onClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun BloodSugarHistoryItemHighAndEditablePreview() {
  SimpleTheme {
    Surface {
      BloodSugarHistoryItem(
          reading = BloodSugarReading(value = "350", type = Fasting),
          unitPreference = BloodSugarUnitPreference.Mmol,
          date = "10-Aug-2019",
          time = "10:30 AM",
          isEditable = true,
          onClick = {}
      )
    }
  }
}

@Preview
@Composable
private fun BloodSugarHistoryItemLowPreview() {
  SimpleTheme {
    Surface {
      BloodSugarHistoryItem(
          reading = BloodSugarReading(value = "40", type = PostPrandial),
          unitPreference = BloodSugarUnitPreference.Mg,
          date = "10-Aug-2019",
          time = null,
          isEditable = false,
          onClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun BloodSugarHistoryItemLongTextPreview() {
  SimpleTheme {
    Surface {
      BloodSugarHistoryItem(
          reading = BloodSugarReading(value = "15.5", type = HbA1c),
          unitPreference = BloodSugarUnitPreference.Mg,
          date = "10-September-2019",
          time = "10:30 AM",
          isEditable = true,
          onClick = {}
      )
    }
  }
}
