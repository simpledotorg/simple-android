package org.simple.clinic.selectstate.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.simple.clinic.R
import org.simple.clinic.appconfig.Deployment
import org.simple.clinic.appconfig.State
import org.simple.clinic.widgets.compose.SelectableListCard
import org.simple.clinic.widgets.compose.SelectableListCardTestTags
import org.simple.clinic.widgets.compose.SelectableListItem
import org.simple.clinic.widgets.compose.selectableListItems
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.selectstate.SelectableStateItem
import java.net.URI

const val SELECT_STATE_PROGRESS_TEST_TAG = "SELECT_STATE_PROGRESS"
const val SELECT_STATE_LIST_TEST_TAG = "SELECT_STATE_LIST"
const val SELECT_STATE_ERROR_TEST_TAG = "SELECT_STATE_ERROR"
const val SELECT_STATE_RETRY_TEST_TAG = "SELECT_STATE_RETRY"
const val SELECT_STATE_TITLE_TEST_TAG = "select_state_title"

@Composable
fun SelectStateScreenView(
    showProgress: Boolean,
    states: List<SelectableStateItem>?,
    @StringRes errorMessage: Int?,
    onStateClick: (State) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.spacing_192))
            .background(SimpleTheme.colors.toolbarPrimary)
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Image(
          modifier = Modifier
              .statusBarsPadding()
              .padding(top = dimensionResource(R.dimen.spacing_40)),
          painter = painterResource(R.drawable.logo_large),
          contentDescription = stringResource(R.string.selectcountry_logo_contentdescription)
      )

      SelectableListCard(
          modifier = Modifier
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_44),
                  end = dimensionResource(R.dimen.spacing_24),
                  bottom = dimensionResource(R.dimen.spacing_24)
              )
              .weight(1f, fill = false),
          title = stringResource(R.string.select_state_title),
          isLoading = showProgress,
          errorMessage = errorMessage?.let { stringResource(it) },
          onRetryClick = onRetryClick,
          listModifier = Modifier.padding(
              start = dimensionResource(R.dimen.spacing_16),
              top = dimensionResource(R.dimen.spacing_24),
              end = dimensionResource(R.dimen.spacing_16)
          ),
          errorMessagePadding = PaddingValues(
              start = dimensionResource(R.dimen.spacing_24),
              top = dimensionResource(R.dimen.spacing_24),
              end = dimensionResource(R.dimen.spacing_24)
          ),
          retryButtonPadding = PaddingValues(
              start = dimensionResource(R.dimen.spacing_40),
              top = dimensionResource(R.dimen.spacing_24),
              end = dimensionResource(R.dimen.spacing_40),
              bottom = dimensionResource(R.dimen.spacing_24)
          ),
          testTags = SelectableListCardTestTags(
              title = SELECT_STATE_TITLE_TEST_TAG,
              list = SELECT_STATE_LIST_TEST_TAG,
              progress = SELECT_STATE_PROGRESS_TEST_TAG,
              error = SELECT_STATE_ERROR_TEST_TAG,
              retry = SELECT_STATE_RETRY_TEST_TAG
          )
      ) {
        selectableListItems(items = states.orEmpty(), itemKey = { it.state.displayName }) { item ->
          SelectableListItem(
              text = item.state.displayName,
              selected = item.isStateSelectedByUser,
              showDivider = item.showDivider,
              onClick = { onStateClick(item.state) },
              radioStartPadding = PaddingValues(start = dimensionResource(R.dimen.spacing_12))
          )
        }
      }
    }
  }
}

private fun previewState(displayName: String) = State(
    displayName = displayName,
    deployment = Deployment(displayName = displayName, endPoint = URI("https://simple.org"))
)

@Preview
@Composable
private fun SelectStateScreenViewProgressPreview() {
  SimpleTheme {
    SelectStateScreenView(
        showProgress = true,
        states = null,
        errorMessage = null,
        onStateClick = {},
        onRetryClick = {}
    )
  }
}

@Preview
@Composable
private fun SelectStateScreenViewStatesPreview() {
  val states = listOf(previewState("Andhra Pradesh"), previewState("Kerala"), previewState("Punjab"))

  SimpleTheme {
    SelectStateScreenView(
        showProgress = false,
        states = SelectableStateItem.from(states, states[1]),
        errorMessage = null,
        onStateClick = {},
        onRetryClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun SelectStateScreenViewLongTextPreview() {
  val states = listOf(
      previewState("ঢাকা বিভাগ, গণপ্রজাতন্ত্রী বাংলাদেশ সরকারের স্বাস্থ্য অধিদপ্তর"),
      previewState("Dadra and Nagar Haveli and Daman and Diu")
  )

  SimpleTheme {
    SelectStateScreenView(
        showProgress = false,
        states = SelectableStateItem.from(states, null),
        errorMessage = null,
        onStateClick = {},
        onRetryClick = {}
    )
  }
}

@Preview
@Composable
private fun SelectStateScreenViewErrorPreview() {
  SimpleTheme {
    SelectStateScreenView(
        showProgress = false,
        states = null,
        errorMessage = R.string.select_state_servererror,
        onStateClick = {},
        onRetryClick = {}
    )
  }
}
