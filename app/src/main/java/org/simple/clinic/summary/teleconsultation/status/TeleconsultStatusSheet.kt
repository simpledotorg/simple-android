package org.simple.clinic.summary.teleconsultation.status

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
import androidx.core.os.BundleCompat
import io.github.inflationx.viewpump.ViewPumpContextWrapper
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import org.simple.clinic.ClinicApp
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.di.InjectorProviderContextWrapper
import org.simple.clinic.feature.Features
import org.simple.clinic.mobius.MobiusDelegate
import org.simple.clinic.summary.teleconsultation.status.compose.TeleconsultStatusSheetView
import org.simple.clinic.teleconsultlog.teleconsultrecord.TeleconsultStatus
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.util.withLocale
import org.simple.clinic.util.wrap
import org.simple.clinic.widgets.BottomSheetActivity
import org.simple.clinic.widgets.UiEvent
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

class TeleconsultStatusSheet : BottomSheetActivity(), TeleconsultStatusUi, TeleconsultStatusUiAction {

  companion object {
    private const val EXTRA_TELECONSULT_RECORD_ID = "teleconsultRecordId"
    private const val KEY_SELECTED_TELECONSULT_STATUS = "selectedTeleconsultStatus"

    fun intent(
        context: Context,
        teleconsultRecordId: UUID
    ): Intent {
      return Intent(context, TeleconsultStatusSheet::class.java).apply {
        putExtra(EXTRA_TELECONSULT_RECORD_ID, teleconsultRecordId)
      }
    }
  }

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var effectHandlerFactory: TeleconsultStatusEffectHandler.Factory

  @Inject
  lateinit var features: Features

  private lateinit var component: TeleconsultStatusComponent

  private val teleconsultRecordId by unsafeLazy {
    intent.getSerializableExtra(EXTRA_TELECONSULT_RECORD_ID) as UUID
  }

  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var selectedStatus by mutableStateOf<TeleconsultStatus?>(null)

  private var doneButtonEnabled by mutableStateOf(false)

  private val events by unsafeLazy {
    composeUiEvents
        .compose(ReportAnalyticsEvents())
  }

  private val delegate by unsafeLazy {
    val uiRenderer = TeleconsultStatusUiRenderer(this)

    MobiusDelegate.forActivity(
        events = events.ofType(),
        defaultModel = TeleconsultStatusModel.create(
            teleconsultRecordId = teleconsultRecordId
        ),
        update = TeleconsultStatusUpdate(),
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
      selectedStatus = BundleCompat.getParcelable(savedInstanceState, KEY_SELECTED_TELECONSULT_STATUS, TeleconsultStatus::class.java)
    }

    val composeView = ComposeView(this).apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          TeleconsultStatusSheetView(
              selectedStatus = selectedStatus,
              doneButtonEnabled = doneButtonEnabled,
              onStatusSelected = { status ->
                selectedStatus = status
                composeUiEvents.onNext(TeleconsultStatusChanged(status))
              },
              onDoneClick = { composeUiEvents.onNext(DoneClicked) }
          )
        }
      }
    }
    setContentView(composeView)
    delegate.onRestoreInstanceState(savedInstanceState)
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putParcelable(KEY_SELECTED_TELECONSULT_STATUS, selectedStatus)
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
        .teleconsultStatusComponent()
        .create(activity = this)

    component.inject(this)
  }

  override fun enableDoneButton() {
    doneButtonEnabled = true
  }

  override fun dismissSheet() {
    val intent = Intent()
    setResult(Activity.RESULT_OK, intent)

    finish()
  }
}
