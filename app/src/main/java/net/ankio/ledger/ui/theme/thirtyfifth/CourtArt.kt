package net.ankio.ledger.ui.theme.thirtyfifth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object CourtArt {
    private const val ROOT = "web/themes/theme-35/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, opacity: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale / 2f
        val h = image.height * scale / 2f
        val pen = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG).apply { alpha = opacity }
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h), pen)
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.height() * .63f, card.width() * .29f)
        piece(context, canvas, name, card.right - size * .69f, card.centerY(), size, 58)
    }

    fun edge(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val margin = dp(2.8f)
        val frame = RectF(card).also { it.inset(margin, margin) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xffd4b48a.toInt()
            strokeWidth = dp(.8f)
        }
        canvas.drawRoundRect(frame, radius - margin, radius - margin, pen)
        val x = frame.centerX()
        val y = frame.bottom - dp(.7f)
        pen.strokeWidth = dp(1.8f)
        pen.color = 0xff365888.toInt()
        canvas.drawLine(x - dp(13f), y, x - dp(1f), y, pen)
        pen.color = 0xffb84b3d.toInt()
        canvas.drawLine(x + dp(1f), y, x + dp(13f), y, pen)
    }
}
