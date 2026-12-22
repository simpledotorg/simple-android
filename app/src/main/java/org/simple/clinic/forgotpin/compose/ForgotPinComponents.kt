package org.simple.clinic.forgotpin.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

internal const val FORGOT_PIN_LENGTH = 4

@Composable
fun FacilityNameLabel(
    facilityName: String,
    modifier: Modifier = Modifier
) {
  Row(
      modifier = modifier.padding(dimensionResource(R.dimen.spacing_8)),
      verticalAlignment = Alignment.CenterVertically
  ) {
    Image(
        painter = painterResource(R.drawable.ic_location_20dp),
        contentDescription = null
    )
    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_8)))
    Text(
        modifier = Modifier.weight(1f, fill = false),
        text = facilityName,
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.onToolbarPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun ForgotPinCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
  Box(modifier = modifier.fillMaxWidth()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(SimpleTheme.colors.toolbarPrimary)
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimensionResource(R.dimen.spacing_24)),
        shape = RoundedCornerShape(2.dp),
        elevation = 1.dp
    ) {
      content()
    }
  }
}

@Preview
@Composable
private fun FacilityNameLabelPreview() {
  SimpleTheme {
    Box(modifier = Modifier.background(SimpleTheme.colors.toolbarPrimary)) {
      FacilityNameLabel(facilityName = "CHC Bucho")
    }
  }
}

@Preview
@Composable
private fun FacilityNameLabelLongTextPreview() {
  SimpleTheme {
    Box(modifier = Modifier.background(SimpleTheme.colors.toolbarPrimary)) {
      FacilityNameLabel(facilityName = "Community Health Centre Bucho Kalan, a really long facility name that does not fit")
    }
  }
}
