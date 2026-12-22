package org.simple.clinic.summary.addcholesterol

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
import androidx.fragment.app.Fragment
import com.spotify.mobius.Update
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.ObservableTransformer
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.SheetCholesterolEntryBinding
import org.simple.clinic.di.injector
import org.simple.clinic.mobius.ViewEffectsHandler
import org.simple.clinic.mobius.ViewRenderer
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseBottomSheet
import org.simple.clinic.summary.addcholesterol.compose.CholesterolEntrySheetView
import org.simple.clinic.widgets.UiEvent
import java.util.UUID
import javax.inject.Inject

class CholesterolEntrySheet : BaseBottomSheet<
    CholesterolEntrySheet.Key,
    SheetCholesterolEntryBinding,
    CholesterolEntryModel,
    CholesterolEntryEvent,
    CholesterolEntryEffect,
    CholesterolEntryViewEffect>(), CholesterolEntryUi, CholesterolEntryUiActions {

  companion object {
    private const val KEY_CHOLESTEROL = "org.simple.clinic.summary.addcholesterol.CholesterolEntrySheet.KEY_CHOLESTEROL"
  }

  @Inject
  lateinit var cholesterolEntryEffectHandlerFactory: CholesterolEntryEffectHandler.Factory

  @Inject
  lateinit var router: Router

  private val composeUiEvents = PublishSubject.create<UiEvent>()
  private val cholesterolTextChanges = PublishSubject.create<String>()

  private var cholesterol by mutableStateOf(TextFieldValue(""))
  private var showProgress by mutableStateOf(false)
  private var errorMessage by mutableStateOf<String?>(null)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun defaultModel() = CholesterolEntryModel.create(
      patientUUID = screenKey.patientUuid,
  )

  override fun bindView(inflater: LayoutInflater, container: ViewGroup?) = SheetCholesterolEntryBinding
      .inflate(inflater, container, false)

  override fun createUpdate(): Update<CholesterolEntryModel, CholesterolEntryEvent, CholesterolEntryEffect> {
    return CholesterolEntryUpdate()
  }

  override fun createEffectHandler(viewEffectsConsumer: Consumer<CholesterolEntryViewEffect>): ObservableTransformer<CholesterolEntryEffect, CholesterolEntryEvent> {
    return cholesterolEntryEffectHandlerFactory.create(viewEffectsConsumer).build()
  }

  override fun viewEffectsHandler(): ViewEffectsHandler<CholesterolEntryViewEffect> {
    return CholesterolEntryViewEffectHandler(this)
  }

  override fun uiRenderer(): ViewRenderer<CholesterolEntryModel> {
    return CholesterolEntryUiRenderer(this)
  }

  override fun events() = Observable
      .mergeArray(
          composeUiEvents,
          cholesterolTextChanges(),
      )
      .compose(ReportAnalyticsEvents())
      .cast<CholesterolEntryEvent>()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    savedInstanceState?.getString(KEY_CHOLESTEROL)?.let { savedCholesterol ->
      cholesterol = TextFieldValue(text = savedCholesterol, selection = TextRange(savedCholesterol.length))
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_CHOLESTEROL, cholesterol.text)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          CholesterolEntrySheetView(
              cholesterol = cholesterol,
              showProgress = showProgress,
              errorMessage = errorMessage,
              onCholesterolChange = ::onCholesterolChanged,
              onSaveClick = { composeUiEvents.onNext(SaveClicked) },
              onHardwareBackPress = { composeUiEvents.onNext(KeyboardClosed) }
          )
        }
      }
    }
  }

  private fun onCholesterolChanged(newCholesterol: TextFieldValue) {
    val hasTextChanged = newCholesterol.text != cholesterol.text
    cholesterol = newCholesterol
    if (hasTextChanged) {
      cholesterolTextChanges.onNext(newCholesterol.text)
    }
  }

  override fun hideErrorMessage() {
    errorMessage = null
  }

  override fun dismissSheet() {
    router.popWithResult(Succeeded(CholesterolAdded))
  }

  override fun showReqMaxCholesterolError() {
    showCholesterolErrorMessage(getString(R.string.cholesterol_error_upper_limit))
  }

  override fun showReqMinCholesterolError() {
    showCholesterolErrorMessage(getString(R.string.cholesterol_error_lower_limit))
  }

  override fun showProgress() {
    showProgress = true
  }

  override fun hideProgress() {
    showProgress = false
  }

  private fun showCholesterolErrorMessage(message: String) {
    errorMessage = message
  }

  private fun cholesterolTextChanges(): Observable<UiEvent> = Observable
      .defer { cholesterolTextChanges.startWith(cholesterol.text) }
      .map { CholesterolChanged(it.toFloatOrNull() ?: 0f) }

  @Parcelize
  data class Key(
      val patientUuid: UUID,
      override val analyticsName: String = "Cholesterol Entry Sheet",
      override val type: ScreenType = ScreenType.Modal,
  ) : ScreenKey() {

    override fun instantiateFragment(): Fragment {
      return CholesterolEntrySheet()
    }
  }

  interface Injector {
    fun inject(target: CholesterolEntrySheet)
  }

  @Parcelize
  data object CholesterolAdded : Parcelable
}
