package org.simple.clinic.common.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.common.R
import org.simple.clinic.common.ui.theme.SimpleTheme

@Composable
fun FacilityNameLabel(
    facilityName: String,
    modifier: Modifier = Modifier,
    textTestTag: String = "",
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
        modifier = Modifier
            .weight(1f, fill = false)
            .testTag(textTestTag),
        text = facilityName,
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.onToolbarPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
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
