package org.simple.clinic.drugs.search

import com.spotify.mobius.functions.Consumer
import com.spotify.mobius.rx2.RxMobius
import dagger.Lazy
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import io.reactivex.ObservableTransformer
import org.simple.clinic.di.PagingSize
import org.simple.clinic.di.PagingSize.Page.DrugsSearchResults
import org.simple.clinic.facility.Facility
import org.simple.clinic.util.PagerFactory
import org.simple.clinic.util.scheduler.SchedulersProvider

class DrugSearchEffectHandler @AssistedInject constructor(
    private val schedulersProvider: SchedulersProvider,
    private val drugsRepository: DrugRepository,
    private val pagerFactory: PagerFactory,
    private val currentFacility: Lazy<Facility>,
    @PagingSize(DrugsSearchResults) private val drugsSearchResultsPageSize: Int,
    @Assisted private val viewEffectsConsumer: Consumer<DrugSearchViewEffect>
) {

  @AssistedFactory
  interface Factory {
    fun create(viewEffectsConsumer: Consumer<DrugSearchViewEffect>): DrugSearchEffectHandler
  }

  fun build(): ObservableTransformer<DrugSearchEffect, DrugSearchEvent> {
    return RxMobius
        .subtypeEffectHandler<DrugSearchEffect, DrugSearchEvent>()
        .addTransformer(SearchDrugs::class.java, searchDrugs())
        .addConsumer(DrugSearchViewEffect::class.java, viewEffectsConsumer::accept, schedulersProvider.ui())
        .build()
  }

  private fun searchDrugs(): ObservableTransformer<SearchDrugs, DrugSearchEvent> {
    return ObservableTransformer { effects ->
      effects
          .observeOn(schedulersProvider.io())
          .switchMap {
            val currentFacilityProtocolId = currentFacility.get().protocolUuid
            pagerFactory.createPager(
                sourceFactory = { drugsRepository.searchForNonProtocolDrugs(it.searchQuery, currentFacilityProtocolId) },
                pageSize = drugsSearchResultsPageSize,
                enablePlaceholders = false
            )
          }
          .map(::DrugsSearchResultsLoaded)
    }
  }
}
