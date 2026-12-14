package org.simple.clinic.activity.placeholder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import kotlinx.parcelize.Parcelize
import org.simple.clinic.activity.placeholder.compose.PlaceholderScreenView
import org.simple.clinic.await.Await
import org.simple.clinic.await.Checkpoint
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.databinding.ScreenPlaceholderBinding
import org.simple.clinic.navigation.v2.ScreenKey
import java.util.concurrent.TimeUnit.SECONDS

class PlaceholderScreen : Fragment() {
  private val delayToShowMessage = SECONDS.toMillis(3).toInt()
  private val await = Await(listOf(Checkpoint.unit(delayToShowMessage)))
  private var awaitDisposable: Disposable? = null

  private var _binding: ScreenPlaceholderBinding? = null
  private val binding get() = _binding!!

  private val composeView
    get() = binding.composeView

  private var showLoading by mutableStateOf(false)

  override fun onCreateView(
      inflater: LayoutInflater,
      container: ViewGroup?,
      savedInstanceState: Bundle?
  ): View {
    _binding = ScreenPlaceholderBinding.inflate(layoutInflater, container, false)
    return binding.root
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    composeView.apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        SimpleTheme {
          PlaceholderScreenView(showLoading = showLoading)
        }
      }
    }

    awaitDisposable = await.items()
        .observeOn(AndroidSchedulers.mainThread())
        .subscribe { showLoadingUi() }
  }

  override fun onDestroyView() {
    super.onDestroyView()
    _binding = null
    awaitDisposable?.dispose()
  }

  private fun showLoadingUi() {
    showLoading = true
  }

  @Parcelize
  data class Key(
      override val analyticsName: String = "Placeholder Screen"
  ) : ScreenKey() {

    override fun instantiateFragment() = PlaceholderScreen()
  }
}
