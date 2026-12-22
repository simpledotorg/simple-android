package org.simple.clinic.common.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.runtime.getValue

@Composable
fun KeyboardRequestEffect(
    requestKeyboard: Boolean,
    focusRequester: FocusRequester,
    onKeyboardRequested: () -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val currentOnKeyboardRequested by rememberUpdatedState(onKeyboardRequested)

  LaunchedEffect(requestKeyboard) {
    if (requestKeyboard) {
      focusRequester.requestFocus()
      keyboardController?.show()
      currentOnKeyboardRequested()
    }
  }
}
