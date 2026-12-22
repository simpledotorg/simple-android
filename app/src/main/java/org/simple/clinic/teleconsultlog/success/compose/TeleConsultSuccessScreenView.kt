package org.simple.clinic.teleconsultlog.success.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.FilledButton
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleInverseTheme
import org.simple.clinic.common.ui.theme.SimpleTheme

const val TELECONSULT_SUCCESS_BACK_TEST_TAG = "TELECONSULT_SUCCESS_BACK"
const val TELECONSULT_SUCCESS_TITLE_TEST_TAG = "TELECONSULT_SUCCESS_TITLE"
const val TELECONSULT_SUCCESS_YES_TEST_TAG = "TELECONSULT_SUCCESS_YES"
const val TELECONSULT_SUCCESS_NO_TEST_TAG = "TELECONSULT_SUCCESS_NO"

@Composable
fun TeleConsultSuccessScreenView(
    title: String,
    onBackClick: () -> Unit,
    onYesClick: () -> Unit,
    onNoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(TELECONSULT_SUCCESS_BACK_TEST_TAG),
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
              modifier = Modifier.testTag(TELECONSULT_SUCCESS_TITLE_TEST_TAG),
              text = title,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
        }
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
      Column(
          modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_16)),
          horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Image(
            painter = painterResource(R.drawable.ic_check_circle),
            contentDescription = null
        )
        Text(
            modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_8)),
            text = stringResource(R.string.screen_teleconsult_success_teleconsult_recorded),
            style = SimpleTheme.typography.body0,
            color = SimpleTheme.colors.material.onSurface
        )
      }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            topStart = dimensionResource(R.dimen.spacing_4),
            topEnd = dimensionResource(R.dimen.spacing_4)
        )
    ) {
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
      ) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_24)),
            text = stringResource(R.string.screen_teleconsult_success_add_prescription),
            textAlign = TextAlign.Center,
            style = SimpleTheme.typography.material.h6,
            color = SimpleTheme.colors.material.onSurface
        )

        FilledButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimensionResource(R.dimen.spacing_16),
                    end = dimensionResource(R.dimen.spacing_16),
                    bottom = dimensionResource(R.dimen.spacing_16)
                )
                .testTag(TELECONSULT_SUCCESS_YES_TEST_TAG),
            onClick = onYesClick
        ) {
          Text(text = stringResource(R.string.screen_teleconsult_success_yes).uppercase())
        }

        SimpleInverseTheme {
          FilledButton(
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(
                      start = dimensionResource(R.dimen.spacing_16),
                      end = dimensionResource(R.dimen.spacing_16),
                      bottom = dimensionResource(R.dimen.spacing_16)
                  )
                  .testTag(TELECONSULT_SUCCESS_NO_TEST_TAG),
              onClick = onNoClick
          ) {
            Text(text = stringResource(R.string.screen_teleconsult_success_no).uppercase())
          }
        }
      }
    }
  }
}

@Preview
@Composable
private fun TeleConsultSuccessScreenViewPreview() {
  SimpleTheme {
    Surface {
      TeleConsultSuccessScreenView(
          title = "Anish Acharya, M, 43",
          onBackClick = {},
          onYesClick = {},
          onNoClick = {}
      )
    }
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun TeleConsultSuccessScreenViewLongTextPreview() {
  SimpleTheme {
    Surface {
      TeleConsultSuccessScreenView(
          title = "Venkata Subrahmanya Lakshminarayana Chakravarthy Ramaswamy, M, 43",
          onBackClick = {},
          onYesClick = {},
          onNoClick = {}
      )
    }
  }
}
