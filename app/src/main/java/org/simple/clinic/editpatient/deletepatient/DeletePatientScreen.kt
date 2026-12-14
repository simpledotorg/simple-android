package org.simple.clinic.editpatient.deletepatient

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.databinding.ScreenDeletePatientBinding
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.di.injector
import org.simple.clinic.editpatient.deletepatient.compose.DeletePatientScreenView
import org.simple.clinic.home.HomeScreenKey
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.patient.DeletedReason
import org.simple.clinic.util.unsafeLazy
import java.util.UUID
import javax.inject.Inject

class DeletePatientScreen : BaseScreen<
    DeletePatientScreen.Key,
    ScreenDeletePatientBinding,
    DeletePatientModel,
    DeletePatientEvent,
    DeletePatientEffect,
    DeletePatientViewEffect>(), UiActions, DeletePatientUi {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: DeletePatientEffectHandler.Factory

  private val composeView
    get() = binding.composeView

  private val deleteReasonClicks = PublishSubject.create<PatientDeleteReason>()

  private var deleteReasons by mutableStateOf(emptyList<DeleteReasonItem>())

  private val dialogEvents = PublishSubject.create<DeletePatientEvent>()

  private val deleteConfirmationDialog by unsafeLazy {
    MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_Simple_MaterialAlertDialog_Destructive)
        .setTitle(R.string.deletereason_confirm_title)
        .setNegativeButton(R.string.deletereason_confirm_negative, null)
        .create()
  }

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
          DeletePatientScreenView(
              reasons = deleteReasons,
              onBackClick = { router.pop() },
              onReasonClick = deleteReasonClicks::onNext
          )
        }
      }
    }
  }

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = ScreenDeletePatientBinding
      .inflate(layoutInflater, container, false)

  override fun defaultModel() = DeletePatientModel.default(screenKey.patientUuid)

  override fun events() = Observable
      .mergeArray(
          dialogEvents,
          deleteReasonClicks()
      )
      .compose(ReportAnalyticsEvents())
      .cast<DeletePatientEvent>()

  override fun createInit() = DeletePatientInit()

  override fun createUpdate() = DeletePatientUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<DeletePatientViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun uiRenderer() = DeletePatientViewRenderer(this)

  override fun viewEffectHandler() = DeletePatientViewEffectHandler(uiActions = this)

  override fun showDeleteReasons(
      patientDeleteReasons: List<PatientDeleteReason>,
      selectedReason: PatientDeleteReason?
  ) {
    deleteReasons = DeleteReasonItem.from(patientDeleteReasons, selectedReason)
  }

  override fun showConfirmDeleteDialog(patientName: String, deletedReason: DeletedReason) {
    val message = getString(R.string.deletereason_confirm_message, patientName)

    with(deleteConfirmationDialog) {
      setMessage(message)
      setButton(DialogInterface.BUTTON_POSITIVE, getString(R.string.deletereason_confirm_positive)) { _, _ ->
        dialogEvents.onNext(ConfirmPatientDeleteClicked(deletedReason))
      }
      show()
    }
  }

  override fun showConfirmDiedDialog(patientName: String) {
    val message = getString(R.string.deletereason_confirm_message, patientName)

    with(deleteConfirmationDialog) {
      setMessage(message)
      setButton(DialogInterface.BUTTON_POSITIVE, getString(R.string.deletereason_confirm_positive)) { _, _ ->
        dialogEvents.onNext(ConfirmPatientDiedClicked)
      }
      show()
    }
  }

  override fun showHomeScreen() {
    router.clearHistoryAndPush(HomeScreenKey)
  }

  private fun deleteReasonClicks(): Observable<DeletePatientEvent> {
    return deleteReasonClicks
        .map(::PatientDeleteReasonClicked)
  }

  @Parcelize
  data class Key(
      val patientUuid: UUID,
      override val analyticsName: String = "Delete Patient"
  ) : ScreenKey() {

    override fun instantiateFragment() = DeletePatientScreen()
  }

  interface Injector {

    fun inject(target: DeletePatientScreen)
  }
}
