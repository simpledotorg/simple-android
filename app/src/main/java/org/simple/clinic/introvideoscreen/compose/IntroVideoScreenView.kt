package org.simple.clinic.introvideoscreen.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.theme.SimpleTheme

const val INTRO_VIDEO_SKIP_TEST_TAG = "INTRO_VIDEO_SKIP"
const val INTRO_VIDEO_THUMBNAIL_TEST_TAG = "INTRO_VIDEO_THUMBNAIL"
const val INTRO_VIDEO_WATCH_VIDEO_TEST_TAG = "INTRO_VIDEO_WATCH_VIDEO"

private const val SUBTITLE_ALPHA = 0.34f

@Composable
fun IntroVideoScreenView(
    videoDuration: String,
    onVideoClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.screenintrovideo_how_to_use_simple_app),
) {
  val contentColor = colorResource(R.color.white)

  Column(
      modifier = modifier
          .fillMaxSize()
          .background(colorResource(R.color.simple_dark_blue_800))
  ) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                top = dimensionResource(R.dimen.spacing_16),
                end = dimensionResource(R.dimen.spacing_8)
            ),
        contentAlignment = Alignment.TopEnd
    ) {
      SkipButton(onClick = onSkipClick)
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
          text = title,
          textAlign = TextAlign.Center,
          style = SimpleTheme.typography.material.h6,
          color = contentColor
      )

      Text(
          modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_24)),
          text = stringResource(R.string.simple_video_duration, videoDuration),
          style = SimpleTheme.typography.material.body2,
          color = contentColor.copy(alpha = SUBTITLE_ALPHA)
      )

      Image(
          modifier = Modifier
              .fillMaxWidth()
              .height(dimensionResource(R.dimen.intro_video_height))
              .clickable(role = Role.Button, onClick = onVideoClick)
              .testTag(INTRO_VIDEO_THUMBNAIL_TEST_TAG),
          painter = painterResource(R.drawable.thumbnail_simple_video),
          contentDescription = null,
          contentScale = ContentScale.Fit
      )

      FilledButton(
          modifier = Modifier
              .fillMaxWidth()
              .padding(
                  start = dimensionResource(R.dimen.spacing_16),
                  top = dimensionResource(R.dimen.spacing_24),
                  end = dimensionResource(R.dimen.spacing_16)
              )
              .testTag(INTRO_VIDEO_WATCH_VIDEO_TEST_TAG),
          icon = {
            Icon(
                painter = painterResource(R.drawable.ic_play_circle_filled_24px),
                contentDescription = null
            )
          },
          onClick = onVideoClick
      ) {
        Text(text = stringResource(R.string.screenintrovideo_watch_video).uppercase())
      }
    }
  }
}

@Composable
private fun SkipButton(onClick: () -> Unit) {
  Box(
      modifier = Modifier
          .clip(SimpleTheme.shapes.small)
          .background(colorResource(R.color.black_24))
          .clickable(role = Role.Button, onClick = onClick)
          .padding(
              horizontal = dimensionResource(R.dimen.spacing_8),
              vertical = dimensionResource(R.dimen.spacing_4)
          )
          .testTag(INTRO_VIDEO_SKIP_TEST_TAG),
      contentAlignment = Alignment.Center
  ) {
    Text(
        text = stringResource(R.string.screenintrovideo_skip).uppercase(),
        style = SimpleTheme.typography.material.button,
        color = SimpleTheme.colors.material.onPrimary
    )
  }
}

@Preview
@Composable
private fun IntroVideoScreenViewPreview() {
  SimpleTheme {
    IntroVideoScreenView(
        videoDuration = "5:07",
        onVideoClick = {},
        onSkipClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun IntroVideoScreenViewLongTextPreview() {
  SimpleTheme {
    IntroVideoScreenView(
        videoDuration = "5:07",
        title = "সিম্পল অ্যাপটি কীভাবে ব্যবহার করবেন তা জানতে এই ভিডিওটি দেখুন",
        onVideoClick = {},
        onSkipClick = {}
    )
  }
}
