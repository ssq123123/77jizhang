package net.ankio.ledger.ui.theme.thirtyfirst

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object BanchoArt {
    private const val ROOT = "web/themes/theme-31/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, key: String): Bitmap = cache.get(key) ?:
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$key.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { picture -> cache.put(key, picture) }
        }

    fun piece(context: Context, canvas: Canvas, key: String, x: Float, y: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, key)
        val h = width * image.height / image.width
        val bounds = RectF(x - width / 2, y - h / 2, x + width / 2, y + h / 2)
        canvas.drawBitmap(image, null, bounds, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, rect: RectF, key: String) {
        val size = minOf(rect.width() * .34f, rect.height() * .59f)
        piece(context, canvas, key, rect.right - size * .68f, rect.centerY(), size, 56)
    }

    fun receiptEdge(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(3.4f)
        val frame = RectF(card).apply { inset(inset, inset) }
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xffcaac85.toInt()
            strokeWidth = dp(.85f)
            pathEffect = DashPathEffect(floatArrayOf(dp(3f), dp(2.2f)), 0f)
        }
        canvas.drawRoundRect(frame, radius - inset, radius - inset, ink)
        ink.pathEffect = null
        ink.strokeWidth = dp(2f)
        ink.strokeCap = Paint.Cap.ROUND
        val y = card.bottom - dp(8f)
        val x = card.centerX()
        ink.color = 0xff528791.toInt()
        canvas.drawLine(x - dp(10f), y, x + dp(3f), y, ink)
        ink.color = 0xffc36b42.toInt()
        canvas.drawLine(x + dp(6f), y, x + dp(11f), y, ink)
    }
}

