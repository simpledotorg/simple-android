package org.simple.clinic.scanid.scannedqrcode

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.SheetScannedQrCodeBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseBottomSheet
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.scanid.scannedqrcode.compose.ScannedQrCodeSheetContent
import javax.inject.Inject

class ScannedQrCodeSheet : BaseBottomSheet<
    ScannedQrCodeSheet.Key,
    SheetScannedQrCodeBinding,
    ScannedQrCodeModel,
    ScannedQrCodeEvent,
    ScannedQrCodeEffect,
    ScannedQrCodeViewEffect>(), ScannedQrCodeUiActions, ScannedQrCodeUi {

  companion object {

    fun blankScannedQrCodeResult(result: Succeeded): BlankScannedQRCodeResult {
      return (result.result as BlankScannedQRCodeResult)
    }
  }

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: ScannedQrCodeEffectHandler.Factory

  private val composeUiEvents = PublishSubject.create<ScannedQrCodeEvent>()

  private var identifierText by mutableStateOf("")

  private val identifier: Identifier by lazy {
    screenKey.identifier
  }

  override fun defaultModel() = ScannedQrCodeModel.create(identifier)

  override fun uiRenderer() = ScannedQrCodeUiRenderer(this)

  override fun viewEffectsHandler() = ScannedQrCodeViewEffectHandler(this)

  override fun bindView(
      inflater: LayoutInflater,
      container: ViewGroup?
  ): SheetScannedQrCodeBinding {
    return SheetScannedQrCodeBinding.inflate(layoutInflater, container, false)
  }

  override fun events(): Observable<ScannedQrCodeEvent> = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast()

  override fun createUpdate() = ScannedQrCodeUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<ScannedQrCodeViewEffect>) =
      effectHandlerFactory
          .create(
              viewEffectsConsumer = viewEffectsConsumer
          )
          .build()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          ScannedQrCodeSheetContent(
              identifierText = identifierText,
              onRegisterNewPatientClick = { composeUiEvents.onNext(RegisterNewPatientClicked) },
              onAddToExistingPatientClick = { composeUiEvents.onNext(AddToExistingPatientClicked) }
          )
        }
      }
    }
  }

  override fun showBpPassportValue() {
    identifierText = getString(R.string.sheet_bp_passport_number, identifier.displayValue())
  }

  override fun showBangladeshSharedHealthRecordId() {
    identifierText = getString(R.string.sheet_shared_health_record_id, identifier.displayValue())
  }

  override fun sendScannedQrCodeResult(blankScannedQRCodeResult: BlankScannedQRCodeResult) {
    router.popWithResult(Succeeded(blankScannedQRCodeResult))
  }

  @Parcelize
  data class Key(
      val identifier: Identifier
  ) : ScreenKey() {

    override val analyticsName = "Blank BP passport sheet"

    override fun instantiateFragment() = ScannedQrCodeSheet()

    override val type = ScreenType.Modal
  }

  interface Injector {
    fun inject(target: ScannedQrCodeSheet)
  }
}
