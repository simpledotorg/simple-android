package org.simple.clinic.widgets

import android.content.Context
import android.content.res.Resources
import android.graphics.Rect
import android.util.DisplayMetrics
import android.view.View
import android.view.ViewGroup
import android.view.ViewPropertyAnimator
import android.view.ViewTreeObserver
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.annotation.StyleRes
import androidx.core.content.ContextCompat
import androidx.core.view.isGone
import androidx.dynamicanimation.animation.DynamicAnimation
import androidx.dynamicanimation.animation.DynamicAnimation.ALPHA
import androidx.dynamicanimation.animation.DynamicAnimation.ROTATION
import androidx.dynamicanimation.animation.DynamicAnimation.ROTATION_X
import androidx.dynamicanimation.animation.DynamicAnimation.ROTATION_Y
import androidx.dynamicanimation.animation.DynamicAnimation.SCALE_X
import androidx.dynamicanimation.animation.DynamicAnimation.SCALE_Y
import androidx.dynamicanimation.animation.DynamicAnimation.SCROLL_X
import androidx.dynamicanimation.animation.DynamicAnimation.SCROLL_Y
import androidx.dynamicanimation.animation.DynamicAnimation.TRANSLATION_X
import androidx.dynamicanimation.animation.DynamicAnimation.TRANSLATION_Y
import androidx.dynamicanimation.animation.DynamicAnimation.TRANSLATION_Z
import androidx.dynamicanimation.animation.DynamicAnimation.X
import androidx.dynamicanimation.animation.DynamicAnimation.Y
import androidx.dynamicanimation.animation.DynamicAnimation.Z
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import androidx.fragment.app.FragmentManager
import androidx.viewpager2.widget.ViewPager2
import org.simple.clinic.R
import timber.log.Timber
import java.time.Duration

fun ViewGroup.hideKeyboard() {
  post {
    val inputMethodManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow(windowToken, 0)
  }
}

fun View.setPadding(@DimenRes paddingRes: Int) {
  val padding = resources.getDimensionPixelSize(paddingRes)
  setPaddingRelative(padding, padding, padding, padding)
}

fun View.setPaddingTop(@DimenRes paddingRes: Int) {
  val newPaddingTop = resources.getDimensionPixelSize(paddingRes)
  setPaddingRelative(paddingStart, newPaddingTop, paddingEnd, paddingBottom)
}

fun View.setHorizontalPadding(@DimenRes paddingRes: Int) {
  val padding = resources.getDimensionPixelSize(paddingRes)
  setPaddingRelative(padding, paddingTop, padding, paddingBottom)
}

fun View.setBottomMarginRes(@DimenRes bottomMarginRes: Int) {
  val marginLayoutParams = layoutParams as ViewGroup.MarginLayoutParams
  marginLayoutParams.bottomMargin = resources.getDimensionPixelSize(bottomMarginRes)
  layoutParams = marginLayoutParams
}

fun TextView.setCompoundDrawableEnd(@DrawableRes drawableRes: Int) {
  val drawable = ContextCompat.getDrawable(context, drawableRes)
  setCompoundDrawablesRelativeWithIntrinsicBounds(
      compoundDrawablesRelative[0],
      compoundDrawablesRelative[1],
      drawable,
      compoundDrawablesRelative[3])
}

/**
 * Run a function when a View gets measured and laid out on the screen.
 */
fun View.executeOnNextMeasure(runnable: () -> Unit) {
  if (isInEditMode || isLaidOut) {
    runnable()
    return
  }

  viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
    override fun onPreDraw(): Boolean {
      if (isLaidOut) {
        viewTreeObserver.removeOnPreDrawListener(this)
        runnable()

      } else if (isGone) {
        Timber.w("View's visibility is set to Gone. It'll never be measured: %s", resourceName())
        viewTreeObserver.removeOnPreDrawListener(this)
      }
      return true
    }
  })
}

fun View.resourceName() = resourceNameForId(resources, id)

fun resourceNameForId(resources: Resources, @IdRes id: Int): String {
  var name = "<nameless>"
  try {
    name = resources.getResourceEntryName(id)
  } catch (e: Resources.NotFoundException) {
    // Nothing to see here
  }

  return name
}

fun View.locationRectOnScreen(): Rect {
  val location = IntArray(2)
  getLocationOnScreen(location)

  val left = location[0]
  val top = location[1]
  return Rect(left, top, left + width, top + height)
}

fun View.locationRectInWindow(): Rect {
  val location = IntArray(2)
  getLocationInWindow(location)

  val left = location[0]
  val top = location[1]
  return Rect(left, top, left + width, top + height)
}

val View.marginLayoutParams: ViewGroup.MarginLayoutParams
  get() = layoutParams as ViewGroup.MarginLayoutParams

fun dpToPx(dp: Float): Float {
  val metrics = Resources.getSystem().displayMetrics
  return dp * (metrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)
}

fun dpToPx(dp: Int) = dpToPx(dp.toFloat())

fun TextView.setTextAppearanceCompat(@StyleRes resourceId: Int) {
  setTextAppearance(resourceId)
}

fun ViewPropertyAnimator.setDuration(duration: Duration): ViewPropertyAnimator {
  return setDuration(duration.toMillis())
}

fun View.spring(
    property: DynamicAnimation.ViewProperty,
    damping: Float = SpringForce.DAMPING_RATIO_NO_BOUNCY,
    stiffness: Float = 500f
): SpringAnimation {
  val key = getKey(property)
  var springAnim = getTag(key) as? SpringAnimation?
  if (springAnim == null) {
    springAnim = SpringAnimation(this, property).apply {
      spring = SpringForce().apply {
        this.dampingRatio = damping
        this.stiffness = stiffness
      }
    }
    setTag(key, springAnim)
  }

  return springAnim
}

inline fun <reified T> ViewPager2.findCurrentFragment(fragmentManager: FragmentManager): T? {
  return fragmentManager.findFragmentByTag("f$currentItem") as? T
}

private fun getKey(property: DynamicAnimation.ViewProperty): Int {
  return when (property) {
    TRANSLATION_X -> R.id.spring_animation_translation_x
    TRANSLATION_Y -> R.id.spring_animation_translation_y
    TRANSLATION_Z -> R.id.spring_animation_translation_z
    SCALE_X -> R.id.spring_animation_scale_x
    SCALE_Y -> R.id.spring_animation_scale_y
    ROTATION -> R.id.spring_animation_rotation
    ROTATION_X -> R.id.spring_animation_rotation_x
    ROTATION_Y -> R.id.spring_animation_rotation_y
    X -> R.id.spring_animation_x
    Y -> R.id.spring_animation_y
    Z -> R.id.spring_animation_z
    ALPHA -> R.id.spring_animation_alpha
    SCROLL_X -> R.id.spring_animation_scrollx
    SCROLL_Y -> R.id.spring_animation_scrollY
    else -> 0
  }
}

val Int.dp: Int
  get() = (Resources.getSystem().displayMetrics.density * this).toInt()

inline val View.isVisible: Boolean
  get() = visibility == View.VISIBLE
