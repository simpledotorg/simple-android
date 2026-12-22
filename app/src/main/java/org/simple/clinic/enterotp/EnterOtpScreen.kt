package org.simple.clinic.enterotp

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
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
import org.simple.clinic.LOGIN_OTP_LENGTH
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.appconfig.Country
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenEnterotpBinding
import org.simple.clinic.di.injector
import org.simple.clinic.enterotp.compose.EnterOtpScreenView
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.util.UtcClock
import org.simple.clinic.util.exhaustive
import org.simple.clinic.widgets.UiEvent
import org.simple.clinic.widgets.hideKeyboard
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

class EnterOtpScreen : BaseScreen<
    EnterOtpScreen.Key,
    ScreenEnterotpBinding,
    EnterOtpModel,
    EnterOtpEvent,
    EnterOtpEffect,
    EnterOtpViewEffect>(), EnterOtpUi, EnterOtpUiActions {

  companion object {
    private const val KEY_OTP = "enter_otp"
    private const val MILLIS_IN_SECOND = 1000L
    private const val SECONDS_IN_HOUR = 3600L
    private const val SECONDS_IN_MINUTE = 60L
  }

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var country: Country

  @Inject
  lateinit var effectHandlerFactory: EnterOtpEffectHandler.Factory

  @Inject
  lateinit var utcClock: UtcClock

  @Inject
  lateinit var config: BruteForceOtpEntryProtectionConfig

  private val composeView
    get() = binding.composeView

  private val otpImeDoneClicks = PublishSubject.create<Unit>()
  private val otpTextChanges = PublishSubject.create<String>()
  private val composeUiEvents = PublishSubject.create<UiEvent>()

  private var phoneNumber by mutableStateOf("")
  private var otp by mutableStateOf(TextFieldValue(""))
  private var isOtpEntryLocked by mutableStateOf(false)
  private var timeRemainingTillUnlock by mutableStateOf("")
  private var errorMessage by mutableStateOf<String?>(null)
  private var showSmsSentMessage by mutableStateOf(false)
  private var showProgress by mutableStateOf(false)
  private var showResendSmsButton by mutableStateOf(true)
  private var requestKeyboard by mutableStateOf(false)

  private var otpEntryLockedCountdown: CountDownTimer? = null
    set(value) {
      field?.cancel()
      field = value
    }

  override fun defaultModel() = EnterOtpModel.create(
      minOtpRetries = config.minOtpEntries,
      maxOtpEntriesAllowed = config.limitOfFailedAttempts)

  override fun bindView(
      layoutInflater: LayoutInflater,
      container: ViewGroup?
  ) = ScreenEnterotpBinding.inflate(layoutInflater, container, false)

  override fun events() = Observable
      .mergeArray(
          otpSubmits(),
          composeUiEvents
      )
      .compose(ReportAnalyticsEvents())
      .cast<EnterOtpEvent>()

  override fun createUpdate() = EnterOtpUpdate(LOGIN_OTP_LENGTH)

  override fun createEffectHandler(
      viewEffectsConsumer: Consumer<EnterOtpViewEffect>
  ) = effectHandlerFactory.create(viewEffectsConsumer = viewEffectsConsumer).build()

  override fun viewEffectHandler() = EnterOtpViewEffectHandler(this)

  override fun createInit() = EnterOtpInit()

  override fun uiRenderer() = EnterOtpUiRenderer(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (savedInstanceState != null) {
      val savedText = savedInstanceState.getString(KEY_OTP).orEmpty()
      otp = TextFieldValue(text = savedText, selection = TextRange(savedText.length))
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_OTP, otp.text)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          EnterOtpScreenView(
              phoneNumber = phoneNumber,
              otp = otp,
              otpLength = LOGIN_OTP_LENGTH,
              isOtpEntryLocked = isOtpEntryLocked,
              timeRemainingTillUnlock = timeRemainingTillUnlock,
              errorMessage = errorMessage,
              showSmsSentMessage = showSmsSentMessage,
              showProgress = showProgress,
              showResendSmsButton = showResendSmsButton,
              requestKeyboard = requestKeyboard,
              onKeyboardRequested = { requestKeyboard = false },
              onBackClick = ::goBack,
              onOtpChange = ::updateOtp,
              onOtpDone = { otpImeDoneClicks.onNext(Unit) },
              onResendSmsClick = { composeUiEvents.onNext(EnterOtpResendSmsClicked()) }
          )
        }
      }
    }
  }

  private fun updateOtp(newOtp: TextFieldValue) {
    val hasTextChanged = newOtp.text != otp.text
    otp = newOtp
    if (hasTextChanged) {
      otpTextChanges.onNext(newOtp.text)
    }
  }

  private fun otpSubmits(): Observable<UiEvent> {
    val otpFromImeClicks: Observable<UiEvent> = otpImeDoneClicks
        .map { EnterOtpSubmitted(otp.text) }

    val otpFromTextChanges: Observable<UiEvent> = otpTextChanges
        .filter { it.length == LOGIN_OTP_LENGTH }
        .map { EnterOtpSubmitted(it) }

    return otpFromImeClicks.mergeWith(otpFromTextChanges)
  }

  override fun showUserPhoneNumber(phoneNumber: String) {
    val phoneNumberWithCountryCode = resources.getString(
        R.string.enterotp_phonenumber,
        country.isdCode,
        phoneNumber
    )

    this.phoneNumber = phoneNumberWithCountryCode
  }

  override fun goBack() {
    binding.root.hideKeyboard()
    router.pop()
  }

  override fun showUnexpectedError() {
    showError(resources.getString(R.string.api_unexpected_error))
  }

  override fun showNetworkError() {
    showError(resources.getString(R.string.api_network_error))
  }

  override fun showIncorrectOtpError() {
    showError(resources.getString(R.string.enterotp_incorrect_code))
  }

  private fun showError(error: String) {
    showSmsSentMessage = false
    errorMessage = error
  }

  override fun hideError() {
    errorMessage = null
  }

  override fun showProgress() {
    showProgress = true
  }

  override fun hideProgress() {
    showProgress = false
  }

  override fun showSmsSentMessage() {
    showSmsSentMessage = true
  }

  override fun showOtpEntryMode(mode: OtpEntryMode) {
    isOtpEntryLocked = mode is OtpEntryMode.BruteForceOtpEntryLocked

    when (mode) {
      is OtpEntryMode.OtpEntry -> requestKeyboard = true
      is OtpEntryMode.BruteForceOtpEntryLocked -> binding.root.hideKeyboard()
    }.exhaustive()

    if (mode is OtpEntryMode.BruteForceOtpEntryLocked) {
      val timer = startTimerCountdown(mode.lockUntil)
      timer.start()
      otpEntryLockedCountdown = timer
    }
  }

  override fun showLimitReachedError(attemptsMade: Int) {
    showError(resources.getString(R.string.otpentry_error_incorrect_otp_attempts_limit_reached, attemptsMade.toString()))
    binding.root.hideKeyboard()
  }

  override fun showResendSmsButton() {
    showResendSmsButton = true
  }

  override fun hideResendSmsButton() {
    showResendSmsButton = false
  }

  override fun showFailedAttemptOtpError(attemptsRemaining: Int) {
    showError(resources.getString(R.string.otpentry_error_incorrect_otp_attempts_remaining, attemptsRemaining.toString()))
  }

  override fun clearPin() {
    updateOtp(TextFieldValue(""))
  }

  private fun startTimerCountdown(until: Instant): CountDownTimer {
    val timeRemaining = Duration.between(Instant.now(utcClock), until).toMillis()

    return object : CountDownTimer(timeRemaining, MILLIS_IN_SECOND) {

      override fun onFinish() {
        /* Nothing to do here */
      }

      override fun onTick(millisUntilFinished: Long) {
        val secondsRemaining = millisUntilFinished / MILLIS_IN_SECOND

        val minutes = (secondsRemaining % SECONDS_IN_HOUR / SECONDS_IN_MINUTE).toString()
        val seconds = (secondsRemaining % SECONDS_IN_MINUTE).toString()

        val minutesWithPadding = minutes.padStart(2, padChar = '0')
        val secondsWithPadding = seconds.padStart(2, padChar = '0')

        timeRemainingTillUnlock = resources.getString(
            R.string.otpentry_bruteforcelock_timer,
            minutesWithPadding,
            secondsWithPadding
        )
      }
    }
  }

  interface Injector {
    fun inject(target: EnterOtpScreen)
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Enter Login OTP Manually"
  ) : ScreenKey() {
    override fun instantiateFragment() = EnterOtpScreen()
  }
}
