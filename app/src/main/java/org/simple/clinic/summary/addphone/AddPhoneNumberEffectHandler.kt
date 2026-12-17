package org.simple.clinic.summary.addphone

import com.spotify.mobius.functions.Consumer
import com.spotify.mobius.rx2.RxMobius
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import io.reactivex.Observable
import io.reactivex.ObservableTransformer
import org.simple.clinic.patient.PatientRepository
import org.simple.clinic.patient.PhoneNumberDetails
import org.simple.clinic.registration.phone.PhoneNumberValidator
import org.simple.clinic.util.scheduler.SchedulersProvider
import org.simple.clinic.uuid.UuidGenerator

class AddPhoneNumberEffectHandler @AssistedInject constructor(
    private val schedulersProvider: SchedulersProvider,
    private val repository: PatientRepository,
    private val uuidGenerator: UuidGenerator,
    private val validator: PhoneNumberValidator,
    @Assisted private val viewEffectsConsumer: Consumer<AddPhoneNumberViewEffect>
) {

  @AssistedFactory
  interface Factory {
    fun create(viewEffectsConsumer: Consumer<AddPhoneNumberViewEffect>): AddPhoneNumberEffectHandler
  }

  fun build(): ObservableTransformer<AddPhoneNumberEffect, AddPhoneNumberEvent> = RxMobius
      .subtypeEffectHandler<AddPhoneNumberEffect, AddPhoneNumberEvent>()
      .addTransformer(AddPhoneNumber::class.java, addPhoneNumber())
      .addConsumer(AddPhoneNumberViewEffect::class.java, viewEffectsConsumer::accept, schedulersProvider.ui())
      .addTransformer(ValidatePhoneNumber::class.java, validatePhoneNumber())
      .build()

  private fun validatePhoneNumber(): ObservableTransformer<ValidatePhoneNumber, AddPhoneNumberEvent> {
    return ObservableTransformer { effects ->
      effects
          .map { it.newNumber to validator.validate(it.newNumber) }
          .map { (newNumber, result) -> PhoneNumberValidated(newNumber, result) }
    }
  }

  private fun addPhoneNumber(): ObservableTransformer<AddPhoneNumber, AddPhoneNumberEvent> {
    return ObservableTransformer { effects ->
      effects
          .observeOn(schedulersProvider.io())
          .flatMap {
            repository.createPhoneNumberForPatient(
                uuid = uuidGenerator.v4(),
                patientUuid = it.patientUuid,
                numberDetails = PhoneNumberDetails.mobile(it.newNumber),
                active = true
            ).andThen(Observable.just(PhoneNumberAdded))
          }
    }
  }
}
