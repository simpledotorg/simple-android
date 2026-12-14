package org.simple.clinic.facilitypicker

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.withStyledAttributes
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.di.injector
import org.simple.clinic.facility.Facility
import javax.inject.Inject

private typealias OnFacilitySelected = (Facility) -> Unit
private typealias OnBackClicked = () -> Unit

class FacilityPickerView(
    context: Context,
    attributeSet: AttributeSet
) : FrameLayout(context, attributeSet) {

  @Inject
  lateinit var loopFactory: FacilityPickerLoop.Factory

  var facilitySelectedCallback: OnFacilitySelected? = null

  var backClicked: OnBackClicked? = null

  private lateinit var pickFrom: PickFrom

  init {
    context.withStyledAttributes(attributeSet, R.styleable.FacilityPickerView) {
      pickFrom = PickFrom.forAttribute(this)
    }

    context.injector<Injector>().inject(this)

    addView(ComposeView(context).apply {
      setContent {
        SimpleTheme {
          FacilityPicker(
              loopFactory = loopFactory,
              pickFrom = pickFrom,
              onFacilitySelected = { facilitySelectedCallback?.invoke(it) },
              onBackClick = { backClicked?.invoke() }
          )
        }
      }
    })

    isSaveEnabled = false
  }

  interface Injector {
    fun inject(target: FacilityPickerView)
  }
}
