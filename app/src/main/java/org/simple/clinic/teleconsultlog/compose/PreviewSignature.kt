package org.simple.clinic.teleconsultlog.compose

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap

internal fun previewSignature(): ImageBitmap {
  val bitmap = createBitmap(300, 90)
  val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.BLACK
    strokeWidth = 6f
    style = Paint.Style.STROKE
  }
  val path = Path().apply {
    moveTo(10f, 60f)
    cubicTo(60f, 0f, 90f, 90f, 150f, 40f)
    cubicTo(200f, 10f, 240f, 80f, 290f, 30f)
  }

  Canvas(bitmap).drawPath(path, paint)

  return bitmap.asImageBitmap()
}
