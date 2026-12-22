package org.simple.clinic.registration.phone

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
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
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.appconfig.Country
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenRegistrationPhoneBinding
import org.simple.clinic.deniedaccess.AccessDeniedScreenKey
import org.simple.clinic.di.injector
import org.simple.clinic.login.pin.LoginPinScreenKey
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.registration.name.RegistrationNameScreenKey
import org.simple.clinic.registration.phone.compose.RegistrationPhoneScreenView
import org.simple.clinic.registration.phone.loggedout.LoggedOutOfDeviceDialog
import org.simple.clinic.user.OngoingRegistrationEntry
import org.simple.clinic.uuid.UuidGenerator
import javax.inject.Inject

class RegistrationPhoneScreen :
    BaseScreen<
        RegistrationPhoneScreenKey,
        ScreenRegistrationPhoneBinding,
        RegistrationPhoneModel,
        RegistrationPhoneEvent,
        RegistrationPhoneEffect,
        RegistrationPhoneViewEffect>(),
    RegistrationPhoneUi,
    RegistrationPhoneUiActions {

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var activity: AppCompatActivity

  @Inject
  lateinit var country: Country

  @Inject
  lateinit var effectHandlerFactory: RegistrationPhoneEffectHandler.Factory

  private val composeView
    get() = binding.composeView

  private val phoneNumberTextChanges = PublishSubject.create<String>()
  private val doneClicks = PublishSubject.create<RegistrationPhoneDoneClicked>()

  private var phoneNumber by mutableStateOf(TextFieldValue(""))
  private var errorMessage by mutableStateOf<String?>(null)
  private var showProgress by mutableStateOf(false)
  private var showNextButton by mutableStateOf(true)

  @Inject
  lateinit var uuidGenerator: UuidGenerator

  override fun defaultModel() = RegistrationPhoneModel.create(OngoingRegistrationEntry(uuid = uuidGenerator.v4()))

  override fun uiRenderer() = RegistrationPhoneUiRenderer(this)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenRegistrationPhoneBinding.inflate(layoutInflater, container, false)

  override fun events() = Observable
      .merge(
          phoneNumberTextChanges(),
          doneClicks
      )
      .compose(ReportAnalyticsEvents())
      .cast<RegistrationPhoneEvent>()

  override fun createUpdate() = RegistrationPhoneUpdate()

  override fun createInit() = RegistrationPhoneInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<RegistrationPhoneViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer = viewEffectsConsumer)
      .build()

  override fun viewEffectHandler() = RegistrationPhoneViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  companion object {
    private const val KEY_PHONE_NUMBER = "registration_phone_number"
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (savedInstanceState != null) {
      val savedText = savedInstanceState.getString(KEY_PHONE_NUMBER).orEmpty()
      phoneNumber = TextFieldValue(text = savedText, selection = TextRange(savedText.length))
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_PHONE_NUMBER, phoneNumber.text)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    val isdCode = getString(R.string.registrationphone_country_code, country.isdCode)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          RegistrationPhoneScreenView(
              isdCode = isdCode,
              phoneNumber = phoneNumber,
              errorMessage = errorMessage,
              showProgress = showProgress,
              showNextButton = showNextButton,
              onPhoneNumberChange = ::updatePhoneNumber,
              onDoneClick = { doneClicks.onNext(RegistrationPhoneDoneClicked()) }
          )
        }
      }
    }
  }

  private fun phoneNumberTextChanges() =
      Observable
          .defer { phoneNumberTextChanges.startWith(phoneNumber.text) }
          .map(::RegistrationPhoneNumberTextChanged)

  private fun updatePhoneNumber(newPhoneNumber: TextFieldValue) {
    val hasTextChanged = newPhoneNumber.text != phoneNumber.text
    phoneNumber = newPhoneNumber
    if (hasTextChanged) {
      phoneNumberTextChanges.onNext(newPhoneNumber.text)
    }
  }

  override fun preFillUserDetails(ongoingEntry: OngoingRegistrationEntry) {
    val prefilledPhoneNumber = ongoingEntry.phoneNumber.orEmpty()
    phoneNumber = TextFieldValue(text = prefilledPhoneNumber, selection = TextRange(prefilledPhoneNumber.length))
    phoneNumberTextChanges.onNext(prefilledPhoneNumber)
  }

  override fun openRegistrationNameEntryScreen(currentRegistrationEntry: OngoingRegistrationEntry) {
    router.push(RegistrationNameScreenKey(currentRegistrationEntry))
  }

  override fun showInvalidNumberError() {
    showError(R.string.registrationphone_error_invalid_number)
  }

  override fun showUnexpectedErrorMessage() {
    showError(R.string.registrationphone_error_unexpected_error)
  }

  override fun showNetworkErrorMessage() {
    showError(R.string.registrationphone_error_check_internet_connection)
  }

  private fun showError(@StringRes errorResId: Int) {
    errorMessage = getString(errorResId)
  }

  override fun hideAnyError() {
    errorMessage = null
  }

  override fun showProgressIndicator() {
    showProgress = true
  }

  override fun hideProgressIndicator() {
    showProgress = false
  }

  override fun showNextButton() {
    showNextButton = true
  }

  override fun hideNextButton() {
    showNextButton = false
  }

  override fun openLoginPinEntryScreen() {
    router.push(LoginPinScreenKey())
  }

  override fun showLoggedOutOfDeviceDialog() {
    router.push(LoggedOutOfDeviceDialog.Key())
  }

  override fun showAccessDeniedScreen(number: String) {
    router.clearHistoryAndPush(AccessDeniedScreenKey(number))
  }

  interface Injector {
    fun inject(target: RegistrationPhoneScreen)
  }
}
