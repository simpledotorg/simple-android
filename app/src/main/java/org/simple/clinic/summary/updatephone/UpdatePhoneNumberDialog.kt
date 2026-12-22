package org.simple.clinic.summary.updatephone

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spotify.mobius.functions.Consumer
import io.reactivex.Observable
import io.reactivex.rxkotlin.cast
import io.reactivex.subjects.PublishSubject
import kotlinx.parcelize.Parcelize
import org.simple.clinic.R
import org.simple.clinic.ReportAnalyticsEvents
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.DialogPatientsummaryUpdatephoneBinding
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.Router
import org.simple.clinic.navigation.v2.ScreenKey
import org.simple.clinic.navigation.v2.fragments.BaseDialog
import org.simple.clinic.summary.updatephone.compose.UpdatePhoneNumberDialogView
import org.simple.clinic.widgets.UiEvent
import java.util.UUID
import javax.inject.Inject

class UpdatePhoneNumberDialog : BaseDialog<
    UpdatePhoneNumberDialog.Key,
    DialogPatientsummaryUpdatephoneBinding,
    UpdatePhoneNumberModel,
    UpdatePhoneNumberEvent,
    UpdatePhoneNumberEffect,
    UpdatePhoneNumberViewEffect>(), UpdatePhoneNumberDialogUi, UpdatePhoneNumberUiActions {

  companion object {
    private const val KEY_PHONE_NUMBER = "org.simple.clinic.summary.updatephone.UpdatePhoneNumberDialog.KEY_PHONE_NUMBER"
    private const val KEY_ERROR_MESSAGE = "org.simple.clinic.summary.updatephone.UpdatePhoneNumberDialog.KEY_ERROR_MESSAGE"
  }

  @Inject
  lateinit var effectHandlerFactory: UpdatePhoneNumberEffectHandler.Factory

  @Inject
  lateinit var router: Router

  private val hotEvents = PublishSubject.create<UiEvent>()

  private var phoneNumber by mutableStateOf(TextFieldValue(""))
  private var errorMessage by mutableStateOf<String?>(null)

  override fun defaultModel() = UpdatePhoneNumberModel.create(
      patientUuid = screenKey.patientUuid
  )

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) = DialogPatientsummaryUpdatephoneBinding
      .inflate(layoutInflater, container, false)

  override fun uiRenderer() = UpdatePhoneNumberUiRenderer(this)

  override fun events(): Observable<UpdatePhoneNumberEvent> {
    return hotEvents
        .compose(ReportAnalyticsEvents())
        .cast()
  }

  override fun createInit() = UpdatePhoneNumberInit()

  override fun createUpdate() = UpdatePhoneNumberUpdate()

  override fun createEffectHandler(viewEffectsConsumer: Consumer<UpdatePhoneNumberViewEffect>) = effectHandlerFactory
      .create(viewEffectsConsumer)
      .build()

  override fun viewEffectHandler() = UpdatePhoneNumberViewEffectHandler(this)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<Injector>().inject(this)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    savedInstanceState?.getString(KEY_PHONE_NUMBER)?.let(::setPhoneNumber)
    errorMessage = savedInstanceState?.getString(KEY_ERROR_MESSAGE)
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(KEY_PHONE_NUMBER, phoneNumber.text)
    outState.putString(KEY_ERROR_MESSAGE, errorMessage)
  }

  override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
    return MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.patientsummary_updatephone_dialog_title)
        .setMessage(R.string.patientsummary_updatephone_dialog_message)
        .setPositiveButton(R.string.patientsummary_updatephone_save, null)
        .setNegativeButton(R.string.patientsummary_updatephone_cancel, null)
        .create()
  }

  override fun onStart() {
    super.onStart()
    dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM)
  }

  override fun onResume() {
    super.onResume()

    val alertDialog = (dialog as AlertDialog)
    alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
      hotEvents.onNext(UpdatePhoneNumberSaveClicked(number = phoneNumber.text))
    }

    alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
      hotEvents.onNext(UpdatePhoneNumberCancelClicked)
    }
  }

  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
    val view = super.onCreateView(inflater, container, savedInstanceState)
    (dialog as? AlertDialog)?.setView(view)
    return view
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          UpdatePhoneNumberDialogView(
              phoneNumber = phoneNumber,
              errorMessage = errorMessage,
              onPhoneNumberChange = { phoneNumber = it }
          )
        }
      }
    }
  }

  private fun setPhoneNumber(number: String) {
    phoneNumber = TextFieldValue(text = number, selection = TextRange(number.length))
  }

  override fun showBlankPhoneNumberError() {
    errorMessage = getString(R.string.patientsummary_updatephone_error_phonenumber_empty)
  }

  override fun showPhoneNumberTooShortError(minimumAllowedNumberLength: Int) {
    errorMessage = getString(R.string.patientsummary_updatephone_error_phonenumber_length_less, minimumAllowedNumberLength.toString())
  }

  override fun preFillPhoneNumber(number: String) {
    setPhoneNumber(number)
  }

  override fun closeDialog() {
    router.pop()
  }

  interface Injector {
    fun inject(target: UpdatePhoneNumberDialog)
  }

  @Parcelize
  data class Key(
      val patientUuid: UUID,
      override val analyticsName: String = "Update Phone Number Dialog",
      override val type: ScreenType = ScreenType.Modal
  ) : ScreenKey() {

    override fun instantiateFragment(): Fragment {
      return UpdatePhoneNumberDialog().apply {
        isCancelable = false
      }
    }
  }
}
