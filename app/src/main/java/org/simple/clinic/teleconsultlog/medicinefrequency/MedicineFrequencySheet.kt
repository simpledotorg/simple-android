package org.simple.clinic.teleconsultlog.medicinefrequency

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import io.github.inflationx.viewpump.ViewPumpContextWrapper
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.ClinicApp
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.di.InjectorProviderContextWrapper
import org.simple.clinic.drugs.search.DrugFrequency
import org.simple.clinic.drugs.selection.custom.drugfrequency.country.DrugFrequencyLabel
import org.simple.clinic.feature.Features
import org.simple.clinic.mobius.MobiusDelegate
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency.BD
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency.OD
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency.QDS
import org.simple.clinic.teleconsultlog.medicinefrequency.MedicineFrequency.TDS
import org.simple.clinic.teleconsultlog.medicinefrequency.compose.MedicineFrequencyOption
import org.simple.clinic.teleconsultlog.medicinefrequency.compose.MedicineFrequencySheetView
import org.simple.clinic.teleconsultlog.medicinefrequency.di.MedicineFrequencyComponent
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.util.withLocale
import org.simple.clinic.util.wrap
import org.simple.clinic.widgets.BottomSheetActivity
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

class MedicineFrequencySheet : BottomSheetActivity(), MedicineFrequencySheetUiActions {

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var effectHandlerFactory: MedicineFrequencyEffectHandler.Factory

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var drugFrequencyToLabelMap: Map<DrugFrequency?, DrugFrequencyLabel>

  private lateinit var component: MedicineFrequencyComponent

  private val composeUiEvents = PublishSubject.create<MedicineFrequencyEvent>()

  private var selectedFrequency by mutableStateOf<MedicineFrequency?>(null)

  companion object {
    private const val MEDICINE_FREQUENCY = "medicineFrequency"
    private const val EXTRA_SAVED_MEDICINE_UUID = "savedMedicineUuid"
    private const val EXTRA_SAVED_MEDICINE_FREQUENCY = "savedMedicineFrequency"

    fun intent(
        context: Context,
        medicineFrequencySheetExtra: MedicineFrequencySheetExtra
    ): Intent {
      return Intent(context, MedicineFrequencySheet::class.java).apply {
        putExtra(MEDICINE_FREQUENCY, medicineFrequencySheetExtra)
      }
    }

    fun readSavedDrugFrequency(intent: Intent): SavedDrugFrequency {
      val uuid = intent.getSerializableExtra(EXTRA_SAVED_MEDICINE_UUID) as UUID
      val medicineFrequency = intent.getParcelableExtra<MedicineFrequency>(EXTRA_SAVED_MEDICINE_FREQUENCY)!!

      return SavedDrugFrequency(
          drugUuid = uuid,
          frequency = medicineFrequency
      )
    }
  }

  private val medicineFrequencyExtra by unsafeLazy {
    intent.getParcelableExtra<MedicineFrequencySheetExtra>(MEDICINE_FREQUENCY)!!
  }

  private val events by unsafeLazy {
    composeUiEvents
        .compose(ReportAnalyticsEvents())
  }

  private val delegate by unsafeLazy {
    MobiusDelegate.forActivity(
        events = events.ofType(),
        defaultModel = MedicineFrequencyModel.create(medicineFrequency = medicineFrequencyExtra.medicineFrequency),
        init = MedicineFrequencyInit(),
        update = MedicineFrequencyUpdate(),
        effectHandler = effectHandlerFactory.create(this).build()
    )
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val title = getString(R.string.drug_duration_title, medicineFrequencyExtra.name, medicineFrequencyExtra.dosage)
    val options = drugFrequencyOptions()

    val composeView = ComposeView(this).apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          MedicineFrequencySheetView(
              title = title,
              options = options,
              selectedFrequency = selectedFrequency,
              onFrequencySelected = ::checkMedicineFrequency,
              onSaveClick = { composeUiEvents.onNext(SaveMedicineFrequencyClicked) }
          )
        }
      }
    }
    setContentView(composeView)
  }

  private fun drugFrequencyOptions(): List<MedicineFrequencyOption> {
    val medicineFrequencyToLabelMap = drugFrequencyToLabelMap
        .mapKeys { (drugFrequency, _) ->
          MedicineFrequency.fromDrugFrequency(drugFrequency)
        }

    return listOf(OD, BD, TDS, QDS).map { medicineFrequency ->
      MedicineFrequencyOption(
          medicineFrequency = medicineFrequency,
          label = medicineFrequencyToLabelMap[medicineFrequency]!!.label
      )
    }
  }

  private fun checkMedicineFrequency(medicineFrequency: MedicineFrequency?) {
    if (medicineFrequency == selectedFrequency) return

    selectedFrequency = medicineFrequency
    if (medicineFrequency != null) {
      composeUiEvents.onNext(MedicineFrequencyChanged(medicineFrequency))
    }
  }

  override fun setMedicineFrequency(medicineFrequency: MedicineFrequency) {
    val frequencyToCheck = when (medicineFrequency) {
      OD, BD, TDS, QDS -> medicineFrequency
      is MedicineFrequency.Unknown -> null
    }
    checkMedicineFrequency(frequencyToCheck)
  }

  override fun saveMedicineFrequency(medicineFrequency: MedicineFrequency) {
    val intent = Intent().apply {
      putExtra(EXTRA_SAVED_MEDICINE_UUID, medicineFrequencyExtra.uuid)
      putExtra(EXTRA_SAVED_MEDICINE_FREQUENCY, medicineFrequency)
    }
    setResult(Activity.RESULT_OK, intent)
    finish()
  }

  override fun onStart() {
    super.onStart()
    delegate.start()
  }

  override fun onStop() {
    delegate.stop()
    super.onStop()
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    delegate.onSaveInstanceState(outState)
  }

  override fun onRestoreInstanceState(savedInstanceState: Bundle) {
    super.onRestoreInstanceState(savedInstanceState)
    delegate.onRestoreInstanceState(savedInstanceState)
  }

  override fun attachBaseContext(newBaseContext: Context) {
    setUpDependencyInjection()

    val context = newBaseContext
        .wrap { InjectorProviderContextWrapper.wrap(it, component) }
        .wrap { ViewPumpContextWrapper.wrap(it) }
    super.attachBaseContext(context)
    applyOverrideConfiguration(Configuration())
  }

  override fun applyOverrideConfiguration(overrideConfiguration: Configuration) {
    super.applyOverrideConfiguration(overrideConfiguration.withLocale(locale, features))
  }

  private fun setUpDependencyInjection() {
    component = ClinicApp.appComponent
        .medicineFrequencyComponent()
        .create(activity = this)

    component.inject(this)
  }
}
