package org.simple.clinic.newentry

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
import androidx.core.os.BundleCompat
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.rxkotlin.ofType
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.activity.permissions.RequestPermissions
import org.simple.clinic.activity.permissions.RuntimePermissions
import org.simple.clinic.appconfig.Country
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.confirmremoveid.ConfirmRemoveIdSheet
import org.simple.clinic.databinding.ScreenManualPatientEntryBinding
import org.simple.clinic.di.injector
import org.simple.clinic.feature.Feature.SharedHealthRecord
import org.simple.clinic.feature.Features
import org.simple.clinic.medicalhistory.newentry.NewMedicalHistoryScreen
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.ScreenResultBus
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.newentry.compose.PatientEntryFieldLabels
import org.simple.clinic.newentry.compose.PatientEntryFormInput
import org.simple.clinic.newentry.compose.PatientEntryScreenView
import org.simple.clinic.newentry.compose.PatientEntryShrId
import org.simple.clinic.newentry.country.InputFields
import org.simple.clinic.newentry.form.AlternativeIdInputField
import org.simple.clinic.newentry.form.DistrictField
import org.simple.clinic.newentry.form.GenderField
import org.simple.clinic.newentry.form.LandlineOrMobileField
import org.simple.clinic.newentry.form.PatientNameField
import org.simple.clinic.newentry.form.StateField
import org.simple.clinic.newentry.form.StreetAddressField
import org.simple.clinic.newentry.form.VillageOrColonyField
import org.simple.clinic.newentry.form.ZoneField
import org.simple.clinic.patient.Gender
import org.simple.clinic.patient.Gender.Female
import org.simple.clinic.patient.Gender.Male
import org.simple.clinic.patient.Gender.Transgender
import org.simple.clinic.patient.Gender.Unknown
import org.simple.clinic.patient.OngoingNewPatientEntry
import org.simple.clinic.patient.ReminderConsent.Denied
import org.simple.clinic.patient.ReminderConsent.Granted
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.patient.businessid.Identifier.IdentifierType.BangladeshNationalId
import org.simple.clinic.patient.businessid.Identifier.IdentifierType.EthiopiaMedicalRecordNumber
import org.simple.clinic.patient.businessid.Identifier.IdentifierType.SriLankaNationalId
import org.simple.clinic.patient.businessid.Identifier.IdentifierType.SriLankaPersonalHealthNumber
import org.simple.clinic.patient.form.compose.PatientFormField
import org.simple.clinic.patient.form.compose.PatientFormFieldErrors
import org.simple.clinic.patient.form.compose.PatientFormFieldVisibility
import org.simple.clinic.patient.form.compose.PatientFormTextFields
import org.simple.clinic.patient.form.compose.formatDateOfBirthText
import org.simple.clinic.platform.crash.CrashReporter
import org.simple.clinic.registration.phone.PhoneNumberValidator
import org.simple.clinic.scanid.OpenedFrom
import org.simple.clinic.scanid.ScanSimpleIdScreen
import org.simple.clinic.scanid.ScanSimpleIdScreenKey
import org.simple.clinic.util.lightStatusBar
import org.simple.clinic.util.setFragmentResultListener
import org.simple.clinic.widgets.ageanddateofbirth.DateOfBirthAndAgeVisibility
import org.simple.clinic.widgets.ageanddateofbirth.DateOfBirthAndAgeVisibility.AGE_VISIBLE
import org.simple.clinic.widgets.ageanddateofbirth.DateOfBirthAndAgeVisibility.BOTH_VISIBLE
import org.simple.clinic.widgets.ageanddateofbirth.DateOfBirthAndAgeVisibility.DATE_OF_BIRTH_VISIBLE
import org.simple.clinic.widgets.ageanddateofbirth.UserInputAgeValidator
import org.simple.clinic.widgets.ageanddateofbirth.UserInputDateValidator
import org.simple.clinic.widgets.hideKeyboard
import java.util.Optional
import javax.inject.Inject

class PatientEntryScreen : BaseScreen<
    PatientEntryScreen.Key,
    ScreenManualPatientEntryBinding,
    PatientEntryModel,
    PatientEntryEvent,
    PatientEntryEffect,
    PatientEntryViewEffect>(),
    PatientEntryUi,
    PatientEntryUiActions {

  companion object {
    private const val KEY_FORM_INPUT = "org.simple.clinic.newentry.PatientEntryScreen.KEY_FORM_INPUT"
    private const val AGE_MAX_LENGTH = 3
    private const val DATE_OF_BIRTH_MAX_LENGTH = 10
  }

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var phoneNumberValidator: PhoneNumberValidator

  @Inject
  lateinit var dobValidator: UserInputDateValidator

  @Inject
  lateinit var ageValidator: UserInputAgeValidator

  @Inject
  lateinit var country: Country

  @Inject
  lateinit var effectHandlerFactory: PatientEntryEffectHandler.InjectionFactory

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var runtimePermissions: RuntimePermissions

  @Inject
  lateinit var screenResults: ScreenResultBus

  private val composeView
    get() = binding.composeView

  private val hotEvents = PublishSubject.create<PatientEntryEvent>()
  private val formChangeEvents = PublishSubject.create<PatientEntryEvent>()
  private val saveButtonClicks = PublishSubject.create<Unit>()
  private val stateImeDoneClicks = PublishSubject.create<Unit>()
  private val consentChanges = PublishSubject.create<Boolean>()
  private val addShrIdClicks = PublishSubject.create<Unit>()
  private val removeShrIdClicks = PublishSubject.create<Unit>()

  private var textFields by mutableStateOf(PatientFormTextFields())
  private var errors by mutableStateOf(PatientFormFieldErrors())
  private var inputFieldsVisibility by mutableStateOf(PatientFormFieldVisibility(zone = true))
  private var dateOfBirthAndAgeFieldsVisibility by mutableStateOf(BOTH_VISIBLE)
  private var labels by mutableStateOf(PatientEntryFieldLabels())
  private var selectedGender by mutableStateOf<Gender?>(null)
  private var showGenderError by mutableStateOf(false)
  private var identifier by mutableStateOf<String?>(null)
  private var shrId by mutableStateOf<PatientEntryShrId>(PatientEntryShrId.Hidden)
  private var villageSuggestions by mutableStateOf(emptyList<String>())
  private var isConsentGranted by mutableStateOf(true)
  private var consentLabel by mutableStateOf(R.string.patiententry_consent_whatsapp_sms_reminders)
  private var isSaving by mutableStateOf(true)
  private var scrollToFirstError by mutableStateOf(false)
  private var scrollToDateOfBirthAndAge by mutableStateOf(false)
  private var fieldToShowKeyboardFor by mutableStateOf<PatientFormField?>(null)

  private var isDateOfBirthFocused = false

  /**
   * We show the keyboard for the first empty text field when we prefill the text fields. However,
   * this should only be done the first time the prefill happens and not afterwards. This is used
   * to track the fact that we've already shown it.
   **/
  private var alreadyFocusedOnEmptyTextField: Boolean = false

  override fun defaultModel() = PatientEntryModel.DEFAULT.copy(
      isSharedHealthRecordEnabled = features.isEnabled(SharedHealthRecord)
  )

  override fun createInit() = PatientEntryInit()

  override fun createUpdate() = PatientEntryUpdate(phoneNumberValidator, dobValidator, ageValidator)

  override fun createEffectHandler(viewEffectsConsumer: Consumer<PatientEntryViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun uiRenderer() = PatientEntryUiRenderer(this)

  override fun viewEffectHandler() = PatientEntryViewEffectHandler(
      uiActions = this
  )

  override fun events() = Observable
      .mergeArray(formChanges(), saveClicks(), consentChanges(), shrIdClicks(), hotEvents)
      .compose(RequestPermissions(runtimePermissions, screenResults.streamResults().ofType()))
      .compose(ReportAnalyticsEvents())
      .cast<PatientEntryEvent>()

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenManualPatientEntryBinding.inflate(layoutInflater, container, false)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (savedInstanceState != null) {
      BundleCompat
          .getParcelable(savedInstanceState, KEY_FORM_INPUT, PatientEntryFormInput::class.java)
          ?.let(::restoreFormInput)
    }
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          PatientEntryScreenView(
              textFields = textFields,
              errors = errors,
              visibility = fieldVisibility(),
              labels = labels,
              gender = selectedGender,
              showGenderError = showGenderError,
              identifier = identifier,
              shrId = shrId,
              villageSuggestions = villageSuggestions,
              isConsentGranted = isConsentGranted,
              consentLabel = consentLabel,
              isSaving = isSaving,
              scrollToFirstError = scrollToFirstError,
              onScrollToFirstErrorHandled = { scrollToFirstError = false },
              scrollToDateOfBirthAndAge = scrollToDateOfBirthAndAge,
              onScrollToDateOfBirthAndAgeHandled = { scrollToDateOfBirthAndAge = false },
              fieldToShowKeyboardFor = fieldToShowKeyboardFor,
              onKeyboardShownForField = { fieldToShowKeyboardFor = null },
              onBackClick = { router.pop() },
              onSaveClick = { saveButtonClicks.onNext(Unit) },
              onFullNameChange = { newValue ->
                onTextFieldChange(textFields.fullName, newValue, ::FullNameChanged) { textFields = textFields.copy(fullName = it) }
              },
              onPhoneNumberChange = { newValue ->
                onTextFieldChange(textFields.phoneNumber, newValue, ::PhoneNumberChanged) { textFields = textFields.copy(phoneNumber = it) }
              },
              onAgeChange = { newValue ->
                onTextFieldChange(textFields.age, newValue, ::AgeChanged) { textFields = textFields.copy(age = it) }
              },
              onDateOfBirthChange = { newValue ->
                onTextFieldChange(textFields.dateOfBirth, newValue, ::DateOfBirthChanged) { textFields = textFields.copy(dateOfBirth = it) }
              },
              onDateOfBirthFocusChange = ::onDateOfBirthFocusChange,
              onAlternativeIdChange = { newValue ->
                val previousText = textFields.alternativeId.text
                textFields = textFields.copy(alternativeId = newValue)
                alternativeIdChanged(newValue.text, previousText = previousText)
              },
              onStreetAddressChange = { newValue ->
                onTextFieldChange(textFields.streetAddress, newValue, ::StreetAddressChanged) { textFields = textFields.copy(streetAddress = it) }
              },
              onColonyOrVillageChange = { newValue ->
                onTextFieldChange(textFields.colonyOrVillage, newValue, ::ColonyOrVillageChanged) { textFields = textFields.copy(colonyOrVillage = it) }
              },
              onZoneChange = { newValue ->
                onTextFieldChange(textFields.zone, newValue, ::ZoneChanged) { textFields = textFields.copy(zone = it) }
              },
              onDistrictChange = { newValue ->
                onTextFieldChange(textFields.district, newValue, ::DistrictChanged) { textFields = textFields.copy(district = it) }
              },
              onStateChange = { newValue ->
                onTextFieldChange(textFields.state, newValue, ::StateChanged) { textFields = textFields.copy(state = it) }
              },
              onStateImeDone = { stateImeDoneClicks.onNext(Unit) },
              onGenderChange = ::onGenderSelected,
              onConsentChange = { checked ->
                isConsentGranted = checked
                consentChanges.onNext(checked)
              },
              onAddShrIdClick = { addShrIdClicks.onNext(Unit) },
              onRemoveShrIdClick = { removeShrIdClicks.onNext(Unit) }
          )
        }
      }
    }

    setFragmentResultListener(ScanShrId, ConfirmRemoveShrId) { requestKey, result ->
      if (result !is Succeeded) return@setFragmentResultListener

      when (requestKey) {
        ScanShrId -> hotEvents.onNext(ShrIdAdded(ScanSimpleIdScreen.readIdentifier(result)))
        ConfirmRemoveShrId -> hotEvents.onNext(RemoveShrIdConfirmed)
      }
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putParcelable(KEY_FORM_INPUT, formInput())
  }

  private fun formInput() = PatientEntryFormInput(
      fullName = textFields.fullName.text,
      phoneNumber = textFields.phoneNumber.text,
      age = textFields.age.text,
      dateOfBirth = textFields.dateOfBirth.text,
      alternativeId = textFields.alternativeId.text,
      streetAddress = textFields.streetAddress.text,
      colonyOrVillage = textFields.colonyOrVillage.text,
      zone = textFields.zone.text,
      district = textFields.district.text,
      state = textFields.state.text,
      gender = selectedGender,
      isConsentGranted = isConsentGranted,
      errors = errors,
      showGenderError = showGenderError
  )

  private fun restoreFormInput(input: PatientEntryFormInput) {
    textFields = PatientFormTextFields(
        fullName = textFieldValue(input.fullName),
        phoneNumber = textFieldValue(input.phoneNumber),
        age = textFieldValue(input.age),
        dateOfBirth = textFieldValue(input.dateOfBirth),
        alternativeId = textFieldValue(input.alternativeId),
        streetAddress = textFieldValue(input.streetAddress),
        colonyOrVillage = textFieldValue(input.colonyOrVillage),
        zone = textFieldValue(input.zone),
        district = textFieldValue(input.district),
        state = textFieldValue(input.state)
    )
    selectedGender = input.gender
    isConsentGranted = input.isConsentGranted
    errors = input.errors
    showGenderError = input.showGenderError
  }

  private fun textFieldValue(text: String) = TextFieldValue(text = text, selection = TextRange(text.length))

  private fun onTextFieldChange(
      currentValue: TextFieldValue,
      newValue: TextFieldValue,
      event: (String) -> PatientEntryEvent,
      update: (TextFieldValue) -> Unit
  ) {
    update(newValue)

    if (newValue.text != currentValue.text) {
      formChangeEvents.onNext(event(newValue.text))
    }
  }

  private fun alternativeIdChanged(text: String, previousText: String?) {
    if (text == previousText) return

    val identifierType = country.alternativeIdentifierType ?: return
    formChangeEvents.onNext(AlternativeIdChanged(Identifier(text, identifierType)))
  }

  private fun onDateOfBirthFocusChange(hasFocus: Boolean) {
    if (hasFocus == isDateOfBirthFocused) return

    isDateOfBirthFocused = hasFocus
    formChangeEvents.onNext(DateOfBirthFocusChanged(hasFocus))
  }

  private fun onGenderSelected(gender: Gender) {
    if (gender == selectedGender) return

    selectedGender = gender
    formChangeEvents.onNext(GenderChanged(Optional.of(gender)))
  }

  private fun fieldVisibility(): PatientFormFieldVisibility {
    val dateOfBirthAndAgeVisibility = dateOfBirthAndAgeFieldsVisibility

    return inputFieldsVisibility.copy(
        age = dateOfBirthAndAgeVisibility == AGE_VISIBLE || dateOfBirthAndAgeVisibility == BOTH_VISIBLE,
        dateOfBirth = dateOfBirthAndAgeVisibility == DATE_OF_BIRTH_VISIBLE || dateOfBirthAndAgeVisibility == BOTH_VISIBLE,
        dateOfBirthAndAgeSeparator = dateOfBirthAndAgeVisibility == BOTH_VISIBLE
    )
  }

  private fun shrIdClicks(): Observable<PatientEntryEvent> {
    return Observable.merge(
        addShrIdClicks.map { AddShrIdButtonClicked() },
        removeShrIdClicks.map { RemoveShrIdClicked }
    )
  }

  override fun onResume() {
    super.onResume()
    lightStatusBar(enabled = true)
  }

  override fun onStop() {
    lightStatusBar(enabled = false)
    super.onStop()
  }

  override fun setupUi(inputFields: InputFields) {
    setConsentLabelText()

    showOrHideInputFields(inputFields)
    setInputFieldsHint(inputFields)
    showOrHideGenderRadioButtons(inputFields)
  }

  override fun setColonyOrVillagesAutoComplete(colonyOrVillageList: List<String>) {
    villageSuggestions = colonyOrVillageList
  }

  private fun showOrHideInputFields(inputFields: InputFields) {
    val receivedTypesOfInputFields = inputFields.fields.map { it::class.java }

    fun isVisible(clazz: Class<*>) = clazz in receivedTypesOfInputFields

    inputFieldsVisibility = inputFieldsVisibility.copy(
        fullName = isVisible(PatientNameField::class.java),
        phoneNumber = isVisible(LandlineOrMobileField::class.java),
        gender = isVisible(GenderField::class.java),
        alternativeId = isVisible(AlternativeIdInputField::class.java),
        streetAddress = isVisible(StreetAddressField::class.java),
        colonyOrVillage = isVisible(VillageOrColonyField::class.java),
        zone = isVisible(ZoneField::class.java),
        district = isVisible(DistrictField::class.java),
        state = isVisible(StateField::class.java)
    )
  }

  private fun setInputFieldsHint(inputFields: InputFields) {
    var labels = labels

    inputFields.fields.forEach {
      labels = when (it) {
        is PatientNameField -> labels.copy(fullName = it.labelResId)
        is LandlineOrMobileField -> labels.copy(phoneNumber = it.labelResId)
        is AlternativeIdInputField -> labels.copy(alternativeId = it.labelResId)
        is StreetAddressField -> labels.copy(streetAddress = it.labelResId)
        is VillageOrColonyField -> labels.copy(colonyOrVillage = it.labelResId)
        is ZoneField -> labels.copy(zone = it.labelResId)
        is DistrictField -> labels.copy(district = it.labelResId)
        is StateField -> labels.copy(state = it.labelResId)
        else -> labels
      }
    }

    this.labels = labels
  }

  private fun showOrHideGenderRadioButtons(inputFields: InputFields) {
    val genderField = inputFields.fields.find { it is GenderField } as GenderField

    inputFieldsVisibility = inputFieldsVisibility.copy(
        male = Male in genderField.allowedGenders,
        female = Female in genderField.allowedGenders,
        transgender = Transgender in genderField.allowedGenders
    )
  }

  private fun setConsentLabelText() {
    consentLabel = if (country.areWhatsAppRemindersSupported)
      R.string.patiententry_consent_whatsapp_sms_reminders
    else
      R.string.patiententry_consent_sms_reminders
  }

  private fun formChanges(): Observable<PatientEntryEvent> {
    return Observable
        .defer { Observable.fromIterable(currentFormEvents()) }
        .concatWith(formChangeEvents)
  }

  private fun currentFormEvents(): List<PatientEntryEvent> {
    val alternativeIdChanged = country.alternativeIdentifierType?.let { identifierType ->
      AlternativeIdChanged(Identifier(textFields.alternativeId.text, identifierType))
    }

    return listOfNotNull(
        FullNameChanged(textFields.fullName.text),
        PhoneNumberChanged(textFields.phoneNumber.text),
        DateOfBirthChanged(textFields.dateOfBirth.text),
        DateOfBirthFocusChanged(isDateOfBirthFocused),
        AgeChanged(textFields.age.text),
        ColonyOrVillageChanged(textFields.colonyOrVillage.text),
        DistrictChanged(textFields.district.text),
        StateChanged(textFields.state.text),
        GenderChanged(Optional.ofNullable(selectedGender)),
        alternativeIdChanged,
        ZoneChanged(textFields.zone.text),
        StreetAddressChanged(textFields.streetAddress.text)
    )
  }

  private fun saveClicks(): Observable<PatientEntryEvent> {
    val stateImeClicks = stateImeDoneClicks
        .map { SaveClicked }

    val saveButtonClicks = saveButtonClicks
        .map { SaveClicked }

    return saveButtonClicks
        .mergeWith(stateImeClicks)
        .cast()
  }

  private fun consentChanges(): Observable<PatientEntryEvent> = Observable
      .defer { consentChanges.startWith(isConsentGranted) }
      .map { checked -> if (checked) Granted else Denied }
      .map(::ReminderConsentChanged)

  override fun prefillFields(entry: OngoingNewPatientEntry) {
    prefillText(entry.personalDetails?.fullName, ::FullNameChanged) { textFields = textFields.copy(fullName = it) }
    prefillText(entry.phoneNumber?.number, ::PhoneNumberChanged) { textFields = textFields.copy(phoneNumber = it) }
    prefillText(
        text = entry.personalDetails?.dateOfBirth?.let(::formatDateOfBirthText)?.take(DATE_OF_BIRTH_MAX_LENGTH),
        event = ::DateOfBirthChanged
    ) { textFields = textFields.copy(dateOfBirth = it) }
    prefillText(entry.personalDetails?.age?.take(AGE_MAX_LENGTH), ::AgeChanged) { textFields = textFields.copy(age = it) }
    prefillText(entry.address?.colonyOrVillage, ::ColonyOrVillageChanged) { textFields = textFields.copy(colonyOrVillage = it) }
    prefillText(entry.address?.district, ::DistrictChanged) { textFields = textFields.copy(district = it) }
    prefillText(entry.address?.state, ::StateChanged) { textFields = textFields.copy(state = it) }
    entry.personalDetails?.gender?.let(this::prefillGender)
    entry.alternateId?.let(this::prefillAlternateId)

    showKeyboardForFirstEmptyTextField()
  }

  private fun prefillText(
      text: String?,
      event: (String) -> PatientEntryEvent,
      update: (TextFieldValue) -> Unit
  ) {
    val value = text.orEmpty()

    update(textFieldValue(value))
    formChangeEvents.onNext(event(value))
  }

  private fun showKeyboardForFirstEmptyTextField() {
    if (!alreadyFocusedOnEmptyTextField) {
      val ageOrDateOfBirthField = if (fieldVisibility().age) {
        PatientFormField.Age to textFields.age
      } else {
        PatientFormField.DateOfBirth to textFields.dateOfBirth
      }
      val allTextInputFields = listOf(
          PatientFormField.FullName to textFields.fullName,
          ageOrDateOfBirthField,
          PatientFormField.PhoneNumber to textFields.phoneNumber,
          PatientFormField.ColonyOrVillage to textFields.colonyOrVillage,
          PatientFormField.District to textFields.district,
          PatientFormField.State to textFields.state
      )

      fieldToShowKeyboardFor = allTextInputFields.firstOrNull { (_, value) -> value.text.isBlank() }?.first
      alreadyFocusedOnEmptyTextField = true
    }
  }

  private fun prefillAlternateId(alternateId: Identifier) {
    when (alternateId.type) {
      BangladeshNationalId,
      SriLankaNationalId,
      SriLankaPersonalHealthNumber,
      EthiopiaMedicalRecordNumber -> setAlternateIdTextField(alternateId)

      else -> throw IllegalArgumentException("Unknown alternate id: $alternateId")
    }
  }

  private fun setAlternateIdTextField(alternateId: Identifier) {
    val text = alternateId.displayValue()

    textFields = textFields.copy(alternativeId = textFieldValue(text))
    alternativeIdChanged(text, previousText = null)
  }

  private fun prefillGender(gender: Gender) {
    when (gender) {
      Male, Female, Transgender -> onGenderSelected(gender)
      is Unknown -> {
        CrashReporter.report(IllegalStateException("Heads-up: unknown gender ${gender.actualValue} found in ${PatientEntryScreen::class.java.name}"))
      }
    }
  }

  override fun openMedicalHistoryEntryScreen() {
    composeView.hideKeyboard()
    router.push(NewMedicalHistoryScreen.Key())
  }

  override fun setDateOfBirthAndAgeVisibility(visibility: DateOfBirthAndAgeVisibility) {
    dateOfBirthAndAgeFieldsVisibility = visibility
  }

  override fun setShowDatePatternInDateOfBirthLabel(showPattern: Boolean) {
    val labelRes = when (showPattern) {
      true -> R.string.patiententry_date_of_birth_focused
      false -> R.string.patiententry_date_of_birth_unfocused
    }
    labels = labels.copy(dateOfBirth = labelRes)
  }

  override fun showEmptyFullNameError(show: Boolean) {
    errors = errors.copy(fullName = if (show) getString(R.string.patiententry_error_empty_fullname) else null)
  }

  override fun showLengthTooShortPhoneNumberError(show: Boolean, requiredNumberLength: Int) {
    errors = errors.copy(
        phoneNumber = if (show) getString(R.string.patiententry_error_phonenumber_length_less, requiredNumberLength.toString()) else null
    )
  }

  override fun showMissingGenderError(show: Boolean) {
    showGenderError = show
  }

  override fun showEmptyColonyOrVillageError(show: Boolean) {
    errors = errors.copy(colonyOrVillage = if (show) getString(R.string.patiententry_error_empty_colony_or_village) else null)
  }

  override fun showEmptyDistrictError(show: Boolean) {
    errors = errors.copy(district = if (show) getString(R.string.patiententry_error_empty_district) else null)
  }

  override fun showEmptyStateError(show: Boolean) {
    errors = errors.copy(state = if (show) getString(R.string.patiententry_error_state_empty) else null)
  }

  override fun showEmptyDateOfBirthAndAgeError(show: Boolean) {
    errors = errors.copy(age = if (show) getString(R.string.patiententry_error_both_dateofbirth_and_age_empty) else null)
  }

  override fun showInvalidDateOfBirthError(show: Boolean) {
    errors = errors.copy(dateOfBirth = if (show) getString(R.string.patiententry_error_invalid_dateofbirth) else null)
  }

  override fun showDateOfBirthIsInFutureError(show: Boolean) {
    errors = errors.copy(dateOfBirth = if (show) getString(R.string.patiententry_error_dateofbirth_is_in_future) else null)
  }

  override fun showAgeExceedsMaxLimitError(show: Boolean) {
    errors = errors.copy(age = if (show) getString(R.string.patiententry_age_exceeds_max_limit_error) else null)
  }

  override fun showDOBExceedsMaxLimitError(show: Boolean) {
    errors = errors.copy(dateOfBirth = if (show) getString(R.string.patiententry_age_exceeds_max_limit_error) else null)
  }

  override fun showAgeExceedsMinLimitError(show: Boolean) {
    errors = errors.copy(age = if (show) getString(R.string.patiententry_age_exceeds_min_limit_error) else null)
  }

  override fun showDOBExceedsMinLimitError(show: Boolean) {
    errors = errors.copy(dateOfBirth = if (show) getString(R.string.patiententry_age_exceeds_min_limit_error) else null)
  }

  override fun scrollToFirstFieldWithError() {
    scrollToFirstError = true
  }

  override fun scrollFormOnGenderSelection() {
    scrollToDateOfBirthAndAge = true
  }

  override fun showIdentifierSection(identifier: Identifier) {
    this.identifier = identifier.displayValue()
  }

  override fun hideIdentifierSection() {
    identifier = null
  }

  override fun displayShrId(shrId: Identifier) {
    this.shrId = PatientEntryShrId.Displayed(shrId.displayValue())
  }

  override fun showAddShrIdButton() {
    shrId = PatientEntryShrId.AddButton
  }

  override fun hideShrId() {
    shrId = PatientEntryShrId.Hidden
  }

  override fun openScanShrIdScreen() {
    router.pushExpectingResult(ScanShrId, ScanSimpleIdScreenKey(OpenedFrom.PatientEntryScreen.ToAddShrId))
  }

  override fun showConfirmRemoveShrIdSheet() {
    router.pushExpectingResult(ConfirmRemoveShrId, ConfirmRemoveIdSheet.Key())
  }

  override fun nextButtonShowInProgress() {
    isSaving = true
  }

  override fun enableNextButton() {
    isSaving = false
  }

  interface Injector {
    fun inject(target: PatientEntryScreen)
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Create Patient Entry"
  ) : ScreenKey() {

    override fun instantiateFragment() = PatientEntryScreen()
  }

  @Parcelize
  object ScanShrId : Parcelable

  @Parcelize
  object ConfirmRemoveShrId : Parcelable
}
