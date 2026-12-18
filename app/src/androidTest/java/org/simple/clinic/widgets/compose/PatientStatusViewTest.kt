package org.simple.clinic.widgets.compose

import androidx.activity.ComponentActivity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme

class PatientStatusViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun theStatusTextShouldBeShown() {
    composeRule.setContent {
      SimpleTheme {
        PatientStatusView(
            text = "Died",
            icon = painterResource(R.drawable.ic_patient_dead_24dp),
            textStyle = SimpleTheme.typography.body0Medium
        )
      }
    }

    composeRule.onNodeWithText("Died").assertIsDisplayed()
  }
}
