package org.simple.clinic.patientattribute.entry

import com.spotify.mobius.functions.Consumer
import com.spotify.mobius.rx2.RxMobius
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import io.reactivex.ObservableTransformer
import org.simple.clinic.util.scheduler.SchedulersProvider

class BMIEntryEffectHandler @AssistedInject constructor(
    @Assisted private val viewEffectsConsumer: Consumer<BMIEntryViewEffect>,
    private val schedulersProvider: SchedulersProvider,
) {

  @AssistedFactory
  interface Factory {
    fun create(viewEffectsConsumer: Consumer<BMIEntryViewEffect>): BMIEntryEffectHandler
  }

  fun build(): ObservableTransformer<BMIEntryEffect, BMIEntryEvent> {
    return RxMobius
        .subtypeEffectHandler<BMIEntryEffect, BMIEntryEvent>()
        .addConsumer(BMIEntryViewEffect::class.java, viewEffectsConsumer::accept, schedulersProvider.ui())
        .build()
  }
}
