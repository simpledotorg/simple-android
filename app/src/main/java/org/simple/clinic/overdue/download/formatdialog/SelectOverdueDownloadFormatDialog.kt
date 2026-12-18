package org.simple.clinic.overdue.download.formatdialog

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.DialogSelectOverdueDownloadFormatBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseDialog
import org.simple.clinic.overdue.download.OverdueListFileFormat
import org.simple.clinic.overdue.download.formatdialog.compose.SelectOverdueDownloadFormatDialogView
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class SelectOverdueDownloadFormatDialog : BaseDialog<
    SelectOverdueDownloadFormatDialog.Key,
    DialogSelectOverdueDownloadFormatBinding,
    SelectOverdueDownloadFormatModel,
    SelectOverdueDownloadFormatEvent,
    SelectOverdueDownloadFormatEffect,
    SelectOverdueDownloadFormatViewEffect>(), SelectOverdueDownloadFormatUi, UiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: SelectOverdueDownloadFormatEffectHandler.Factory

  private val openAs by unsafeLazy { screenKey.openAs }

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var titleRes by mutableStateOf<Int?>(null)
  private var showTitle by mutableStateOf(true)
  private var selectedFileFormat by mutableStateOf<OverdueListFileFormat?>(null)
  private var showContent by mutableStateOf(true)
  private var showProgress by mutableStateOf(false)
  private var positiveButtonLabelRes by mutableStateOf<Int?>(null)
  private var showPositiveButton by mutableStateOf(true)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun createUpdate() = SelectOverdueDownloadFormatUpdate()

  override fun defaultModel() = SelectOverdueDownloadFormatModel.create(openAs)

  override fun createInit() = SelectOverdueDownloadFormatInit()

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<SelectOverdueDownloadFormatEvent>()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<SelectOverdueDownloadFormatViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer)
      .build()

  override fun uiRenderer() = SelectOverdueDownloadFormatUiRenderer(this)

  override fun viewEffectHandler() = SelectOverdueDownloadFormatViewEffectHandler(this)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = DialogSelectOverdueDownloadFormatBinding
      .inflate(layoutInflater, container, false)

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          SelectOverdueDownloadFormatDialogView(
              titleRes = titleRes,
              showTitle = showTitle,
              selectedFileFormat = selectedFileFormat,
              showContent = showContent,
              showProgress = showProgress,
              positiveButtonLabelRes = positiveButtonLabelRes,
              showPositiveButton = showPositiveButton,
              onFileFormatSelected = ::fileFormatSelected,
              onCancelClick = { composeUiEvents.onNext(CancelClicked) },
              onPositiveClick = { composeUiEvents.onNext(DownloadOrShareClicked) }
          )
        }
      }
    }
  }

  override fun setOverdueListFormat(overdueListFileFormat: OverdueListFileFormat) {
    selectedFileFormat = overdueListFileFormat
  }

  override fun setDownloadTitle() {
    titleRes = R.string.select_overdue_download_format_dialog_title_download
  }

  override fun setDownloadButtonLabel() {
    positiveButtonLabelRes = R.string.select_overdue_download_format_dialog_action_positive_download
  }

  override fun setShareTitle() {
    titleRes = R.string.select_overdue_download_format_dialog_title_share
  }

  override fun setShareButtonLabel() {
    positiveButtonLabelRes = R.string.select_overdue_download_format_dialog_action_positive_share
  }

  override fun hideTitle() {
    showTitle = false
  }

  override fun hideContent() {
    showContent = false
  }

  override fun showProgress() {
    showProgress = true
    isCancelable = false
  }

  override fun hideDownloadOrShareButton() {
    showPositiveButton = false
  }

  override fun showTitle() {
    showTitle = true
  }

  override fun showContent() {
    showContent = true
  }

  override fun hideProgress() {
    showProgress = false
    isCancelable = true
  }

  override fun showDownloadOrShareButton() {
    showPositiveButton = true
  }

  override fun shareDownloadedFile(downloadedUri: Uri, mimeType: String) {
    val intent = Intent().apply {
      action = Intent.ACTION_SEND
      type = mimeType
      putExtra(Intent.EXTRA_STREAM, downloadedUri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    val shareIntent = Intent.createChooser(intent, getString(R.string.select_overdue_download_format_dialog_share_with))
    startActivity(shareIntent)

    // Dismiss dialog *after* the share intent is triggered
    router.pop()
  }

  override fun dismiss() {
    router.pop()
  }

  override fun openNotEnoughStorageErrorDialog() {
    router.replaceTop(NotEnoughStorageErrorDialog.Key())
  }

  override fun openDownloadFailedErrorDialog() {
    router.replaceTop(DownloadFailedErrorDialog.Key())
  }

  private fun fileFormatSelected(fileFormat: OverdueListFileFormat) {
    if (fileFormat != selectedFileFormat) {
      selectedFileFormat = fileFormat
      composeUiEvents.onNext(DownloadFormatChanged(fileFormat))
    }
  }

  @Parcelize
  data class Key(
      val openAs: OpenAs,
      override val analyticsName: String = "",
      override val type: ScreenType = ScreenType.Modal
  ) : ScreenKey() {

    override fun instantiateFragment() = SelectOverdueDownloadFormatDialog()
  }

  interface Injector {
    fun inject(target: SelectOverdueDownloadFormatDialog)
  }
}
