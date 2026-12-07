package net.ankio.ledger.ui.theme.fourth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF

internal object MilkyCatWidget {
    private var bookSticker: Bitmap? = null

    fun book(context: Context, canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val sticker = bookSticker ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-4/assets/objects/books.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 2 }))
        }.also { bookSticker = it }
        val half = size / 2
        canvas.drawBitmap(sticker, null, RectF(cx-half, cy-half, cx+half, cy+half), Paint(Paint.FILTER_BITMAP_FLAG))
    }

    fun stitch(canvas: Canvas, bounds: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(3f)
        val rim = RectF(bounds).apply { inset(inset, inset) }
        val thread = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffaeb9db.toInt()
            style = Paint.Style.STROKE
            strokeWidth = dp(1f)
            strokeCap = Paint.Cap.ROUND
            pathEffect = DashPathEffect(floatArrayOf(dp(3f), dp(2.5f)), 0f)
        }
        canvas.drawRoundRect(rim, radius - inset, radius - inset, thread)
    }
}
