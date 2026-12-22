package org.simple.clinic.patient.form.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun PatientFormIdentifierRow(
    identifier: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Transparent,
    backgroundShape: Shape = RectangleShape,
    contentPadding: PaddingValues = PaddingValues(dimensionResource(R.dimen.spacing_4)),
    iconToTextSpacing: Dp = dimensionResource(R.dimen.spacing_12),
    textColor: Color = SimpleTheme.colors.material.onSurface,
) {
  Row(
      modifier = modifier
          .fillMaxWidth()
          .background(color = backgroundColor, shape = backgroundShape)
          .padding(contentPadding),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
        painter = painterResource(R.drawable.patient_id_card),
        contentDescription = null,
        tint = SimpleTheme.colors.onSurface67
    )
    Spacer(modifier = Modifier.width(iconToTextSpacing))
    Text(
        text = identifier,
        style = SimpleTheme.typography.body1Numeric,
        color = textColor
    )
  }
}

@Preview
@Composable
private fun PatientFormIdentifierRowPreview() {
  SimpleTheme {
    Surface {
      Column {
        PatientFormIdentifierRow(
            identifier = "123 4567",
            backgroundColor = colorResource(org.simple.clinic.common.R.color.simple_yellow_100),
            backgroundShape = SimpleTheme.shapes.small
        )
        PatientFormIdentifierRow(
            modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)),
            identifier = "12-3456-7890-1234",
            contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_8)),
            iconToTextSpacing = dimensionResource(R.dimen.spacing_8)
        )
      }
    }
  }
}
