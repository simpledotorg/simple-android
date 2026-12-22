package org.simple.clinic.security.pin

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import com.f2prateek.rx.preferences2.Preference
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.TestClinicApp
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.security.pin.compose.PIN_ENTRY_ERROR_TEST_TAG
import org.simple.clinic.security.pin.compose.PIN_ENTRY_PIN_FIELD_TEST_TAG
import org.simple.clinic.security.pin.compose.PinEntryCard
import org.simple.clinic.security.pin.verification.PinVerificationMethod
import org.simple.clinic.security.pin.verification.PinVerificationMethod.VerificationResult
import org.simple.clinic.util.TestUtcClock
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Inject

class PinEntryCardTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Inject
  lateinit var effectHandlerFactory: PinEntryEffectHandler.Factory

  @Inject
  lateinit var clock: TestUtcClock

  @Inject
  lateinit var bruteForceProtectionState: Preference<BruteForceProtectionState>

  private val correctPin = "1111"
  private val verifiedPins = CopyOnWriteArrayList<String>()
  private val authenticatedData = CopyOnWriteArrayList<Any?>()

  private val pinVerificationMethod = object : PinVerificationMethod {
    override fun verify(pin: String): VerificationResult {
      verifiedPins.add(pin)

      return if (pin == correctPin) {
        VerificationResult.Correct(data = "verified user")
      } else {
        VerificationResult.Incorrect()
      }
    }
  }

  @Before
  fun setUp() {
    TestClinicApp.appComponent().inject(this)
    bruteForceProtectionState.delete()
  }

  @After
  fun tearDown() {
    bruteForceProtectionState.delete()
  }

  @Test
  fun enteringTheCorrectPinShouldAuthenticate() {
    composeRule.setContent { PinEntryCardForTest() }

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput(correctPin)

    composeRule.waitUntil { authenticatedData.isNotEmpty() }
    assertThat(verifiedPins).containsExactly(correctPin)
    assertThat(authenticatedData).containsExactly("verified user")
  }

  @Test
  fun enteringAnIncorrectPinShouldShowTheErrorAndClearThePin() {
    composeRule.setContent { PinEntryCardForTest() }

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput("1234")

    composeRule.waitUntil { pinFieldIsEnabled() && errorIsShown() }
    assertThat(authenticatedData).isEmpty()

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput(correctPin)

    composeRule.waitUntil { authenticatedData.isNotEmpty() }
    assertThat(verifiedPins).containsExactly("1234", correctPin).inOrder()
  }

  @Test
  fun thePinShouldNotBeVerifiedBeforeFourDigitsAreEntered() {
    composeRule.setContent { PinEntryCardForTest() }

    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput("111")
    composeRule.waitForIdle()

    assertThat(verifiedPins).isEmpty()
    assertThat(authenticatedData).isEmpty()
  }

  @Test
  fun theEnteredPinShouldBeRestoredAfterRecreation() {
    val restorationTester = StateRestorationTester(composeRule)
    restorationTester.setContent { PinEntryCardForTest() }
    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput("11")
    composeRule.waitForIdle()

    restorationTester.emulateSavedInstanceStateRestore()
    composeRule.waitUntil { pinFieldIsEnabled() }
    composeRule.onNodeWithTag(PIN_ENTRY_PIN_FIELD_TEST_TAG).performTextInput("11")

    composeRule.waitUntil { authenticatedData.isNotEmpty() }
    assertThat(verifiedPins).containsExactly(correctPin)
  }

  private fun pinFieldIsEnabled(): Boolean {
    return composeRule
        .onAllNodes(hasTestTag(PIN_ENTRY_PIN_FIELD_TEST_TAG) and isEnabled())
        .fetchSemanticsNodes()
        .isNotEmpty()
  }

  private fun errorIsShown(): Boolean {
    return composeRule
        .onAllNodes(hasTestTag(PIN_ENTRY_ERROR_TEST_TAG))
        .fetchSemanticsNodes()
        .isNotEmpty()
  }

  @Composable
  private fun PinEntryCardForTest() {
    SimpleTheme {
      PinEntryCard(
          effectHandlerFactory = effectHandlerFactory,
          pinVerificationMethod = pinVerificationMethod,
          clock = clock,
          showForgotPinButton = false,
          onForgotPinClick = {},
          onPinAuthenticated = { authenticatedData.add(it) }
      )
    }
  }
}
