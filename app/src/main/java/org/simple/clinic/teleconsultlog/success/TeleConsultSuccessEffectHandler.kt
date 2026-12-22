package org.simple.clinic.teleconsultlog.success

import com.spotify.mobius.functions.Consumer
import com.spotify.mobius.rx2.RxMobius
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import io.reactivex.ObservableTransformer
import io.reactivex.Scheduler
import org.simple.clinic.patient.PatientRepository
import org.simple.clinic.teleconsultlog.success.TeleConsultSuccessEffect.LoadPatientDetails
import org.simple.clinic.util.scheduler.SchedulersProvider

class TeleConsultSuccessEffectHandler @AssistedInject constructor(
    private val schedulersProvider: SchedulersProvider,
    private val patientRepository: PatientRepository,
    @Assisted private val viewEffectsConsumer: Consumer<TeleConsultSuccessViewEffect>
) {

  @AssistedFactory
  interface Factory {
    fun create(viewEffectsConsumer: Consumer<TeleConsultSuccessViewEffect>): TeleConsultSuccessEffectHandler
  }

  fun build(): ObservableTransformer<TeleConsultSuccessEffect, TeleConsultSuccessEvent> {
    return RxMobius
        .subtypeEffectHandler<TeleConsultSuccessEffect, TeleConsultSuccessEvent>()
        .addTransformer(LoadPatientDetails::class.java, loadPatientDetails(schedulersProvider.io()))
        .addConsumer(TeleConsultSuccessViewEffect::class.java, viewEffectsConsumer::accept, schedulersProvider.ui())
        .build()
  }

  private fun loadPatientDetails(scheduler: Scheduler): ObservableTransformer<LoadPatientDetails, TeleConsultSuccessEvent> {
    return ObservableTransformer { effects ->
      effects
          .observeOn(scheduler)
          .map { patientRepository.patientImmediate(it.patientUuid) }
          .map(::PatientDetailsLoaded)
    }
  }
}
