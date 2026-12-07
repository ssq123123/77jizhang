package net.ankio.ledger.ui.theme.thirtythird

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.LruCache

internal object VillageTillArt {
    const val CATEGORY_DIR = "web/themes/theme-33/assets/category-icons"
    private val objects = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap = objects.get(name) ?:
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-33/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { objects.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val half = width * .5f
        val halfHeight = half * image.height / image.width
        canvas.drawBitmap(image, null, RectF(cx - half, cy - halfHeight, cx + half, cy + halfHeight),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun backdrop(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .38f, card.height() * .7f)
        piece(context, canvas, name, card.right - size * .61f, card.centerY(), size, 63)
    }

    // A short striped awning stays above the widget controls and their content.
    fun awning(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val left = card.left + radius * .85f
        val top = card.top + dp(1.5f)
        val stripe = minOf(dp(7f), card.width() * .033f)
        val hem = dp(3.4f)
        val brush = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(7) { i ->
            val x = left + i * stripe
            brush.color = if (i % 2 == 0) 0xffea8755.toInt() else 0xffffe9c2.toInt()
            val panel = Path().apply {
                moveTo(x + dp(1f), top); lineTo(x + stripe + dp(1f), top)
                lineTo(x + stripe, top + hem); quadTo(x + stripe / 2, top + hem + dp(2.5f), x, top + hem); close()
            }
            canvas.drawPath(panel, brush)
        }
    }
}
