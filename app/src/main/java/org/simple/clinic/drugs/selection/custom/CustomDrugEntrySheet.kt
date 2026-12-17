package org.simple.clinic.drugs.selection.custom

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.SheetCustomDrugEntryBinding
import org.simple.clinic.di.injector
import org.simple.clinic.drugs.search.DrugFrequency
import org.simple.clinic.drugs.selection.PrescribedDrugsScreenKey
import org.simple.clinic.drugs.selection.custom.compose.CustomDrugEntrySheetView
import org.simple.clinic.drugs.selection.custom.drugfrequency.SelectDrugFrequencyDialog
import org.simple.clinic.feature.Features
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseBottomSheet
import org.simple.clinic.util.setFragmentResultListener
import org.simple.clinic.util.unsafeLazy
import org.simple.clinic.widgets.UiEvent
import org.simple.clinic.widgets.hideKeyboard
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

class CustomDrugEntrySheet : BaseBottomSheet<
    CustomDrugEntrySheet.Key,
    SheetCustomDrugEntryBinding,
    CustomDrugEntryModel,
    CustomDrugEntryEvent,
    CustomDrugEntryEffect,
    CustomDrugEntryViewEffect>(), CustomDrugEntryUi, CustomDrugEntrySheetUiActions {

  @Inject
  lateinit var locale: Locale

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: CustomDrugEntryEffectHandler.Factory

  private val hotEvents: PublishSubject<CustomDrugEntryEvent> = PublishSubject.create()
  private val composeUiEvents = PublishSubject.create<UiEvent>()
  private val dosageTextChanges = PublishSubject.create<String>()
  private val dosageFocusChanges = PublishSubject.create<Boolean>()

  private val openAs by unsafeLazy { screenKey.openAs }

  private val composeView
    get() = binding.composeView

  private var showProgress by mutableStateOf(false)
  private var showCustomDrugEntryUi by mutableStateOf(true)
  private var title by mutableStateOf("")
  private var showRemoveButton by mutableStateOf(true)
  private var dosage by mutableStateOf(TextFieldValue(""))
  private var dosageHasFocus = false
  private var frequencyLabel by mutableStateOf<String?>(null)
  private var saveButtonTextRes by mutableStateOf(R.string.custom_drug_entry_sheet_save_button_text)
  private var isSaveInProgress by mutableStateOf(false)
  private var requestDosageFocus by mutableStateOf(false)
  private var clearDosageFocus by mutableStateOf(false)

  companion object {
    private const val KEY_DOSAGE_TEXT = "custom_drug_entry_dosage_text"
    private const val KEY_FREQUENCY_LABEL = "custom_drug_entry_frequency_label"
  }

  override fun defaultModel() = CustomDrugEntryModel.default(openAs, getString(R.string.custom_drug_entry_sheet_dosage_placeholder))

  override fun bindView(
      inflater: LayoutInflater,
      container: ViewGroup?
  ) = SheetCustomDrugEntryBinding.inflate(inflater, container, false)

  override fun uiRenderer() = CustomDrugEntryUiRenderer(this, getString(R.string.custom_drug_entry_sheet_dosage_placeholder))

  override fun createUpdate() = CustomDrugEntryUpdate()

  override fun createInit() = CustomDrugEntryInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<CustomDrugEntryViewEffect>) =
      effectHandlerFactory
          .create(viewEffectsConsumer = viewEffectsConsumer)
          .build()

  override fun viewEffectsHandler() = CustomDrugEntryViewEffectHandler(this)

  override fun events() = Observable
      .mergeArray(
          drugDosageChanges(),
          drugDosageFocusChanges(),
          composeUiEvents,
          hotEvents
      ).compose(ReportAnalyticsEvents())
      .cast<CustomDrugEntryEvent>()

  override fun onAttach(context: Context) {
    super.onAttach(context)

    context.injector<Injector>().inject(this)
  }

  private fun drugDosageChanges(): Observable<UiEvent> = dosageTextChanges
      .startWith(dosage.text)
      .map(::DosageEdited)

  private fun drugDosageFocusChanges(): Observable<UiEvent> = dosageFocusChanges
      .startWith(dosageHasFocus)
      .map(::DosageFocusChanged)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (savedInstanceState != null) {
      val savedDosage = savedInstanceState.getString(KEY_DOSAGE_TEXT).orEmpty()
      dosage = TextFieldValue(text = savedDosage, selection = TextRange(savedDosage.length))
      frequencyLabel = savedInstanceState.getString(KEY_FREQUENCY_LABEL)
    }

    setFragmentResultListener(SelectDrugFrequency) { _, result ->
      if (result is Succeeded)
        hotEvents.onNext(FrequencyEdited(SelectDrugFrequencyDialog.readDrugFrequency(result)))
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_DOSAGE_TEXT, dosage.text)
    outState.putString(KEY_FREQUENCY_LABEL, frequencyLabel)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          CustomDrugEntrySheetView(
              showProgress = showProgress,
              showCustomDrugEntryUi = showCustomDrugEntryUi,
              title = title,
              showRemoveButton = showRemoveButton,
              dosage = dosage,
              frequencyLabel = frequencyLabel ?: stringResource(R.string.custom_drug_entry_sheet_frequency_none),
              saveButtonText = stringResource(saveButtonTextRes),
              isSaveInProgress = isSaveInProgress,
              requestDosageFocus = requestDosageFocus,
              clearDosageFocus = clearDosageFocus,
              onDosageFocusRequestHandled = { requestDosageFocus = false },
              onDosageFocusClearHandled = { clearDosageFocus = false },
              onDosageChange = ::onDosageChanged,
              onDosageFocusChange = ::onDosageFocusChanged,
              onDosageImeDone = { composeUiEvents.onNext(ImeActionDoneClicked) },
              onFrequencyClick = { composeUiEvents.onNext(EditFrequencyClicked) },
              onRemoveClick = { composeUiEvents.onNext(RemoveDrugButtonClicked) },
              onSaveClick = { composeUiEvents.onNext(AddMedicineButtonClicked(screenKey.patientUuid)) }
          )
        }
      }
    }
  }

  private fun onDosageChanged(newDosage: TextFieldValue) {
    val hasTextChanged = newDosage.text != dosage.text
    dosage = newDosage
    if (hasTextChanged) {
      dosageTextChanges.onNext(newDosage.text)
    }
  }

  private fun onDosageFocusChanged(hasFocus: Boolean) {
    if (hasFocus != dosageHasFocus) {
      dosageHasFocus = hasFocus
      dosageFocusChanges.onNext(hasFocus)
    }
  }

  private fun setDosageText(text: String) {
    dosage = TextFieldValue(text = text, selection = TextRange.Zero)
    dosageTextChanges.onNext(text)
  }

  private fun setDosageCursor(position: Int) {
    dosage = dosage.copy(selection = TextRange(position.coerceIn(0, dosage.text.length)))
  }

  override fun showEditFrequencyDialog(frequency: DrugFrequency?) {
    router.pushExpectingResult(SelectDrugFrequency, SelectDrugFrequencyDialog.Key(frequency))
  }

  override fun setDrugFrequency(frequencyLabel: String) {
    this.frequencyLabel = frequencyLabel
  }

  override fun setSheetTitle(drugName: String?, dosage: String?, frequencyLabel: String) {
    val hasDrugFrequency = frequencyLabel != getString(R.string.custom_drug_entry_sheet_frequency_none)
    val frequency = if (hasDrugFrequency) frequencyLabel else null

    title = listOfNotNull(drugName, dosage, frequency).joinToString()
  }

  override fun showProgressBar() {
    showProgress = true
  }

  override fun hideCustomDrugEntryUi() {
    showCustomDrugEntryUi = false
  }

  override fun hideProgressBar() {
    showProgress = false
  }

  override fun showCustomDrugEntryUi() {
    showCustomDrugEntryUi = true
  }

  override fun showKeyboard() {
    requestDosageFocus = true
  }

  override fun clearFocusFromDosageEditText() {
    clearDosageFocus = true
  }

  override fun setCursorPosition(position: Int) {
    setDosageCursor(position)
  }

  override fun showSaveButtonProgressState() {
    isSaveInProgress = true
  }

  override fun closeSheetAndGoToEditMedicineScreen() {
    router.popUntil(PrescribedDrugsScreenKey(screenKey.patientUuid))
  }

  override fun hideKeyboard() {
    composeView.hideKeyboard()
  }

  override fun setDrugDosageText(dosage: String) {
    setDosageText(dosage)
  }

  override fun setDrugDosage(dosage: String?) {
    setDosageText(dosage.orEmpty())
  }

  override fun moveDrugDosageCursorToBeginning() {
    setDosageCursor(0)
  }

  override fun showRemoveButton() {
    showRemoveButton = true
  }

  override fun hideRemoveButton() {
    showRemoveButton = false
  }

  override fun setButtonTextAsSave() {
    saveButtonTextRes = R.string.custom_drug_entry_sheet_save_button_text
  }

  override fun setButtonTextAsAdd() {
    saveButtonTextRes = R.string.custom_drug_entry_sheet_add_button_text
  }

  @Parcelize
  data class Key(
      val openAs: OpenAs,
      val patientUuid: UUID,
      override val analyticsName: String = "Custom Drug Entry Sheet"
  ) : ScreenKey() {
    @IgnoredOnParcel
    override val type = ScreenType.Modal

    override fun instantiateFragment() = CustomDrugEntrySheet()
  }

  interface Injector {
    fun inject(target: CustomDrugEntrySheet)
  }

  @Parcelize
  object SelectDrugFrequency : Parcelable
}
