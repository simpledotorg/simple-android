package org.simple.clinic.bloodsugar.selection.type

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import io.github.inflationx.viewpump.ViewPumpContextWrapper
import org.simple.clinic.ClinicApp
import org.simple.clinic.bloodsugar.BloodSugarMeasurementType
import org.simple.clinic.bloodsugar.selection.type.compose.BloodSugarTypePickerSheetView
import org.simple.clinic.bloodsugar.selection.type.compose.bloodSugarTypes
import org.simple.clinic.bloodsugar.selection.type.di.BloodSugarTypePickerSheetComponent
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.di.InjectorProviderContextWrapper
import org.simple.clinic.feature.Features
import org.simple.clinic.util.withLocale
import org.simple.clinic.util.wrap
import org.simple.clinic.widgets.BottomSheetActivity
import java.util.Locale
import javax.inject.Inject

class BloodSugarTypePickerSheet : BottomSheetActivity() {

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var features: Features

  private lateinit var component: BloodSugarTypePickerSheetComponent

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val composeView = ComposeView(this).apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          BloodSugarTypePickerSheetView(
              types = bloodSugarTypes,
              onTypeSelected = ::onBloodSugarTypeSelected
          )
        }
      }
    }
    setContentView(composeView)
  }

  private fun onBloodSugarTypeSelected(type: BloodSugarMeasurementType) {
    val intent = Intent()
    intent.putExtra(EXTRA_BLOOD_SUGAR_TYPE, type)
    setResult(Activity.RESULT_OK, intent)
    finish()
  }

  override fun attachBaseContext(baseContext: Context) {
    setupDiGraph()

    val wrappedContext = baseContext
        .wrap { InjectorProviderContextWrapper.wrap(it, component) }
        .wrap { ViewPumpContextWrapper.wrap(it) }

    super.attachBaseContext(wrappedContext)
    applyOverrideConfiguration(Configuration())
  }

  override fun applyOverrideConfiguration(overrideConfiguration: Configuration) {
    super.applyOverrideConfiguration(overrideConfiguration.withLocale(locale, features))
  }

  private fun setupDiGraph() {
    component = ClinicApp.appComponent
        .bloodSugarTypePickerSheetComponent()
        .create(activity = this)

    component.inject(this)
  }

  companion object {

    const val EXTRA_BLOOD_SUGAR_TYPE = "blood_sugar_type"

    fun intent(context: Context): Intent {
      return Intent(context, BloodSugarTypePickerSheet::class.java)
    }

    fun selectedBloodSugarType(data: Intent): BloodSugarMeasurementType {
      return data.getParcelableExtra(EXTRA_BLOOD_SUGAR_TYPE)!!
    }
  }
}
