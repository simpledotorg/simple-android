package org.simple.clinic.summary.teleconsultation.contactdoctor

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.summary.teleconsultation.contactdoctor.compose.CONTACT_DOCTOR_TITLE_TEST_TAG
import org.simple.clinic.summary.teleconsultation.contactdoctor.compose.ContactDoctorSheetView
import org.simple.clinic.summary.teleconsultation.contactdoctor.compose.contactDoctorSmsTestTag
import org.simple.clinic.summary.teleconsultation.contactdoctor.compose.contactDoctorWhatsAppTestTag
import java.util.UUID

class ContactDoctorSheetViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val doctor = DoctorListItem(
      doctorId = UUID.fromString("a1e8d2b6-5f5a-4d5e-9b3c-0e0b1f8d6c11"),
      name = "Dr Sunil Dhar",
      number = "+911111111111"
  )

  @Test
  fun theTitleAndDoctorsShouldBeShown() {
    setContent(doctors = listOf(doctor))

    composeRule.onNodeWithTag(CONTACT_DOCTOR_TITLE_TEST_TAG).assertIsDisplayed()
    composeRule.onNodeWithText(composeRule.activity.getString(R.string.contactdoctor_new_subtitle)).assertIsDisplayed()
    composeRule.onNodeWithText("Dr Sunil Dhar").assertIsDisplayed()
    composeRule.onNodeWithText("+911111111111").assertIsDisplayed()
  }

  @Test
  fun clickingOnWhatsAppShouldNotifyWithTheDoctor() {
    val clickedDoctors = mutableListOf<DoctorListItem>()
    setContent(doctors = listOf(doctor), onWhatsAppClick = { clickedDoctors.add(it) })

    composeRule.onNodeWithTag(contactDoctorWhatsAppTestTag(doctor.doctorId)).performClick()

    assertThat(clickedDoctors).containsExactly(doctor)
  }

  @Test
  fun clickingOnSmsShouldNotifyWithTheDoctor() {
    val clickedDoctors = mutableListOf<DoctorListItem>()
    setContent(doctors = listOf(doctor), onSmsClick = { clickedDoctors.add(it) })

    composeRule.onNodeWithTag(contactDoctorSmsTestTag(doctor.doctorId)).performClick()

    assertThat(clickedDoctors).containsExactly(doctor)
  }

  private fun setContent(
      doctors: List<DoctorListItem>,
      onWhatsAppClick: (DoctorListItem) -> Unit = {},
      onSmsClick: (DoctorListItem) -> Unit = {}
  ) {
    composeRule.setContent {
      SimpleTheme {
        ContactDoctorSheetView(
            doctors = doctors,
            onWhatsAppClick = onWhatsAppClick,
            onSmsClick = onSmsClick
        )
      }
    }
  }
}
