package org.simple.clinic.editpatient

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.os.BundleCompat
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.input.TextFieldValue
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
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.confirmremoveid.ConfirmRemoveIdSheet
import org.simple.clinic.databinding.ScreenEditPatientBinding
import org.simple.clinic.di.injector
import org.simple.clinic.editpatient.EditPatientValidationError.AgeExceedsMaxLimit
import org.simple.clinic.editpatient.EditPatientValidationError.AgeExceedsMinLimit
import org.simple.clinic.editpatient.EditPatientValidationError.BothDateOfBirthAndAgeAdsent
import org.simple.clinic.editpatient.EditPatientValidationError.ColonyOrVillageEmpty
import org.simple.clinic.editpatient.EditPatientValidationError.DateOfBirthExceedsMaxLimit
import org.simple.clinic.editpatient.EditPatientValidationError.DateOfBirthExceedsMinLimit
import org.simple.clinic.editpatient.EditPatientValidationError.DateOfBirthInFuture
import org.simple.clinic.editpatient.EditPatientValidationError.DateOfBirthParseError
import org.simple.clinic.editpatient.EditPatientValidationError.DistrictEmpty
import org.simple.clinic.editpatient.EditPatientValidationError.FullNameEmpty
import org.simple.clinic.editpatient.EditPatientValidationError.PhoneNumberEmpty
import org.simple.clinic.editpatient.EditPatientValidationError.PhoneNumberLengthTooShort
import org.simple.clinic.editpatient.EditPatientValidationError.StateEmpty
import org.simple.clinic.editpatient.compose.EditPatientBpPassport
import org.simple.clinic.editpatient.compose.EditPatientFieldLabels
import org.simple.clinic.editpatient.compose.EditPatientScreenView
import org.simple.clinic.editpatient.compose.EditPatientShrId
import org.simple.clinic.editpatient.deletepatient.DeletePatientScreen
import org.simple.clinic.feature.Feature.SharedHealthRecord
import org.simple.clinic.feature.Features
import org.simple.clinic.navigation.v2.HandlesBack
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.ScreenResultBus
import org.simple.clinic.navigation.v2.Succeeded
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.newentry.country.InputFields
import org.simple.clinic.newentry.form.AgeField
import org.simple.clinic.newentry.form.AlternativeIdInputField
import org.simple.clinic.newentry.form.DateOfBirthField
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
import org.simple.clinic.patient.Patient
import org.simple.clinic.patient.PatientAddress
import org.simple.clinic.patient.PatientPhoneNumber
import org.simple.clinic.patient.businessid.BusinessId
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.patient.form.compose.PatientFormFieldErrors
import org.simple.clinic.patient.form.compose.PatientFormFieldVisibility
import org.simple.clinic.patient.form.compose.PatientFormTextFields
import org.simple.clinic.patient.form.compose.formatDateOfBirthText
import org.simple.clinic.patient.form.compose.withText
import org.simple.clinic.platform.crash.CrashReporter
import org.simple.clinic.registration.phone.PhoneNumberValidator
import org.simple.clinic.scanid.OpenedFrom
import org.simple.clinic.scanid.ScanSimpleIdScreen
import org.simple.clinic.scanid.ScanSimpleIdScreenKey
import org.simple.clinic.util.UserClock
import org.simple.clinic.util.exhaustive
import org.simple.clinic.util.lightStatusBar
import org.simple.clinic.util.setFragmentResultListener
import org.simple.clinic.widgets.UiEvent
import org.simple.clinic.widgets.ageanddateofbirth.DateOfBirthAndAgeVisibility
import org.simple.clinic.widgets.ageanddateofbirth.DateOfBirthAndAgeVisibility.AGE_VISIBLE
import org.simple.clinic.widgets.ageanddateofbirth.DateOfBirthAndAgeVisibility.BOTH_VISIBLE
import org.simple.clinic.widgets.ageanddateofbirth.DateOfBirthAndAgeVisibility.DATE_OF_BIRTH_VISIBLE
import org.simple.clinic.widgets.ageanddateofbirth.UserInputAgeValidator
import org.simple.clinic.widgets.ageanddateofbirth.UserInputDateValidator
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

class EditPatientScreen : BaseScreen<
    EditPatientScreen.Key,
    ScreenEditPatientBinding,
    EditPatientModel,
    EditPatientEvent,
    EditPatientEffect,
    EditPatientViewEffect>(), EditPatientUi, HandlesBack {

  companion object {
    private const val KEY_FIELD_ERRORS = "org.simple.clinic.editpatient.EditPatientScreen.KEY_FIELD_ERRORS"
  }

  @Inject
  lateinit var router: Router

  @Inject
  @Named("date_for_user_input")
  lateinit var dateOfBirthFormat: DateTimeFormatter

  @Inject
  lateinit var numberValidator: PhoneNumberValidator

  @Inject
  lateinit var dateOfBirthValidator: UserInputDateValidator

  @Inject
  lateinit var ageValidator: UserInputAgeValidator

  @Inject
  lateinit var effectHandlerFactory: EditPatientEffectHandler.Factory

  @Inject
  lateinit var features: Features

  @Inject
  lateinit var userClock: UserClock

  @Inject
  lateinit var runtimePermissions: RuntimePermissions

  @Inject
  lateinit var screenResults: ScreenResultBus

  private val composeView
    get() = binding.composeView

  private val hardwareBackPressEvents = PublishSubject.create<BackClicked>()
  private val hotEvents = PublishSubject.create<UiEvent>()
  private val saveClicks = PublishSubject.create<Unit>()
  private val backButtonClicks = PublishSubject.create<Unit>()
  private val addBpPassportClicks = PublishSubject.create<Unit>()
  private val addShrIdClicks = PublishSubject.create<Unit>()
  private val removeShrIdClicks = PublishSubject.create<Unit>()
  private val dateOfBirthFocusChanges = PublishSubject.create<Boolean>()

  private var textFields by mutableStateOf(PatientFormTextFields())
  private var errors by mutableStateOf(PatientFormFieldErrors())
  private var inputFieldsVisibility by mutableStateOf(PatientFormFieldVisibility())
  private var dateOfBirthAndAgeFieldsVisibility by mutableStateOf(BOTH_VISIBLE)
  private var labels by mutableStateOf(EditPatientFieldLabels())
  private var selectedGender by mutableStateOf<Gender?>(null)
  private var bpPassports by mutableStateOf(emptyList<EditPatientBpPassport>())
  private var shrId by mutableStateOf<EditPatientShrId>(EditPatientShrId.Hidden)
  private var villageSuggestions by mutableStateOf(emptyList<String>())
  private var isSaving by mutableStateOf(true)
  private var scrollToFirstError by mutableStateOf(false)

  override fun defaultModel() = EditPatientModel.from(
      patient = screenKey.patient,
      address = screenKey.address,
      phoneNumber = screenKey.phoneNumber,
      dateOfBirthFormatter = dateOfBirthFormat,
      bangladeshNationalId = screenKey.bangladeshNationalId,
      saveButtonState = EditPatientState.NOT_SAVING_PATIENT,
      isSharedHealthRecordEnabled = features.isEnabled(SharedHealthRecord),
  )

  override fun createInit() = EditPatientInit(
      patient = screenKey.patient
  )

  override fun createUpdate() = EditPatientUpdate(numberValidator, dateOfBirthValidator, ageValidator)

  override fun createEffectHandler(viewEffectsConsumer: Consumer<EditPatientViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun uiRenderer() = EditPatientViewRenderer(this)

  override fun viewEffectHandler() = EditPatientViewEffectHandler(this)

  override fun events() = Observable.mergeArray(
      saveClicks(),
      dateOfBirthFocusChanges(),
      backClicks(),
      addBpPassportClicks(),
      addShrIdClicks(),
      removeShrIdClicks(),
      hotEvents
  )
      .compose(RequestPermissions(runtimePermissions, screenResults.streamResults().ofType()))
      .compose(ReportAnalyticsEvents())
      .cast<EditPatientEvent>()

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenEditPatientBinding.inflate(layoutInflater, container, false)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onResume() {
    super.onResume()
    lightStatusBar(enabled = true)
  }

  override fun onStop() {
    lightStatusBar(enabled = false)
    super.onStop()
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    handleScanIdentifierResult()

    if (savedInstanceState != null) {
      BundleCompat
          .getParcelable(savedInstanceState, KEY_FIELD_ERRORS, PatientFormFieldErrors::class.java)
          ?.let { errors = it }
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putParcelable(KEY_FIELD_ERRORS, errors)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          EditPatientScreenView(
              textFields = textFields,
              errors = errors,
              visibility = fieldVisibility(),
              labels = labels,
              gender = selectedGender,
              bpPassports = bpPassports,
              shrId = shrId,
              villageSuggestions = villageSuggestions,
              isSaving = isSaving,
              scrollToFirstError = scrollToFirstError,
              onScrollToFirstErrorHandled = { scrollToFirstError = false },
              onBackClick = { backButtonClicks.onNext(Unit) },
              onSaveClick = { saveClicks.onNext(Unit) },
              onDeleteClick = { router.push(DeletePatientScreen.Key(screenKey.patient.uuid)) },
              onFullNameChange = { newValue ->
                onTextFieldChange(textFields.fullName, newValue, ::NameChanged) { textFields = textFields.copy(fullName = it) }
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
              onDateOfBirthFocusChange = dateOfBirthFocusChanges::onNext,
              onAlternativeIdChange = { newValue ->
                onTextFieldChange(textFields.alternativeId, newValue, ::AlternativeIdChanged) { textFields = textFields.copy(alternativeId = it) }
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
              onGenderChange = { hotEvents.onNext(GenderChanged(it)) },
              onAddBpPassportClick = { addBpPassportClicks.onNext(Unit) },
              onAddShrIdClick = { addShrIdClicks.onNext(Unit) },
              onRemoveShrIdClick = { removeShrIdClicks.onNext(Unit) }
          )
        }
      }
    }
  }

  private fun onTextFieldChange(
      currentValue: TextFieldValue,
      newValue: TextFieldValue,
      event: (String) -> UiEvent,
      update: (TextFieldValue) -> Unit
  ) {
    update(newValue)

    if (newValue.text != currentValue.text) {
      hotEvents.onNext(event(newValue.text))
    }
  }

  private fun fieldVisibility(): PatientFormFieldVisibility {
    val visibility = inputFieldsVisibility
    val dateOfBirthAndAgeVisibility = dateOfBirthAndAgeFieldsVisibility

    return visibility.copy(
        age = visibility.age && (dateOfBirthAndAgeVisibility == AGE_VISIBLE || dateOfBirthAndAgeVisibility == BOTH_VISIBLE),
        dateOfBirth = visibility.dateOfBirth && (dateOfBirthAndAgeVisibility == DATE_OF_BIRTH_VISIBLE || dateOfBirthAndAgeVisibility == BOTH_VISIBLE),
        dateOfBirthAndAgeSeparator = dateOfBirthAndAgeVisibility == BOTH_VISIBLE
    )
  }

  private fun handleScanIdentifierResult() {
    setFragmentResultListener(ScanBpPassport, ScanShrId, ConfirmRemoveShrId) { requestKey, result ->
      if (result !is Succeeded) return@setFragmentResultListener

      when (requestKey) {
        ScanBpPassport -> {
          val scannedBpPassport = ScanSimpleIdScreen.readIdentifier(result)
          hotEvents.onNext(BpPassportAdded(listOf(scannedBpPassport)))
        }

        ScanShrId -> {
          val scannedShrId = ScanSimpleIdScreen.readIdentifier(result)
          hotEvents.onNext(ShrIdAdded(scannedShrId))
        }

        ConfirmRemoveShrId -> hotEvents.onNext(RemoveShrIdConfirmed)
      }
    }
  }

  override fun setupUi(inputFields: InputFields) {
    showOrHideInputFields(inputFields)
    setInputFieldsHint(inputFields)
    showOrHideGenderRadioButtons(inputFields)
  }

  override fun setColonyOrVillagesAutoComplete(colonyOrVillageList: List<String>) {
    villageSuggestions = colonyOrVillageList
  }

  override fun openSimpleScanIdScreen(openedFrom: OpenedFrom, patientUuidBeingEdited: UUID?) {
    val requestType = when (openedFrom) {
      is OpenedFrom.EditPatientScreen.ToAddBpPassport -> ScanBpPassport
      is OpenedFrom.EditPatientScreen.ToAddShrId -> ScanShrId
      else -> throw IllegalArgumentException("Unknown opened from: $openedFrom")
    }

    router.pushExpectingResult(requestType, ScanSimpleIdScreenKey(openedFrom, patientUuidBeingEdited))
  }

  override fun showConfirmRemoveShrIdSheet() {
    router.pushExpectingResult(ConfirmRemoveShrId, ConfirmRemoveIdSheet.Key())
  }

  override fun displayShrId(shrId: Identifier, isHighlighted: Boolean) {
    this.shrId = EditPatientShrId.Displayed(
        label = shrId.displayType(resources),
        identifier = shrId.displayValue(),
        isHighlighted = isHighlighted
    )
  }

  override fun showAddShrIdButton() {
    shrId = EditPatientShrId.AddButton
  }

  override fun hideShrId() {
    shrId = EditPatientShrId.Hidden
  }

  private fun showOrHideInputFields(inputFields: InputFields) {
    val receivedTypesOfInputFields = inputFields.fields.map { it::class.java }

    fun isVisible(clazz: Class<*>) = clazz in receivedTypesOfInputFields

    val visibility = fieldVisibility()

    inputFieldsVisibility = inputFieldsVisibility.copy(
        fullName = isVisible(PatientNameField::class.java),
        age = if (visibility.age) isVisible(AgeField::class.java) else inputFieldsVisibility.age,
        dateOfBirth = if (visibility.dateOfBirth) isVisible(DateOfBirthField::class.java) else inputFieldsVisibility.dateOfBirth,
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

  private fun saveClicks(): Observable<EditPatientEvent> {
    return saveClicks.map { SaveClicked }
  }

  private fun backClicks(): Observable<EditPatientEvent> {
    val backButtonClicks = backButtonClicks
        .map { BackClicked }

    return backButtonClicks
        .mergeWith(hardwareBackPressEvents)
        .cast()
  }

  private fun addShrIdClicks(): Observable<EditPatientEvent> {
    return addShrIdClicks.map { AddShrIdButtonClicked() }
  }

  private fun removeShrIdClicks(): Observable<EditPatientEvent> {
    return removeShrIdClicks.map { RemoveShrIdClicked }
  }

  private fun addBpPassportClicks(): Observable<EditPatientEvent> {
    return addBpPassportClicks.map { AddBpPassportButtonClicked() }
  }

  private fun dateOfBirthFocusChanges(): Observable<EditPatientEvent> = Observable
      .defer { dateOfBirthFocusChanges.startWith(false) }
      .distinctUntilChanged()
      .map(::DateOfBirthFocusChanged)

  override fun displayBpPassports(bpPassports: List<BPPassportListItem>) {
    this.bpPassports = bpPassports.map { identifier ->
      EditPatientBpPassport(
          identifier = identifier.identifierValue,
          isHighlighted = identifier.isHighlighted
      )
    }
  }

  override fun setPatientName(name: String) {
    textFields = textFields.copy(fullName = textFields.fullName.withText(name))
  }

  override fun setPatientPhoneNumber(number: String) {
    textFields = textFields.copy(phoneNumber = textFields.phoneNumber.withText(number))
  }

  override fun setColonyOrVillage(colonyOrVillage: String) {
    textFields = textFields.copy(colonyOrVillage = textFields.colonyOrVillage.withText(colonyOrVillage))
  }

  override fun setDistrict(district: String) {
    textFields = textFields.copy(district = textFields.district.withText(district))
  }

  override fun setState(state: String) {
    textFields = textFields.copy(state = textFields.state.withText(state))
  }

  override fun setStreetAddress(streetAddress: String?) {
    textFields = textFields.copy(streetAddress = textFields.streetAddress.withText(streetAddress.orEmpty()))
  }

  override fun setZone(zone: String?) {
    textFields = textFields.copy(zone = textFields.zone.withText(zone.orEmpty()))
  }

  override fun setGender(gender: Gender) {
    selectedGender = when (gender) {
      Male, Female, Transgender -> gender
      is Unknown -> {
        CrashReporter.report(IllegalStateException("Heads-up: unknown gender ${gender.actualValue} found in ${EditPatientScreen::class.java.name}"))
        null
      }
    }
  }

  override fun setPatientAge(age: String) {
    textFields = textFields.copy(age = textFields.age.withText(age))
  }

  override fun setPatientDateOfBirth(dateOfBirth: String) {
    textFields = textFields.copy(dateOfBirth = textFields.dateOfBirth.withText(formatDateOfBirthText(dateOfBirth)))
  }

  override fun showValidationErrors(errors: Set<EditPatientValidationError>) {
    errors.forEach {
      when (it) {
        FullNameEmpty -> showEmptyFullNameError(true)
        PhoneNumberEmpty -> showPhoneNumberEmptyError()
        is PhoneNumberLengthTooShort -> showLengthTooShortPhoneNumberError(it.minimumAllowedNumberLength)
        ColonyOrVillageEmpty -> showEmptyColonyOrVillageError(true)
        DistrictEmpty -> showEmptyDistrictError(true)
        StateEmpty -> showEmptyStateError(true)
        BothDateOfBirthAndAgeAdsent -> showAgeEmptyError(true)
        DateOfBirthParseError -> showInvalidaDateOfBithError()
        DateOfBirthInFuture -> showDateOfBirthIsInFutureError()
        AgeExceedsMaxLimit -> showAgeExceedsMaxLimitError()
        DateOfBirthExceedsMaxLimit -> showDateOfBirthExceedsMaxLimitError()
        AgeExceedsMinLimit -> showAgeExceedsMinLimitError()
        DateOfBirthExceedsMinLimit -> showDateOfBirthExceedsMinLimitError()
      }.exhaustive()
    }
  }

  override fun hideValidationErrors(errors: Set<EditPatientValidationError>) {
    errors.forEach {
      when (it) {
        FullNameEmpty -> {
          showEmptyFullNameError(false)
        }

        PhoneNumberEmpty,
        is PhoneNumberLengthTooShort -> {
          hidePhoneNumberError()
        }

        ColonyOrVillageEmpty -> {
          showEmptyColonyOrVillageError(false)
        }

        DistrictEmpty -> {
          showEmptyDistrictError(false)
        }

        StateEmpty -> {
          showEmptyStateError(false)
        }

        BothDateOfBirthAndAgeAdsent,
        AgeExceedsMaxLimit,
        AgeExceedsMinLimit -> {
          showAgeEmptyError(false)
        }

        DateOfBirthParseError,
        DateOfBirthInFuture,
        DateOfBirthExceedsMaxLimit,
        DateOfBirthExceedsMinLimit -> {
          hideDateOfBirthError()
        }
      }.exhaustive()
    }
  }

  private fun showEmptyColonyOrVillageError(showError: Boolean) {
    errors = errors.copy(
        colonyOrVillage = when {
          showError -> resources.getString(R.string.patientedit_error_empty_colony_or_village)
          else -> null
        }
    )
  }

  private fun showEmptyDistrictError(show: Boolean) {
    errors = errors.copy(
        district = when {
          show -> resources.getString(R.string.patientedit_error_empty_district)
          else -> null
        }
    )
  }

  private fun showEmptyStateError(show: Boolean) {
    errors = errors.copy(
        state = when {
          show -> resources.getString(R.string.patientedit_error_state_empty)
          else -> null
        }
    )
  }

  private fun showEmptyFullNameError(show: Boolean) {
    errors = errors.copy(
        fullName = when {
          show -> resources.getString(R.string.patientedit_error_empty_fullname)
          else -> null
        }
    )
  }

  private fun showAgeEmptyError(show: Boolean) {
    errors = errors.copy(
        age = when {
          show -> resources.getString(R.string.patientedit_error_both_dateofbirth_and_age_empty)
          else -> null
        }
    )
  }

  private fun showPhoneNumberEmptyError() {
    errors = errors.copy(phoneNumber = getString(R.string.patientedit_error_phonenumber_blank))
  }

  private fun showLengthTooShortPhoneNumberError(requiredNumberLength: Int) {
    errors = errors.copy(phoneNumber = getString(R.string.patientedit_error_phonenumber_length_less, requiredNumberLength.toString()))
  }

  private fun showInvalidaDateOfBithError() {
    errors = errors.copy(dateOfBirth = getString(R.string.patientedit_error_invalid_dateofbirth))
  }

  private fun showDateOfBirthIsInFutureError() {
    errors = errors.copy(dateOfBirth = getString(R.string.patientedit_error_dateofbirth_is_in_future))
  }

  private fun showAgeExceedsMaxLimitError() {
    errors = errors.copy(age = resources.getString(R.string.patiententry_age_exceeds_max_limit_error))
  }

  private fun showDateOfBirthExceedsMaxLimitError() {
    errors = errors.copy(dateOfBirth = resources.getString(R.string.patiententry_age_exceeds_max_limit_error))
  }

  private fun showAgeExceedsMinLimitError() {
    errors = errors.copy(age = resources.getString(R.string.patiententry_age_exceeds_min_limit_error))
  }

  private fun showDateOfBirthExceedsMinLimitError() {
    errors = errors.copy(dateOfBirth = resources.getString(R.string.patiententry_age_exceeds_min_limit_error))
  }

  private fun hideDateOfBirthError() {
    errors = errors.copy(dateOfBirth = null)
  }

  private fun hidePhoneNumberError() {
    errors = errors.copy(phoneNumber = null)
  }

  override fun scrollToFirstFieldWithError() {
    scrollToFirstError = true
  }

  override fun goBack() {
    router.pop()
  }

  override fun showDatePatternInDateOfBirthLabel() {
    labels = labels.copy(dateOfBirth = R.string.patientedit_date_of_birth_focused)
  }

  override fun hideDatePatternInDateOfBirthLabel() {
    labels = labels.copy(dateOfBirth = R.string.patientedit_date_of_birth_unfocused)
  }

  override fun setDateOfBirthAndAgeVisibility(visibility: DateOfBirthAndAgeVisibility) {
    dateOfBirthAndAgeFieldsVisibility = visibility
  }

  override fun showDiscardChangesAlert() {
    ConfirmDiscardChangesDialog.show(childFragmentManager)
  }

  override fun showProgress() {
    isSaving = true
  }

  override fun hideProgress() {
    isSaving = false
  }

  override fun setAlternateIdTextField(alternateId: String) {
    textFields = textFields.copy(alternativeId = textFields.alternativeId.withText(alternateId))
  }

  override fun onBackPressed(): Boolean {
    hardwareBackPressEvents.onNext(BackClicked)
    return true
  }

  interface Injector {
    fun inject(target: EditPatientScreen)
  }

  @Parcelize
  data class Key(
      val patient: Patient,
      val address: PatientAddress,
      val phoneNumber: PatientPhoneNumber?,
      val bangladeshNationalId: BusinessId?,
      override val analyticsName: String = "Edit Patient"
  ) : ScreenKey() {

    override fun instantiateFragment() = EditPatientScreen()
  }

  @Parcelize
  object ScanBpPassport : Parcelable

  @Parcelize
  object ScanShrId : Parcelable

  @Parcelize
  object ConfirmRemoveShrId : Parcelable
}
