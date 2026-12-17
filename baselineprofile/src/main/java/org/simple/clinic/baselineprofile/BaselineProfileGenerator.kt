package org.simple.clinic.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

  @get:Rule
  val rule = BaselineProfileRule()

  private val arguments = InstrumentationRegistry.getArguments()

  private val packageName = arguments.getString("targetAppId")
      ?: throw IllegalStateException("targetAppId was not passed as an instrumentation runner argument")

  private val pin = arguments.getString("simplePin")
      ?: throw IllegalStateException("simplePin was not passed as an instrumentation runner argument")

  @Test
  fun startup() {
    rule.collect(packageName = packageName, includeInStartupProfile = true) {
      pressHome()
      startActivityAndWait()

      device.unlockApp(pin)
    }
  }

  @Test
  fun mainScreens() {
    rule.collect(packageName = packageName) {
      pressHome()
      startActivityAndWait()

      device.unlockApp(pin)
      device.scrollRecentPatients()
      device.openAndScrollPatientSummary()
      device.scrollOverdueList()
      device.searchForPatients()
    }
  }

  private fun UiDevice.unlockApp(pin: String) {
    check(!wait(Until.hasObject(By.text("Select your country")), 2_000)) {
      "Log in to the app on this device before generating the baseline profile"
    }

    if (wait(Until.hasObject(By.text("Your security PIN")), 5_000)) {
      executeShellCommand("input text $pin")
    }

    findObject(By.text("AGREE AND CONTINUE"))?.click()
    check(wait(Until.hasObject(By.text("PATIENTS")), 15_000)) { "The home screen was not shown" }
    waitForIdle()
  }

  private fun UiDevice.scrollRecentPatients() {
    repeat(2) {
      swipeUp()
      swipeDown()
    }

    val seeAll = findObject(By.text("SEE ALL")) ?: return
    seeAll.click()
    waitForIdle()
    repeat(2) {
      swipeUp()
      swipeDown()
    }
    pressBack()
    waitForIdle()
  }

  private fun UiDevice.openAndScrollPatientSummary() {
    val recentHeader = findObject(By.text("RECENT")) ?: return
    val headerBottom = recentHeader.visibleBounds.bottom
    val firstPatient = findObjects(By.clickable(true))
        .filter { it.visibleBounds.top > headerBottom }
        .minByOrNull { it.visibleBounds.top } ?: return

    firstPatient.click()
    wait(Until.hasObject(By.text("EDIT")), 10_000)
    waitForIdle()
    repeat(3) { swipeUp() }
    repeat(3) { swipeDown() }
    pressBack()
    wait(Until.hasObject(By.text("PATIENTS")), 10_000)
    waitForIdle()
  }

  private fun UiDevice.scrollOverdueList() {
    findObject(By.text("OVERDUE"))?.click() ?: return
    waitForIdle()
    findObject(By.text("NO VISIT IN 1 YEAR"))?.click()
    waitForIdle()
    repeat(2) {
      swipeUp()
      swipeDown()
    }
    findObject(By.text("PATIENTS"))?.click()
    waitForIdle()
  }

  private fun UiDevice.searchForPatients() {
    findObject(By.text("Enter name, phone or ID"))?.click() ?: return
    waitForIdle()
    executeShellCommand("input text a")
    waitForIdle()
    pressBack()
    repeat(2) {
      swipeUp()
      swipeDown()
    }
    pressBack()
    waitForIdle()
  }

  private fun UiDevice.swipeUp() {
    swipe(displayWidth / 2, displayHeight * 3 / 4, displayWidth / 2, displayHeight / 4, 20)
    waitForIdle()
  }

  private fun UiDevice.swipeDown() {
    swipe(displayWidth / 2, displayHeight / 4, displayWidth / 2, displayHeight * 3 / 4, 20)
    waitForIdle()
  }
}
