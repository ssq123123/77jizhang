package net.ankio.ledger.ui.theme.sixteenth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object PalaceArt {
    private const val ROOT = "web/themes/theme-16/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val pieces = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap = pieces.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
        requireNotNull(BitmapFactory.decodeStream(it)).also { image -> pieces.put(name, image) }
    }

    fun draw(context: Context, canvas: Canvas, name: String, x: Float, y: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale / 2
        val h = image.height * scale / 2
        val pen = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha }
        canvas.drawBitmap(image, null, RectF(x - w, y - h, x + w, y + h), pen)
    }

    fun silk(context: Context, canvas: Canvas, card: RectF) {
        val size = minOf(card.width() * .36f, card.height() * .70f)
        draw(context, canvas, "peonies", card.right - size * .53f, card.bottom - size * .54f, size, 60)
    }

    fun goldEdge(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.6f)
        val edge = RectF(card).apply { inset(inset, inset) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xb2caac89.toInt()
            style = Paint.Style.STROKE
            strokeWidth = dp(.65f)
        }
        canvas.drawRoundRect(edge, radius - inset, radius - inset, pen)
    }
}
