package org.simple.clinic.patient.download.formatdialog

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
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.DialogSelectLineListFormatBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseDialog
import org.simple.clinic.patient.download.PatientLineListFileFormat
import org.simple.clinic.patient.download.formatdialog.compose.SelectLineListFormatDialogView
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class SelectLineListFormatDialog : BaseDialog<
    SelectLineListFormatDialog.Key,
    DialogSelectLineListFormatBinding,
    SelectLineListFormatModel,
    SelectLineListFormatEvent,
    SelectLineListFormatEffect,
    SelectLineListFormatViewEffect>(), SelectLineListUi, UiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: SelectLineListFormatEffectHandler.Factory

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var selectedFileFormat by mutableStateOf<PatientLineListFileFormat?>(null)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun createUpdate() = SelectLineListFormatUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<SelectLineListFormatViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer)
      .build()

  override fun uiRenderer() = SelectLineListUiRenderer(this)

  override fun viewEffectHandler() = SelectLineListFormatViewEffectHandler(this)

  override fun defaultModel() = SelectLineListFormatModel.create()

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = DialogSelectLineListFormatBinding
      .inflate(layoutInflater, container, false)

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          SelectLineListFormatDialogView(
              selectedFileFormat = selectedFileFormat,
              onFileFormatSelected = ::fileFormatSelected,
              onCancelClick = { composeUiEvents.onNext(CancelButtonClicked) },
              onDownloadClick = { composeUiEvents.onNext(DownloadButtonClicked) }
          )
        }
      }
    }
  }

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<SelectLineListFormatEvent>()

  override fun setLineListFormat(fileFormat: PatientLineListFileFormat) {
    selectedFileFormat = fileFormat
  }

  override fun dismiss() {
    router.pop()
  }

  private fun fileFormatSelected(fileFormat: PatientLineListFileFormat) {
    if (fileFormat != selectedFileFormat) {
      selectedFileFormat = fileFormat
      composeUiEvents.onNext(DownloadFileFormatChanged(fileFormat))
    }
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Select Line List Format Dialog",
      override val type: ScreenType = ScreenType.Modal
  ) : ScreenKey() {

    override fun instantiateFragment() = SelectLineListFormatDialog()
  }

  interface Injector {
    fun inject(target: SelectLineListFormatDialog)
  }
}
