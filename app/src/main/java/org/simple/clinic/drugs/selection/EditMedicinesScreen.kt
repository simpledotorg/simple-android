package org.simple.clinic.drugs.selection

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenPatientPrescribedDrugsEntryBinding
import org.simple.clinic.di.injector
import org.simple.clinic.drugs.AddNewPrescriptionClicked
import org.simple.clinic.drugs.CustomPrescriptionClicked
import org.simple.clinic.drugs.EditMedicinesEffect
import org.simple.clinic.drugs.EditMedicinesEffectHandler
import org.simple.clinic.drugs.EditMedicinesEvent
import org.simple.clinic.drugs.EditMedicinesInit
import org.simple.clinic.drugs.EditMedicinesModel
import org.simple.clinic.drugs.EditMedicinesUiRenderer
import org.simple.clinic.drugs.EditMedicinesUpdate
import org.simple.clinic.drugs.EditMedicinesViewEffect
import org.simple.clinic.drugs.EditMedicinesViewEffectHandler
import org.simple.clinic.drugs.PrescribedDrug
import org.simple.clinic.drugs.PrescribedDrugsDoneClicked
import org.simple.clinic.drugs.PresribedDrugsRefillClicked
import org.simple.clinic.drugs.ProtocolDrugClicked
import org.simple.clinic.drugs.search.DrugsSearchScreen
import org.simple.clinic.drugs.selection.compose.EditMedicinesScreenView
import org.simple.clinic.drugs.selection.custom.CustomDrugEntrySheet
import org.simple.clinic.drugs.selection.custom.OpenAs
import org.simple.clinic.drugs.selection.dosage.DosagePickerSheet
import org.simple.clinic.feature.Features
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.widgets.UiEvent
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

class EditMedicinesScreen :
    BaseScreen<
        PrescribedDrugsScreenKey,
        ScreenPatientPrescribedDrugsEntryBinding,
        EditMedicinesModel,
        EditMedicinesEvent,
        EditMedicinesEffect,
        EditMedicinesViewEffect>(), EditMedicinesUi, EditMedicinesUiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: EditMedicinesEffectHandler.Factory

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var features: Features

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private val composeView
    get() = binding.composeView

  private var drugs by mutableStateOf<List<DrugListItem>>(emptyList())
  private var showDoneButton by mutableStateOf(false)
  private var showRefillMedicineButton by mutableStateOf(false)

  private val patientUuid by unsafeLazy {
    screenKey.patientUuid
  }

  override fun defaultModel() = EditMedicinesModel.create(patientUuid = patientUuid)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenPatientPrescribedDrugsEntryBinding.inflate(layoutInflater, container, false)

  override fun uiRenderer() = EditMedicinesUiRenderer(this)

  override fun events() = composeUiEvents
      .compose(ReportAnalyticsEvents())
      .cast<EditMedicinesEvent>()

  override fun createUpdate() = EditMedicinesUpdate(LocalDate.now(userClock), userClock.zone)

  override fun createInit() = EditMedicinesInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<EditMedicinesViewEffect>) = effectHandlerFactory.create(viewEffectsConsumer).build()

  override fun viewEffectHandler() = EditMedicinesViewEffectHandler(this)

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
          EditMedicinesScreenView(
              drugs = drugs,
              showDoneButton = showDoneButton,
              showRefillMedicineButton = showRefillMedicineButton,
              onBackClick = { router.pop() },
              onProtocolDrugClick = { drugName, prescribedDrug ->
                composeUiEvents.onNext(ProtocolDrugClicked(drugName, prescribedDrug))
              },
              onCustomDrugClick = { composeUiEvents.onNext(CustomPrescriptionClicked(it)) },
              onAddNewPrescriptionClick = { composeUiEvents.onNext(AddNewPrescriptionClicked) },
              onDoneClick = { composeUiEvents.onNext(PrescribedDrugsDoneClicked) },
              onRefillMedicineClick = { composeUiEvents.onNext(PresribedDrugsRefillClicked) }
          )
        }
      }
    }
  }

  override fun showRefillMedicineButton() {
    showRefillMedicineButton = true
  }

  override fun showDoneButton() {
    showDoneButton = true
  }

  override fun hideRefillMedicineButton() {
    showRefillMedicineButton = false
  }

  override fun hideDoneButton() {
    showDoneButton = false
  }

  override fun populateDrugsList(protocolDrugItems: List<DrugListItem>) {
    drugs = protocolDrugItems + AddNewPrescriptionListItem
  }

  override fun showNewPrescriptionEntrySheet(patientUuid: UUID) {
    router.push(DrugsSearchScreen.Key(patientId = patientUuid))
  }

  override fun goBackToPatientSummary() {
    router.pop()
  }

  override fun showDosageSelectionSheet(
      drugName: String,
      patientUuid: UUID,
      prescribedDrugUuid: UUID?
  ) {
    activity.startActivity(DosagePickerSheet.intent(requireContext(), drugName, patientUuid, prescribedDrugUuid))
  }

  override fun showUpdateCustomPrescriptionSheet(prescribedDrug: PrescribedDrug) {
    router.push(CustomDrugEntrySheet.Key(OpenAs.Update(prescribedDrug.uuid), prescribedDrug.patientUuid))
  }

  interface Injector {
    fun inject(target: EditMedicinesScreen)
  }
}
