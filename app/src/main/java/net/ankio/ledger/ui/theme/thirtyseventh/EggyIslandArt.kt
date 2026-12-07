package net.ankio.ledger.ui.theme.thirtyseventh

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object EggyIslandArt {
    private const val ROOT = "web/themes/theme-37/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val toys = LruCache<String, Bitmap>(9)

    fun bitmap(context: Context, name: String): Bitmap =
        toys.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { source ->
            requireNotNull(BitmapFactory.decodeStream(source)).also { toys.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val halfW = width * .5f
        val halfH = halfW * image.height / image.width
        canvas.drawBitmap(image, null, RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun shelf(context: Context, canvas: Canvas, card: RectF, prop: String) {
        val size = minOf(card.height() * .52f, card.width() * .28f)
        piece(context, canvas, prop, card.right - size * .68f, card.centerY() + size * .1f, size, 77)
    }

    fun rim(canvas: Canvas, box: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2f)
        val frame = RectF(box).apply { inset(inset, inset) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xfff6ded1.toInt()
            strokeWidth = dp(1f)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawRoundRect(frame, radius-inset, radius-inset, pen)
        // A short stack of candy-coloured coin edges, outside the amount and heatmap.
        val right = frame.right - radius
        for ((index, band) in intArrayOf(0xffffb94f.toInt(), 0xffbda0ed.toInt(), 0xff86d7cb.toInt()).withIndex()) {
            val x = right - dp(6f * index)
            pen.color = band
            pen.strokeWidth = dp(2.1f)
            canvas.drawLine(x - dp(2f), frame.top + dp(3f), x + dp(1.5f), frame.top + dp(3f), pen)
        }
    }
}
