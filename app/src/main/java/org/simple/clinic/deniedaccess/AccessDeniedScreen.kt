package org.simple.clinic.deniedaccess

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ViewCompositionStrategy
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenAccessDeniedBinding
import org.simple.clinic.deniedaccess.compose.AccessDeniedScreenView
import org.simple.clinic.di.injector
import org.simple.clinic.navigation.v2.fragments.BaseScreen
import javax.inject.Inject

class AccessDeniedScreen : BaseScreen<
    AccessDeniedScreenKey,
    ScreenAccessDeniedBinding,
    AccessDeniedModel,
    AccessDeniedEvent,
    AccessDeniedEffect,
    Unit>() {

  @Inject
  lateinit var activity: AppCompatActivity

  private val composeView
    get() = binding.composeView

  override fun defaultModel() = AccessDeniedModel()

  override fun bindView(layoutInflater: LayoutInflater, container: ViewGroup?) =
      ScreenAccessDeniedBinding.inflate(layoutInflater, container, false)

  override fun onAttach(context: Context) {
    super.onAttach(context)
    context.injector<AccessDeniedScreenInjector>().inject(this)
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    val fullName = screenKey.fullName

    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          AccessDeniedScreenView(fullName = fullName)
        }
      }
    }
  }
}
