package org.simple.clinic.removeoverdueappointment

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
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
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.contactpatient.RemoveAppointmentReason
import org.simple.clinic.contactpatient.views.RemoveAppointmentReasonItem
import org.simple.clinic.databinding.ScreenRemoveOverdueAppointmentBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.overdue.Appointment
import org.simple.clinic.removeoverdueappointment.compose.RemoveOverdueAppointmentScreenView
import javax.inject.Inject

class RemoveOverdueAppointmentScreen : BaseScreen<
    RemoveOverdueAppointmentScreen.Key,
    ScreenRemoveOverdueAppointmentBinding,
    RemoveOverdueModel,
    RemoveOverdueEvent,
    RemoveOverdueEffect,
    RemoveOverdueViewEffect>(), RemoveOverdueUi, RemoveOverdueUiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: RemoveOverdueEffectHandler.Factory

  private val composeView
    get() = binding.composeView

  private val removeAppointmentReasonClicks = PublishSubject.create<RemoveAppointmentReason>()

  private val doneClicks = PublishSubject.create<Unit>()

  private var reasons by mutableStateOf(emptyList<RemoveAppointmentReasonItem>())

  private var isDoneButtonEnabled by mutableStateOf(false)

  override fun defaultModel() = RemoveOverdueModel.create(screenKey.appointment)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenRemoveOverdueAppointmentBinding.inflate(layoutInflater, container, false)

  override fun uiRenderer() = RemoveOverdueUiRenderer(this)

  override fun events() = Observable.merge(
      removeAppointmentReasonClicks(),
      doneClicks()
  ).compose(ReportAnalyticsEvents())
      .cast<RemoveOverdueEvent>()

  override fun createUpdate() = RemoveOverdueUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<RemoveOverdueViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer)
      .build()

  override fun viewEffectHandler() = RemoveOverdueViewEffectHandler(this)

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
          RemoveOverdueAppointmentScreenView(
              reasons = reasons,
              isDoneButtonEnabled = isDoneButtonEnabled,
              onBackClick = { router.pop() },
              onReasonClick = removeAppointmentReasonClicks::onNext,
              onDoneClick = { doneClicks.onNext(Unit) }
          )
        }
      }
    }
  }

  override fun renderAppointmentRemoveReasons(
      reasons: List<RemoveAppointmentReason>,
      selectedReason: RemoveAppointmentReason?
  ) {
    this.reasons = RemoveAppointmentReasonItem.from(reasons, selectedReason)
  }

  override fun disableDoneButton() {
    isDoneButtonEnabled = false
  }

  override fun enableDoneButton() {
    isDoneButtonEnabled = true
  }

  override fun goBackAfterAppointmentRemoval() {
    router.popWithResult(Succeeded(AppointmentRemoved()))
  }

  private fun removeAppointmentReasonClicks(): Observable<RemoveOverdueEvent> {
    return removeAppointmentReasonClicks
        .map(::RemoveAppointmentReasonSelected)
  }

  private fun doneClicks(): Observable<RemoveOverdueEvent> {
    return doneClicks
        .map { DoneClicked }
  }

  @Parcelize
  data class Key(val appointment: Appointment) : ScreenKey() {

    @IgnoredOnParcel
    override val analyticsName = "Remove Overdue Appointment Screen"

    override fun instantiateFragment() = RemoveOverdueAppointmentScreen()
  }

  @Parcelize
  class AppointmentRemoved : Parcelable

  interface Injector {

    fun inject(target: RemoveOverdueAppointmentScreen)
  }
}
