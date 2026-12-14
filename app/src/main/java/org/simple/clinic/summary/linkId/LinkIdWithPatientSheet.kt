package org.simple.clinic.summary.linkId

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.spotify.mobius.functions.Consumer
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.LinkIdWithPatientViewBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseBottomSheet
import org.simple.clinic.patient.PatientUuid
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.summary.linkId.LinkIdWithPatientSheet.LinkIdWithPatientSheetKey
import org.simple.clinic.summary.linkId.compose.LinkIdWithPatientSheetContent
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class LinkIdWithPatientSheet : BaseBottomSheet<
    LinkIdWithPatientSheetKey,
    LinkIdWithPatientViewBinding,
    LinkIdWithPatientModel,
    LinkIdWithPatientEvent,
    LinkIdWithPatientEffect,
    LinkIdWithPatientViewEffect>(),
    LinkIdWithPatientViewUi,
    LinkIdWithPatientUiActions {

  private val composeView
    get() = binding.composeView

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var patientName by mutableStateOf<String?>(null)
  private var isAddInProgress by mutableStateOf(false)

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: LinkIdWithPatientEffectHandler.Factory

  override fun defaultModel() = LinkIdWithPatientModel.create(screenKey.patientUuid, screenKey.identifier)

  override fun bindView(inflater: LayoutInflater, container: ViewGroup?) =
      LinkIdWithPatientViewBinding.inflate(layoutInflater, container, false)

  override fun uiRenderer() = LinkIdWithPatientUiRenderer(this)

  override fun viewEffectsHandler() = LinkIdWithPatientViewEffectHandler(this)

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<LinkIdWithPatientEvent>()

  override fun createUpdate() = LinkIdWithPatientUpdate()

  override fun createInit() = LinkIdWithPatientInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<LinkIdWithPatientViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          LinkIdWithPatientSheetContent(
              patientName = patientName,
              isAddInProgress = isAddInProgress,
              onCancelClick = { composeUiEvents.onNext(LinkIdWithPatientCancelClicked) },
              onAddClick = { composeUiEvents.onNext(LinkIdWithPatientAddClicked) }
          )
        }
      }
    }
  }

  override fun renderPatientName(patientName: String) {
    this.patientName = patientName
  }

  override fun closeSheetWithIdLinked() {
    router.pop()
  }

  override fun closeSheetWithoutIdLinked() {
    router.popUntilInclusive(screenKey.openedFrom)
  }

  override fun showAddButtonProgress() {
    isAddInProgress = true
  }

  override fun hideAddButtonProgress() {
    isAddInProgress = false
  }

  interface Injector {
    fun inject(target: LinkIdWithPatientSheet)
  }

  @Parcelize
  data class LinkIdWithPatientSheetKey(
      val patientUuid: PatientUuid,
      val identifier: Identifier,
      val openedFrom: ScreenKey
  ) : ScreenKey() {

    override val analyticsName = "Link ID With Patient Sheet"

    override val type = ScreenType.Modal

    override fun instantiateFragment(): Fragment {
      return LinkIdWithPatientSheet()
    }
  }
}
