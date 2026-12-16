package org.simple.clinic.selectstate.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.RadioButton
import androidx.compose.material.RadioButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.simple.clinic.R
import org.simple.clinic.appconfig.Deployment
import org.simple.clinic.appconfig.State
import org.simple.clinic.common.ui.components.OutlinedButton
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

      Card(
          modifier = Modifier
              .padding(
                  start = dimensionResource(R.dimen.spacing_24),
                  top = dimensionResource(R.dimen.spacing_44),
                  end = dimensionResource(R.dimen.spacing_24),
                  bottom = dimensionResource(R.dimen.spacing_24)
              )
              .fillMaxWidth()
              .weight(1f, fill = false),
          shape = RoundedCornerShape(2.dp)
      ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimensionResource(R.dimen.spacing_128))
        ) {
          if (showProgress) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag(SELECT_STATE_PROGRESS_TEST_TAG)
            )
          }

          if (states != null) {
            StatesList(
                states = states,
                onStateClick = onStateClick
            )
          }

          if (errorMessage != null) {
            ErrorContent(
                modifier = Modifier.align(Alignment.Center),
                message = stringResource(errorMessage),
                onRetryClick = onRetryClick
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StatesList(
    states: List<SelectableStateItem>,
    onStateClick: (State) -> Unit,
) {
  Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier
            .padding(top = dimensionResource(R.dimen.spacing_24))
            .semantics { testTagsAsResourceId = true }
            .testTag(SELECT_STATE_TITLE_TEST_TAG),
        text = stringResource(R.string.select_state_title),
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.material.onSurface
    )

    LazyColumn(
        modifier = Modifier
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_16)
            )
            .fillMaxWidth()
            .weight(1f, fill = false)
            .selectableGroup()
            .testTag(SELECT_STATE_LIST_TEST_TAG),
        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.spacing_8))
    ) {
      items(items = states, key = { it.state.displayName }) { item ->
        SelectableStateListItem(
            name = item.state.displayName,
            selected = item.isStateSelectedByUser,
            showDivider = item.showDivider,
            onClick = { onStateClick(item.state) }
        )
      }
    }
  }
}

@Composable
private fun SelectableStateListItem(
    name: String,
    selected: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(
                start = dimensionResource(R.dimen.spacing_16),
                top = dimensionResource(R.dimen.spacing_16),
                end = dimensionResource(R.dimen.spacing_16),
                bottom = dimensionResource(R.dimen.spacing_16)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
      RadioButton(
          selected = selected,
          onClick = null,
          colors = RadioButtonDefaults.colors(selectedColor = colorResource(R.color.simple_light_blue_500))
      )
      Spacer(modifier = Modifier.width(20.dp))
      Text(
          text = name,
          style = SimpleTheme.typography.material.body1,
          color = SimpleTheme.colors.material.onSurface
      )
    }

    Box(
        modifier = Modifier
            .padding(horizontal = dimensionResource(R.dimen.spacing_16))
            .fillMaxWidth()
            .height(1.dp)
            .background(if (showDivider) SimpleTheme.colors.onSurface11 else Color.Transparent)
    )
  }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .testTag(SELECT_STATE_ERROR_TEST_TAG),
      horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_24),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_24)
            ),
        text = message,
        textAlign = TextAlign.Center,
        style = SimpleTheme.typography.material.h6,
        color = SimpleTheme.colors.onSurface67
    )

    OutlinedButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_40),
                top = dimensionResource(R.dimen.spacing_24),
                end = dimensionResource(R.dimen.spacing_40),
                bottom = dimensionResource(R.dimen.spacing_24)
            )
            .testTag(SELECT_STATE_RETRY_TEST_TAG),
        onClick = onRetryClick
    ) {
      Text(text = stringResource(R.string.selectcountry_retry).uppercase())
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

@Preview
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
