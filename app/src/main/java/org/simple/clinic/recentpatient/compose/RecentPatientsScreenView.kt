package org.simple.clinic.recentpatient.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kotlinx.coroutines.flow.flowOf
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.recentpatient.RecentPatientItem
import java.util.UUID

const val RECENT_PATIENTS_BACK_BUTTON_TEST_TAG = "RECENT_PATIENTS_BACK_BUTTON"
const val RECENT_PATIENTS_PROGRESS_TEST_TAG = "RECENT_PATIENTS_PROGRESS"
const val RECENT_PATIENTS_LIST_TEST_TAG = "RECENT_PATIENTS_LIST"

@Composable
fun RecentPatientsScreenView(
    recentPatients: LazyPagingItems<RecentPatientItem>,
    onBackClick: () -> Unit,
    onRecentPatientClick: (UUID) -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(RECENT_PATIENTS_BACK_BUTTON_TEST_TAG),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null
            )
          }
        },
        title = {
          Text(text = stringResource(R.string.recent_patients_toolbar_title))
        }
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
    ) {
      val isLoading = recentPatients.loadState.refresh is LoadState.Loading
      val listState = rememberLazyListState()

      if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .testTag(RECENT_PATIENTS_PROGRESS_TEST_TAG)
        )
      } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag(RECENT_PATIENTS_LIST_TEST_TAG),
            state = listState,
            contentPadding = PaddingValues(top = dimensionResource(R.dimen.spacing_8))
        ) {
          items(
              count = recentPatients.itemCount,
              key = recentPatients.itemKey { it.uuid }
          ) { index ->
            val item = recentPatients[index]
            if (item != null) {
              RecentPatientCard(
                  modifier = Modifier.padding(
                      start = dimensionResource(R.dimen.spacing_8),
                      end = dimensionResource(R.dimen.spacing_8),
                      bottom = dimensionResource(R.dimen.spacing_8)
                  ),
                  model = item.model,
                  onClick = onRecentPatientClick
              )
            }
          }
        }
      }
    }
  }
}

@Preview
@Composable
private fun RecentPatientsScreenViewPreview() {
  SimpleTheme {
    RecentPatientsScreenView(
        recentPatients = flowOf(
            PagingData.from(
                listOf(
                    RecentPatientItem(previewRecentPatientUiModel()),
                    RecentPatientItem(
                        previewRecentPatientUiModel(
                            uuid = UUID.fromString("9a7d2c4e-0b1f-4e3a-8c5d-6f2e1a0b3c44"),
                            name = "Ramesh Murthy",
                            isNewRegistration = false
                        )
                    )
                )
            )
        ).collectAsLazyPagingItems(),
        onBackClick = {},
        onRecentPatientClick = {}
    )
  }
}

@Preview(locale = "bn-rBD")
@Composable
private fun RecentPatientsScreenViewLongTextPreview() {
  SimpleTheme {
    RecentPatientsScreenView(
        recentPatients = flowOf(
            PagingData.from(
                listOf(
                    RecentPatientItem(
                        previewRecentPatientUiModel(
                            name = "Anisha Ramachandran Venkataraghavan Subramaniam",
                            isSuspectedForHypertension = true,
                            isSuspectedForDiabetes = true
                        )
                    )
                )
            )
        ).collectAsLazyPagingItems(),
        onBackClick = {},
        onRecentPatientClick = {}
    )
  }
}
