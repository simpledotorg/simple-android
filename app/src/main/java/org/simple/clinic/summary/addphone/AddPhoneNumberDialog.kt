package org.simple.clinic.summary.addphone

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spotify.mobius.functions.Consumer
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.DialogPatientsummaryAddphoneBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseDialog
import org.simple.clinic.summary.addphone.compose.AddPhoneNumberDialogView
import java.util.UUID
import javax.inject.Inject

class AddPhoneNumberDialog : BaseDialog<
    AddPhoneNumberDialog.Key,
    DialogPatientsummaryAddphoneBinding,
    AddPhoneNumberModel,
    AddPhoneNumberEvent,
    AddPhoneNumberEffect,
    AddPhoneNumberViewEffect>(), AddPhoneNumberUi, UiActions {

  companion object {
    private const val KEY_PHONE_NUMBER = "org.simple.clinic.summary.addphone.AddPhoneNumberDialog.KEY_PHONE_NUMBER"
    private const val KEY_ERROR_MESSAGE = "org.simple.clinic.summary.addphone.AddPhoneNumberDialog.KEY_ERROR_MESSAGE"
  }

  @Inject
  lateinit var effectHandlerFactory: AddPhoneNumberEffectHandler.Factory

  @Inject
  lateinit var router: Router

  private val hotEvents = PublishSubject.create<AddPhoneNumberEvent>()

  private var phoneNumber by mutableStateOf(TextFieldValue(""))
  private var errorMessage by mutableStateOf<String?>(null)

  override fun defaultModel() = AddPhoneNumberModel.create(screenKey.patientUuid)

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = DialogPatientsummaryAddphoneBinding
      .inflate(layoutInflater, container, false)

  override fun uiRenderer() = AddPhoneNumberUiRender(this)

  override fun events() = hotEvents
      .compose(ReportAnalyticsEvents())
      .cast<AddPhoneNumberEvent>()

  override fun createUpdate() = AddPhoneNumberUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<AddPhoneNumberViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer)
      .build()

  override fun viewEffectHandler() = AddPhoneNumberViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    savedInstanceState?.getString(KEY_PHONE_NUMBER)?.let { savedPhoneNumber ->
      phoneNumber = TextFieldValue(text = savedPhoneNumber, selection = TextRange(savedPhoneNumber.length))
    }
    errorMessage = savedInstanceState?.getString(KEY_ERROR_MESSAGE)
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_PHONE_NUMBER, phoneNumber.text)
    outState.putString(KEY_ERROR_MESSAGE, errorMessage)
  }

  override fun onCreateView(
      inflater: LayoutInflater,
      container: ViewGroup?,
      savedInstanceState: Bundle?
  ): View? {
    val view = super.onCreateView(inflater, container, savedInstanceState)
    (dialog as? AlertDialog)?.setView(view)
    return view
  }

  override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
    return MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.patientsummary_addphone_dialog_title)
        .setMessage(R.string.patientsummary_addphone_dialog_message)
        .setPositiveButton(R.string.patientsummary_addphone_save, null)
        .setNegativeButton(R.string.patientsummary_addphone_cancel, null)
        .create()
  }

  override fun onStart() {
    super.onStart()
    dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM)
  }

  override fun onResume() {
    super.onResume()

    val alertDialog = (dialog as? AlertDialog)

    alertDialog?.getButton(BUTTON_POSITIVE)?.setOnClickListener {
      hotEvents.onNext(AddPhoneNumberSaveClicked(number = phoneNumber.text))
    }
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          AddPhoneNumberDialogView(
              phoneNumber = phoneNumber,
              errorMessage = errorMessage,
              onPhoneNumberChange = { phoneNumber = it }
          )
        }
      }
    }
  }

  override fun showPhoneNumberBlank() {
    errorMessage = getString(R.string.patientsummary_addphone_error_phonenumber_empty)
  }

  override fun showPhoneNumberTooShortError(requiredNumberLength: Int) {
    errorMessage = getString(R.string.patientsummary_addphone_error_phonenumber_length_less, requiredNumberLength.toString())
  }

  override fun clearPhoneNumberError() {
    errorMessage = null
  }

  override fun closeDialog() {
    router.pop()
  }

  interface Injector {
    fun inject(target: AddPhoneNumberDialog)
  }

  @Parcelize
  data class Key(
      val patientUuid: UUID,
      override val analyticsName: String = "Add Phone Number Dialog",
      override val type: ScreenType = ScreenType.Modal
  ) : ScreenKey() {

    override fun instantiateFragment(): Fragment {
      return AddPhoneNumberDialog().apply {
        isCancelable = false
      }
    }
  }
}
