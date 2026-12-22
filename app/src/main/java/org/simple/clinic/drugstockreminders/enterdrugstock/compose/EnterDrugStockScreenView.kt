package org.simple.clinic.drugstockreminders.enterdrugstock.compose

import android.content.Context
import android.webkit.WebView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import org.simple.clinic.R
import org.simple.clinic.common.ui.components.TopAppBar
import org.simple.clinic.common.ui.theme.SimpleTheme

const val ENTER_DRUG_STOCK_CLOSE_TEST_TAG = "ENTER_DRUG_STOCK_CLOSE"
const val ENTER_DRUG_STOCK_WEB_VIEW_TEST_TAG = "ENTER_DRUG_STOCK_WEB_VIEW"

@Composable
fun EnterDrugStockScreenView(
    drugStockFormUrl: String?,
    createWebView: (Context) -> WebView,
    onCloseClick: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize()) {
    TopAppBar(
        navigationIcon = {
          IconButton(
              modifier = Modifier.testTag(ENTER_DRUG_STOCK_CLOSE_TEST_TAG),
              onClick = onCloseClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_close_24dp),
                contentDescription = null
            )
          }
        },
        title = {}
    )

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .testTag(ENTER_DRUG_STOCK_WEB_VIEW_TEST_TAG),
        factory = createWebView,
        update = { webView ->
          if (drugStockFormUrl != null && webView.tag != drugStockFormUrl) {
            webView.tag = drugStockFormUrl
            webView.loadUrl(drugStockFormUrl)
          }
        }
    )
  }
}

@Preview
@Composable
private fun EnterDrugStockScreenViewPreview() {
  SimpleTheme {
    EnterDrugStockScreenView(
        drugStockFormUrl = null,
        createWebView = ::WebView,
        onCloseClick = {}
    )
  }
}
