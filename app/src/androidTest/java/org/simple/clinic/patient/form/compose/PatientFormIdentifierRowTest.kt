package org.simple.clinic.patient.form.compose

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme

class PatientFormIdentifierRowTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun the_identifier_should_be_shown() {
    composeRule.setContent {
      SimpleTheme {
        PatientFormIdentifierRow(identifier = "123 4567")
      }
    }

    composeRule.onNodeWithText("123 4567").assertIsDisplayed()
  }
}
