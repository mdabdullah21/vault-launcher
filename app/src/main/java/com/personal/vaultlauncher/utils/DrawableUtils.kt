package com.personal.vaultlauncher.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Safely converts Android Drawables (including AdaptiveIconDrawable and BitmapDrawable)
 * into Compose ImageBitmap instances without crashing on malformed or zero-sized drawables.
 */
object DrawableUtils {

    private const val DEFAULT_ICON_SIZE_PX = 144

    fun drawableToImageBitmap(
        drawable: Drawable?,
        targetSizePx: Int = DEFAULT_ICON_SIZE_PX
    ): ImageBitmap? {
        if (drawable == null) return null

        return try {
            if (drawable is BitmapDrawable) {
                val bitmap = drawable.bitmap
                if (bitmap != null && !bitmap.isRecycled && bitmap.width > 0 && bitmap.height > 0) {
                    return bitmap.asImageBitmap()
                }
            }

            val size = targetSizePx.coerceAtLeast(1)
            val width: Int
            val height: Int

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
                width = size
                height = size
            } else {
                val intrinsicW = drawable.intrinsicWidth
                val intrinsicH = drawable.intrinsicHeight
                width = if (intrinsicW > 0) intrinsicW.coerceAtMost(size * 2) else size
                height = if (intrinsicH > 0) intrinsicH.coerceAtMost(size * 2) else size
            }

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        } catch (_: Throwable) {
            null
        }
    }
}
