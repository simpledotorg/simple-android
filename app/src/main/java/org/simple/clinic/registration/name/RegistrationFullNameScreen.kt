package org.simple.clinic.registration.name

import android.content.Context
import android.os.Bundle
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
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenRegistrationFullNameBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import org.simple.clinic.registration.name.compose.RegistrationNameScreenView
import org.simple.clinic.registration.pin.RegistrationPinScreenKey
import org.simple.clinic.user.OngoingRegistrationEntry
import javax.inject.Inject

class RegistrationFullNameScreen :
    BaseScreen<
        RegistrationNameScreenKey,
        ScreenRegistrationFullNameBinding,
        RegistrationNameModel,
        RegistrationNameEvent,
        RegistrationNameEffect,
        RegistrationNameViewEffect>(),
    RegistrationNameUi,
    RegistrationNameUiActions {

  private val composeView
    get() = binding.composeView

  @Inject
  lateinit var router: Router

  @Inject
  lateinit var effectHandlerFactory: RegistrationNameEffectHandler.Factory

  private val fullNameTextChanges = PublishSubject.create<String>()
  private val doneClicks = PublishSubject.create<RegistrationFullNameDoneClicked>()

  private var fullName by mutableStateOf(TextFieldValue(""))
  private var errorMessage by mutableStateOf<String?>(null)

  override fun defaultModel() = RegistrationNameModel.create(screenKey.registrationEntry)

  override fun uiRenderer() = RegistrationNameUiRenderer(this)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenRegistrationFullNameBinding.inflate(layoutInflater, container, false)

  override fun events() = Observable
      .merge(
          nameTextChanges(),
          doneClicks
      )
      .compose(ReportAnalyticsEvents())
      .cast<RegistrationNameEvent>()

  override fun createUpdate() = RegistrationNameUpdate()

  override fun createInit() = RegistrationNameInit()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<RegistrationNameViewEffect>) =
      effectHandlerFactory
          .create(
              viewEffectConsumer = viewEffectsConsumer
          ).build()

  override fun viewEffectHandler() = RegistrationNameViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  companion object {
    private const val KEY_FULL_NAME = "registration_full_name"
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (savedInstanceState != null) {
      val savedText = savedInstanceState.getString(KEY_FULL_NAME).orEmpty()
      fullName = TextFieldValue(text = savedText, selection = TextRange(savedText.length))
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_FULL_NAME, fullName.text)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          RegistrationNameScreenView(
              fullName = fullName,
              errorMessage = errorMessage,
              onFullNameChange = ::updateFullName,
              onBackClick = { router.pop() },
              onDoneClick = { doneClicks.onNext(RegistrationFullNameDoneClicked()) }
          )
        }
      }
    }
  }

  private fun nameTextChanges() =
      Observable
          .defer { fullNameTextChanges.startWith(fullName.text) }
          .map { it.trim() }
          .map(::RegistrationFullNameTextChanged)

  private fun updateFullName(newFullName: TextFieldValue) {
    val hasTextChanged = newFullName.text != fullName.text
    fullName = newFullName
    if (hasTextChanged) {
      fullNameTextChanges.onNext(newFullName.text)
    }
  }

  override fun preFillUserDetails(ongoingEntry: OngoingRegistrationEntry) {
    val prefilledFullName = ongoingEntry.fullName.orEmpty()
    fullName = TextFieldValue(text = prefilledFullName, selection = TextRange(prefilledFullName.length))
    fullNameTextChanges.onNext(prefilledFullName)
  }

  override fun showEmptyNameValidationError() {
    errorMessage = getString(R.string.registrationname_error_empty_name)
  }

  override fun hideValidationError() {
    errorMessage = null
  }

  override fun openRegistrationPinEntryScreen(registrationEntry: OngoingRegistrationEntry) {
    router.push(RegistrationPinScreenKey(registrationEntry))
  }

  interface Injector {
    fun inject(target: RegistrationFullNameScreen)
  }
}
