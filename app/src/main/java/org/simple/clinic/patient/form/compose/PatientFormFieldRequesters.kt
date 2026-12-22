package org.simple.clinic.patient.form.compose

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.SoftwareKeyboardController
import kotlin.math.roundToInt

enum class PatientFormField {
  FullName,
  PhoneNumber,
  ColonyOrVillage,
  District,
  State,
  Age,
  DateOfBirth
}

@Stable
class PatientFormFieldRequesters {

  private val focusRequesters = PatientFormField.entries.associateWith { FocusRequester() }
  private val fieldCoordinates = mutableMapOf<PatientFormField, LayoutCoordinates>()
  private var scrollContentCoordinates: LayoutCoordinates? = null

  fun focusRequester(field: PatientFormField): FocusRequester = focusRequesters.getValue(field)

  fun onFieldPositioned(field: PatientFormField, coordinates: LayoutCoordinates) {
    fieldCoordinates[field] = coordinates
  }

  fun onScrollContentPositioned(coordinates: LayoutCoordinates) {
    scrollContentCoordinates = coordinates
  }

  suspend fun scrollToTop(coordinates: LayoutCoordinates?, scrollState: ScrollState) {
    val scrollContent = scrollContentCoordinates

    if (scrollContent != null && coordinates != null && scrollContent.isAttached && coordinates.isAttached) {
      val top = scrollContent.localPositionOf(coordinates, Offset.Zero).y
      scrollState.animateScrollTo(top.roundToInt())
    }
  }

  suspend fun scrollToTopAndFocus(
      field: PatientFormField,
      scrollState: ScrollState,
      wasKeyboardVisible: Boolean,
      keyboardController: SoftwareKeyboardController?,
  ) {
    scrollToTop(fieldCoordinates[field], scrollState)
    focusRequester(field).requestFocus()

    if (!wasKeyboardVisible) {
      withFrameNanos { }
      keyboardController?.hide()
    }
  }
}

@Composable
fun rememberPatientFormFieldRequesters(): PatientFormFieldRequesters = remember { PatientFormFieldRequesters() }

fun Modifier.patientFormField(
    field: PatientFormField,
    requesters: PatientFormFieldRequesters,
): Modifier = this
    .onGloballyPositioned { requesters.onFieldPositioned(field, it) }
    .focusRequester(requesters.focusRequester(field))

fun Modifier.patientFormScrollContent(
    requesters: PatientFormFieldRequesters,
): Modifier = this.onGloballyPositioned { requesters.onScrollContentPositioned(it) }
