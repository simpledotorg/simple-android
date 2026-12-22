package org.simple.clinic.appupdate.criticalupdatedialog

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.net.toUri
import com.spotify.mobius.functions.Consumer
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ContactType
import org.simple.clinic.PLAY_STORE_URL_FOR_SIMPLE
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.appupdate.AppUpdateNudgePriority
import org.simple.clinic.appupdate.criticalupdatedialog.compose.CriticalAppUpdateDialogView
import org.simple.clinic.appupdate.criticalupdatedialog.compose.CriticalUpdateReason
import org.simple.clinic.appupdate.criticalupdatedialog.compose.SupportContact
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.DialogCriticalAppUpdateBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseDialog
import org.simple.clinic.platform.crash.CrashReporter
import org.simple.clinic.util.UserClock
import org.simple.clinic.widgets.UiEvent
import java.time.LocalDate
import javax.inject.Inject

class CriticalAppUpdateDialog : BaseDialog<
    CriticalAppUpdateDialog.Key,
    DialogCriticalAppUpdateBinding,
    CriticalAppUpdateModel,
    CriticalAppUpdateEvent,
    CriticalAppUpdateEffect,
    CriticalAppUpdateViewEffect>(),
    CriticalAppUpdateUi, UiActions {

  @Inject
  lateinit var effectHandlerFactory: CriticalAppUpdateEffectHandler.Factory

  @Inject
  lateinit var userClock: UserClock

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var showHelp by mutableStateOf(false)
  private var supportContact by mutableStateOf<SupportContact?>(null)
  private var criticalUpdateReason by mutableStateOf<CriticalUpdateReason?>(null)

  override fun defaultModel() = CriticalAppUpdateModel.create(screenKey.appUpdateNudgePriority)

  override fun uiRenderer() = CriticalAppUpdateUiRenderer(this, LocalDate.now(userClock))

  override fun viewEffectHandler() = CriticalAppUpdateViewEffectHandler(this)

  override fun createInit() = CriticalAppUpdateInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<CriticalAppUpdateViewEffect>) =
      effectHandlerFactory.create(viewEffectsConsumer).build()

  override fun createUpdate() = CriticalAppUpdateDialogUpdate()

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = DialogCriticalAppUpdateBinding
      .inflate(layoutInflater, container, false)

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<CriticalAppUpdateEvent>()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
    dialog!!.setCanceledOnTouchOutside(false)

    return super.onCreateView(inflater, container, savedInstanceState)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          CriticalAppUpdateDialogView(
              reason = criticalUpdateReason,
              supportContact = if (showHelp) supportContact else null,
              onUpdateNowClick = { composeUiEvents.onNext(UpdateAppClicked) },
              onContactSupportClick = { composeUiEvents.onNext(ContactHelpClicked) }
          )
        }
      }
    }
  }

  override fun showHelp() {
    showHelp = true
  }

  override fun hideHelp() {
    showHelp = false
  }

  override fun renderCriticalAppUpdateReason(appStalenessInMonths: Int) {
    criticalUpdateReason = CriticalUpdateReason.AppStaleness(months = appStalenessInMonths)
  }

  override fun renderCriticalSecurityAppUpdateReason() {
    criticalUpdateReason = CriticalUpdateReason.Security
  }

  override fun showSupportContactPhoneNumber(number: String, contactType: ContactType) {
    supportContact = SupportContact(displayText = number, contactType = contactType)
  }

  override fun openContactUrl(url: String) {
    val packageManager = requireContext().packageManager
    val intent = Intent(Intent.ACTION_VIEW, url.toUri())

    if (intent.resolveActivity(packageManager) != null) {
      requireContext().startActivity(intent)
    } else {
      CrashReporter.report(ActivityNotFoundException("Unable to open contact url because no supporting apps were found."))
    }
  }

  override fun openSimpleInGooglePlay() {
    val packageManager = requireContext().packageManager
    val intent = Intent(Intent.ACTION_VIEW, PLAY_STORE_URL_FOR_SIMPLE.toUri())

    if (intent.resolveActivity(packageManager) != null) {
      requireContext().startActivity(intent)
    } else {
      CrashReporter.report(ActivityNotFoundException("Unable to play store url because no supporting apps were found."))
    }
  }

  @Parcelize
  data class Key(
      val appUpdateNudgePriority: AppUpdateNudgePriority,
      override val analyticsName: String = "Critical App Update Dialog",
      override val type: ScreenType = ScreenType.Modal
  ) : ScreenKey() {

    override fun instantiateFragment() = CriticalAppUpdateDialog()
  }

  interface Injector {
    fun inject(target: CriticalAppUpdateDialog)
  }
}
