package org.simple.clinic.monthlyreports.form.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.monthlyreports.compose.MonthlyReportsToolbar
import org.simple.clinic.questionnaire.component.HeaderComponentData
import org.simple.clinic.questionnaire.component.ParagraphComponentData
import org.simple.clinic.questionnaire.component.ViewGroupComponentData
import androidx.compose.foundation.layout.PaddingValues
import org.simple.clinic.common.ui.components.FilledButtonWithFrame

const val QUESTIONNAIRE_ENTRY_SUBMIT_BUTTON_TEST_TAG = "QUESTIONNAIRE_ENTRY_SUBMIT_BUTTON"
const val QUESTIONNAIRE_ENTRY_SUBMITTED_BANNER_TEST_TAG = "QUESTIONNAIRE_ENTRY_SUBMITTED_BANNER"

@Composable
fun QuestionnaireEntryScreenView(
    title: String,
    facilityName: String,
    submittedDateAndTime: String?,
    formLayout: ViewGroupComponentData?,
    content: MutableMap<String, Any?>,
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    MonthlyReportsToolbar(
        modifier = Modifier.zIndex(1f),
        title = title,
        facilityName = facilityName,
        titleMaxLines = 1,
        onBackClick = onBackClick
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
      if (submittedDateAndTime != null) {
        SubmittedDateAndTimeBanner(submittedDateAndTime = submittedDateAndTime)
      }

      if (formLayout != null) {
        key(formLayout, content) {
          QuestionnaireFormContainer(
              viewGroupComponentData = formLayout,
              content = content
          )
        }
      }
    }

    FilledButtonWithFrame(
        testTag = QUESTIONNAIRE_ENTRY_SUBMIT_BUTTON_TEST_TAG,
        contentPadding = PaddingValues(dimensionResource(R.dimen.spacing_20)),
        onClick = onSubmitClick
    ) {
      Text(text = stringResource(R.string.reports_submit_btn_text).uppercase())
    }
  }
}

@Composable
private fun SubmittedDateAndTimeBanner(submittedDateAndTime: String) {
  Row(
      modifier = Modifier
          .fillMaxWidth()
          .background(colorResource(R.color.simple_green_100))
          .padding(dimensionResource(R.dimen.spacing_16))
          .testTag(QUESTIONNAIRE_ENTRY_SUBMITTED_BANNER_TEST_TAG),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
  ) {
    Image(
        modifier = Modifier.size(dimensionResource(R.dimen.spacing_14)),
        painter = painterResource(R.drawable.ic_check_circle),
        contentDescription = null
    )

    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_10)))

    Text(
        text = stringResource(R.string.reports_submitted_with_date_and_time, submittedDateAndTime),
        style = SimpleTheme.typography.material.body2,
        color = SimpleTheme.colors.material.onSurface,
        textAlign = TextAlign.Center
    )
  }
}

private val previewFormLayout = ViewGroupComponentData(
    id = "monthly_screening_reports",
    type = "group",
    children = listOf(
        HeaderComponentData(
            id = "header",
            type = "header",
            text = "Patients screened"
        ),
        ParagraphComponentData(
            id = "paragraph",
            type = "paragraph",
            text = "Enter the number of patients screened at this facility this month"
        )
    )
)

@Preview
@Composable
private fun QuestionnaireEntryScreenViewPreview() {
  SimpleTheme {
    QuestionnaireEntryScreenView(
        title = "Oct 2022 screening report",
        facilityName = "DH Arigar Anna",
        submittedDateAndTime = null,
        formLayout = previewFormLayout,
        content = mutableMapOf(),
        onBackClick = {},
        onSubmitClick = {}
    )
  }
}

@Preview(locale = "bn")
@Composable
private fun QuestionnaireEntryScreenViewSubmittedLongTextPreview() {
  SimpleTheme {
    QuestionnaireEntryScreenView(
        title = "অক্টোবর ২০২২ স্ক্রিনিং রিপোর্ট যা এক লাইনে ধরবে না এমন একটি দীর্ঘ শিরোনাম",
        facilityName = "Community Health Centre with a very long facility name, District Hospital Bathinda",
        submittedDateAndTime = "Nov 27, 06:24pm",
        formLayout = previewFormLayout,
        content = mutableMapOf(),
        onBackClick = {},
        onSubmitClick = {}
    )
  }
}

@Preview
@Composable
private fun QuestionnaireEntryScreenViewLoadingPreview() {
  SimpleTheme {
    QuestionnaireEntryScreenView(
        title = "Oct 2022 screening report",
        facilityName = "DH Arigar Anna",
        submittedDateAndTime = null,
        formLayout = null,
        content = mutableMapOf(),
        onBackClick = {},
        onSubmitClick = {}
    )
  }
}
