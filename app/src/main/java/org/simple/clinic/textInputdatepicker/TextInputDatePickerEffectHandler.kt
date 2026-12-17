package org.simple.clinic.textInputdatepicker

import com.spotify.mobius.functions.Consumer
import com.spotify.mobius.rx2.RxMobius
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import io.reactivex.ObservableTransformer
import io.reactivex.Scheduler
import org.simple.clinic.textInputdatepicker.TextInputDatePickerEffect.PrefilledDate
import org.simple.clinic.textInputdatepicker.TextInputDatePickerEffect.SetDateOnInputFields
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.scheduler.SchedulersProvider
import org.simple.clinic.util.toLocalDateAtZone
import java.time.Instant
import java.time.LocalDate

class TextInputDatePickerEffectHandler @AssistedInject constructor(
    private val schedulersProvider: SchedulersProvider,
    @Assisted private val viewEffectsConsumer: Consumer<TextInputDatePickerViewEffect>,
    private val userClock: UserClock
) {

  @AssistedFactory
  interface Factory {
    fun create(viewEffectsConsumer: Consumer<TextInputDatePickerViewEffect>): TextInputDatePickerEffectHandler
  }

  fun build(): ObservableTransformer<TextInputDatePickerEffect, TextInputDatePickerEvent> {
    return RxMobius
        .subtypeEffectHandler<TextInputDatePickerEffect, TextInputDatePickerEvent>()
        .addConsumer(TextInputDatePickerViewEffect::class.java, viewEffectsConsumer::accept, schedulersProvider.ui())
        .addTransformer(PrefilledDate::class.java, prefilledDate(schedulersProvider.ui()))
        .build()
  }

  private fun prefilledDate(scheduler: Scheduler): ObservableTransformer<PrefilledDate, TextInputDatePickerEvent> {
    return ObservableTransformer { prefilledDate ->
      prefilledDate
          .map(::getCurrentDateOrPrefilledDate)
          .observeOn(scheduler)
          .doOnNext { viewEffectsConsumer.accept(SetDateOnInputFields(it)) }
          .map { DatePrefilled(it) }
    }
  }

  private fun getCurrentDateOrPrefilledDate(prefillDate: PrefilledDate?): LocalDate {
    return if (prefillDate?.date != null) {
      prefillDate.date
    } else {
      val nowDate = Instant.now(userClock)
      nowDate.toLocalDateAtZone(userClock.zone)
    }
  }
}
