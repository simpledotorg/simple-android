package org.simple.clinic.drugstockreminders.enterdrugstock

import android.content.Context
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.drugstockreminders.enterdrugstock.compose.ENTER_DRUG_STOCK_CLOSE_TEST_TAG
import org.simple.clinic.drugstockreminders.enterdrugstock.compose.ENTER_DRUG_STOCK_WEB_VIEW_TEST_TAG
import org.simple.clinic.drugstockreminders.enterdrugstock.compose.EnterDrugStockScreenView

class EnterDrugStockScreenViewTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val loadedUrls = mutableListOf<String>()

  @Test
  fun clickingOnCloseShouldCloseTheScreen() {
    var closeClicks = 0
    setContent(drugStockFormUrl = { null }, onCloseClick = { closeClicks++ })

    composeRule.onNodeWithTag(ENTER_DRUG_STOCK_CLOSE_TEST_TAG).performClick()

    assertThat(closeClicks).isEqualTo(1)
  }

  @Test
  fun theWebViewShouldBeShownWithoutLoadingAnythingUntilTheUrlIsAvailable() {
    setContent(drugStockFormUrl = { null })

    composeRule.onNodeWithTag(ENTER_DRUG_STOCK_WEB_VIEW_TEST_TAG).assertIsDisplayed()
    assertThat(loadedUrls).isEmpty()
  }

  @Test
  fun theDrugStockFormShouldBeLoadedOnceWhenTheUrlIsAvailable() {
    var drugStockFormUrl by mutableStateOf<String?>(null)
    var recompositionTrigger by mutableStateOf(0)
    setContent(drugStockFormUrl = {
      recompositionTrigger
      drugStockFormUrl
    })

    drugStockFormUrl = "https://simple.org/drug_stock_form"
    composeRule.waitForIdle()
    recompositionTrigger++
    composeRule.waitForIdle()

    assertThat(loadedUrls).containsExactly("https://simple.org/drug_stock_form")
  }

  private fun setContent(
      drugStockFormUrl: () -> String?,
      onCloseClick: () -> Unit = {},
  ) {
    composeRule.setContent {
      SimpleTheme {
        EnterDrugStockScreenView(
            drugStockFormUrl = drugStockFormUrl(),
            createWebView = ::RecordingWebView,
            onCloseClick = onCloseClick
        )
      }
    }
  }

  private inner class RecordingWebView(context: Context) : WebView(context) {

    override fun loadUrl(url: String) {
      loadedUrls.add(url)
    }
  }
}
