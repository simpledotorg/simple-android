package org.simple.clinic.teleconsultlog.drugduration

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
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import io.github.inflationx.viewpump.ViewPumpContextWrapper
import io.reactivex.Observable
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.ClinicApp
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.di.InjectorProviderContextWrapper
import org.simple.clinic.feature.Features
import org.simple.clinic.mobius.MobiusDelegate
import org.simple.clinic.teleconsultlog.drugduration.compose.DrugDurationSheetView
import org.simple.clinic.teleconsultlog.drugduration.di.DrugDurationComponent
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.util.withLocale
import org.simple.clinic.util.wrap
import org.simple.clinic.widgets.BottomSheetActivity
import java.time.Duration
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

class DrugDurationSheet : BottomSheetActivity(), DrugDurationUi, DrugDurationUiActions {

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var drugDurationUpdate: DrugDurationUpdate

  @Inject
  lateinit var effectHandlerFactory: DrugDurationEffectHandler.Factory

  @Inject
  lateinit var features: Features

  companion object {
    private const val EXTRA_DRUG_DURATION = "drugDuration"
    private const val EXTRA_SAVED_DRUG_UUID = "savedDrugUuid"
    private const val EXTRA_SAVED_DURATION = "savedDrugDuration"
    private const val KEY_DURATION_TEXT = "durationText"

    fun intent(
        context: Context,
        drugDuration: DrugDuration
    ): Intent {
      return Intent(context, DrugDurationSheet::class.java).apply {
        putExtra(EXTRA_DRUG_DURATION, drugDuration)
      }
    }

    fun readSavedDrugDuration(intent: Intent): SavedDrugDuration {
      val uuid = intent.getSerializableExtra(EXTRA_SAVED_DRUG_UUID) as UUID
      val duration = intent.extras!!.getInt(EXTRA_SAVED_DURATION)

      return SavedDrugDuration(
          drugUuid = uuid,
          duration = Duration.ofDays(duration.toLong())
      )
    }
  }

  private lateinit var component: DrugDurationComponent

  private val drugDuration by unsafeLazy {
    intent.getParcelableExtra<DrugDuration>(EXTRA_DRUG_DURATION)!!
  }

  private val imeDoneClicks = PublishSubject.create<DrugDurationEvent>()

  private val durationTextChanges = PublishSubject.create<DrugDurationEvent>()

  private var durationText by mutableStateOf(TextFieldValue(""))

  private var durationError by mutableStateOf<String?>(null)

  private val events by unsafeLazy {
    Observable
        .merge(
            imeDoneClicks,
            durationChanges()
        )
        .compose(ReportAnalyticsEvents())
  }

  private val delegate by unsafeLazy {
    val uiRenderer = DrugDurationUiRenderer(this)

    MobiusDelegate.forActivity(
        events = events.ofType(),
        defaultModel = DrugDurationModel.create(drugDuration.duration),
        init = DrugDurationInit(),
        update = drugDurationUpdate,
        effectHandler = effectHandlerFactory.create(this).build(),
        modelUpdateListener = uiRenderer::render
    )
  }

  override fun onStart() {
    super.onStart()
    delegate.start()
  }

  override fun onStop() {
    delegate.stop()
    super.onStop()
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (savedInstanceState != null) {
      val savedText = savedInstanceState.getString(KEY_DURATION_TEXT).orEmpty()
      durationText = TextFieldValue(text = savedText, selection = TextRange(savedText.length))
    }

    val title = getString(R.string.drug_duration_title, drugDuration.name, drugDuration.dosage)

    val composeView = ComposeView(this).apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          DrugDurationSheetView(
              title = title,
              duration = durationText,
              error = durationError,
              onDurationChange = ::onDurationTextChanged,
              onDoneClick = { imeDoneClicks.onNext(DrugDurationSaveClicked) }
          )
        }
      }
    }
    setContentView(composeView)

    delegate.onRestoreInstanceState(savedInstanceState)
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_DURATION_TEXT, durationText.text)
    delegate.onSaveInstanceState(outState)
  }

  override fun attachBaseContext(baseContext: Context) {
    setupDi()

    val wrappedContext = baseContext
        .wrap { InjectorProviderContextWrapper.wrap(it, component) }
        .wrap { ViewPumpContextWrapper.wrap(it) }

    super.attachBaseContext(wrappedContext)
    applyOverrideConfiguration(Configuration())
  }

  override fun applyOverrideConfiguration(overrideConfiguration: Configuration) {
    super.applyOverrideConfiguration(overrideConfiguration.withLocale(locale, features))
  }

  private fun setupDi() {
    component = ClinicApp.appComponent
        .drugDurationComponent()
        .create(activity = this)

    component.inject(this)
  }

  private fun durationChanges(): Observable<DrugDurationEvent> {
    return Observable.defer {
      durationTextChanges.startWith(DurationChanged(durationText.text))
    }
  }

  private fun onDurationTextChanged(value: TextFieldValue) {
    val textChanged = value.text != durationText.text
    durationText = value
    if (textChanged) {
      durationTextChanges.onNext(DurationChanged(value.text))
    }
  }

  override fun showBlankDurationError() {
    durationError = getString(R.string.drug_duration_empty_error)
  }

  override fun showMaxDrugDurationError(maxAllowedDurationInDays: Int) {
    durationError = getString(R.string.drug_duration_max_error, maxAllowedDurationInDays.toString())
  }

  override fun hideDurationError() {
    durationError = null
  }

  override fun saveDrugDuration(duration: Int) {
    val intent = Intent().apply {
      putExtra(EXTRA_SAVED_DRUG_UUID, drugDuration.uuid)
      putExtra(EXTRA_SAVED_DURATION, duration)
    }
    setResult(Activity.RESULT_OK, intent)
    finish()
  }

  override fun prefillDrugDuration(duration: String) {
    durationText = TextFieldValue(text = duration, selection = TextRange(duration.length))
    durationTextChanges.onNext(DurationChanged(duration))
  }
}
