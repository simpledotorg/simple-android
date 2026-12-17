package org.simple.clinic.scheduleappointment.facilityselection

import com.spotify.mobius.functions.Consumer
import com.spotify.mobius.rx2.RxMobius
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import io.reactivex.ObservableTransformer
import org.simple.clinic.util.scheduler.SchedulersProvider

class FacilitySelectionEffectHandler @AssistedInject constructor(
    private val schedulers: SchedulersProvider,
    @Assisted private val viewEffectsConsumer: Consumer<FacilitySelectionViewEffect>
) {

  @AssistedFactory
  interface Factory {
    fun create(viewEffectsConsumer: Consumer<FacilitySelectionViewEffect>): FacilitySelectionEffectHandler
  }

  fun build(): ObservableTransformer<FacilitySelectionEffect, FacilitySelectionEvent> {
    return RxMobius
        .subtypeEffectHandler<FacilitySelectionEffect, FacilitySelectionEvent>()
        .addConsumer(FacilitySelectionViewEffect::class.java, viewEffectsConsumer::accept, schedulers.ui())
        .build()
  }
}
