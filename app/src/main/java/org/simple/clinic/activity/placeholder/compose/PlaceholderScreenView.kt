package org.simple.clinic.activity.placeholder.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

const val PLACEHOLDER_LOADING_TEST_TAG = "PLACEHOLDER_LOADING"

@Composable
fun PlaceholderScreenView(
    showLoading: Boolean,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.placeholder_loading_title),
    message: String = stringResource(R.string.placeholder_loading_message),
) {
  Box(modifier = modifier.fillMaxSize()) {
    if (showLoading) {
      val progressSize = dimensionResource(R.dimen.spacing_44)
      val progressMarginBottom = dimensionResource(R.dimen.spacing_48)

      Column(
          modifier = Modifier
              .align(Alignment.Center)
              .padding(horizontal = dimensionResource(R.dimen.spacing_32))
              .testTag(PLACEHOLDER_LOADING_TEST_TAG),
          horizontalAlignment = Alignment.CenterHorizontally
      ) {
        CircularProgressIndicator(modifier = Modifier.size(progressSize))
        Spacer(modifier = Modifier.height(progressMarginBottom))
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = title,
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.h6,
            color = SimpleTheme.colors.onSurface67
        )
        Text(
            modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_12)),
            text = message,
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.subtitle1,
            color = SimpleTheme.colors.onSurface67
        )
        Spacer(modifier = Modifier.height(progressSize + progressMarginBottom))
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun PlaceholderScreenViewPreview() {
  SimpleTheme {
    PlaceholderScreenView(showLoading = true)
  }
}

@Preview(showBackground = true, locale = "bn-rBD")
@Composable
private fun PlaceholderScreenViewLongTextPreview() {
  SimpleTheme {
    PlaceholderScreenView(
        showLoading = true,
        title = "অনুগ্রহ করে অপেক্ষা করুন, অ্যাপটি আপনার জন্য প্রস্তুত করা হচ্ছে",
        message = "ডাটাবেস রক্ষণাবেক্ষণ চলছে। এতে মাত্র এক মিনিট সময় লাগবে। অনুগ্রহ করে অ্যাপটি বন্ধ করবেন না এবং আপনার ফোন চালু রাখুন।"
    )
  }
}
