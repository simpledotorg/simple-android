package org.simple.clinic.patientattribute.entry

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.SheetBmiReadingBinding
import org.simple.clinic.di.injector
import org.simple.clinic.mobius.DeferredEventSource
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseBottomSheet
import org.simple.clinic.patientattribute.BMIReading
import org.simple.clinic.patientattribute.entry.compose.BMIEntryField
import org.simple.clinic.patientattribute.entry.compose.BMIEntrySheetView
import org.simple.clinic.widgets.UiEvent
import javax.inject.Inject

class BMIEntrySheet : BaseBottomSheet<
    BMIEntrySheet.Key,
    SheetBmiReadingBinding,
    BMIEntryModel,
    BMIEntryEvent,
    BMIEntryEffect,
    BMIEntryViewEffect>(),
    BMIEntryUi {

  @Inject
  lateinit var effectHandlerFactory: BMIEntryEffectHandler.Factory

  @Inject
  lateinit var router: Router

  private val additionalEvents = DeferredEventSource<BMIEntryEvent>()

  private val composeUiEvents = PublishSubject.create<UiEvent>()
  private val heightTextChanges = PublishSubject.create<String>()
  private val weightTextChanges = PublishSubject.create<String>()

  private var heightValue by mutableStateOf(TextFieldValue(""))
  private var weightValue by mutableStateOf(TextFieldValue(""))
  private var bmi by mutableStateOf<String?>(null)
  private var focusRequest by mutableStateOf<BMIEntryField?>(null)

  override fun defaultModel() = BMIEntryModel.default(
      bmiReading = screenKey.bmiReading,
  )

  override fun uiRenderer() = BMIEntryUiRenderer(this)

  override fun bindView(inflater: LayoutInflater, container: ViewGroup?) =
      SheetBmiReadingBinding.inflate(layoutInflater, container, false)

  override fun createUpdate() = BMIEntryUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<BMIEntryViewEffect>) =
      effectHandlerFactory.create(viewEffectsConsumer).build()

  override fun viewEffectsHandler() = BMIEntryViewEffectHandler(this)

  override fun additionalEventSources() = listOf(
      additionalEvents
  )

  override fun events() = Observable
      .mergeArray(
          heightChanges(),
          weightChanges(),
          composeUiEvents,
      )
      .compose(ReportAnalyticsEvents())
      .cast<BMIEntryEvent>()

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          BMIEntrySheetView(
              height = heightValue,
              weight = weightValue,
              bmi = bmi,
              focusRequest = focusRequest,
              onFocusRequestHandled = { focusRequest = null },
              onHeightChange = ::onHeightChanged,
              onWeightChange = ::onWeightChanged,
              onWeightBackspace = { composeUiEvents.onNext(WeightBackspaceClicked) },
              onSaveClick = { composeUiEvents.onNext(SaveClicked) },
              onBackClick = { composeUiEvents.onNext(BackPressed) },
              onHardwareBackPress = { composeUiEvents.onNext(BackPressed) }
          )
        }
      }
    }
  }

  private fun heightChanges(): Observable<UiEvent> = heightTextChanges.map(::HeightChanged)

  private fun weightChanges(): Observable<UiEvent> = weightTextChanges.map(::WeightChanged)

  private fun onHeightChanged(newHeight: TextFieldValue) {
    val hasTextChanged = newHeight.text != heightValue.text
    heightValue = newHeight
    if (hasTextChanged) {
      heightTextChanges.onNext(newHeight.text)
    }
  }

  private fun onWeightChanged(newWeight: TextFieldValue) {
    val hasTextChanged = newWeight.text != weightValue.text
    weightValue = newWeight
    if (hasTextChanged) {
      weightTextChanges.onNext(newWeight.text)
    }
  }

  override fun updateHeight(height: String) {
    if (heightValue.text != height) {
      heightValue = TextFieldValue(text = height, selection = TextRange.Zero)
      heightTextChanges.onNext(height)
    }
  }

  override fun updateWeight(weight: String) {
    if (weightValue.text != weight) {
      weightValue = TextFieldValue(text = weight, selection = TextRange.Zero)
      weightTextChanges.onNext(weight)
    }
  }

  override fun closeSheet(bmiReading: BMIReading?) {
    router.popWithResult(
        Succeeded(BMIAdded(bmiReading))
    )
  }

  override fun changeFocusToHeight() {
    heightValue = heightValue.copy(selection = TextRange(heightValue.text.length))
    focusRequest = BMIEntryField.HEIGHT
  }

  override fun changeFocusToWeight() {
    weightValue = weightValue.copy(selection = TextRange(weightValue.text.length))
    focusRequest = BMIEntryField.WEIGHT
  }

  override fun showBMI(bmi: String) {
    this.bmi = bmi
  }

  override fun hideBMI() {
    bmi = null
  }

  @Parcelize
  data class Key(
      val bmiReading: BMIReading? = null,
  ) : ScreenKey() {

    override val analyticsName = "BMI Entry Sheet"

    override val type = ScreenType.Modal

    override fun instantiateFragment() = BMIEntrySheet()
  }

  interface Injector {
    fun inject(target: BMIEntrySheet)
  }

  @Parcelize
  data class BMIAdded(
      val bmiReading: BMIReading?
  ) : Parcelable
}

