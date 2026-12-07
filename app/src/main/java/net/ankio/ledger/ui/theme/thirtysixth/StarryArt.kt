package net.ankio.ledger.ui.theme.thirtysixth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object StarryArt {
    private const val ROOT = "web/themes/theme-36/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(10)
    private val lights = intArrayOf(0xffed80ac.toInt(), 0xffedc351.toInt(), 0xff73a9d2.toInt(), 0xffee8068.toInt())

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, x: Float, y: Float, size: Float, alpha: Int = 255) {
        val half = size / 2f
        canvas.drawBitmap(bitmap(context, name), null, RectF(x - half, y - half, x + half, y + half),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun ticket(context: Context, canvas: Canvas, bounds: RectF, name: String) {
        val size = minOf(bounds.width() * .35f, bounds.height() * .62f)
        piece(context, canvas, name, bounds.right - size * .68f, bounds.centerY(), size, 48)
    }

    fun rim(canvas: Canvas, bounds: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(3.5f)
        val frame = RectF(bounds).apply { inset(inset, inset) }
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xffc0aab6.toInt()
            strokeWidth = dp(.8f)
            pathEffect = DashPathEffect(floatArrayOf(dp(3f), dp(2.5f)), 0f)
        }
        canvas.drawRoundRect(frame, radius - inset, radius - inset, p)
        p.pathEffect = null
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = dp(2.1f)
        val start = frame.right - radius - dp(31f)
        for ((i, lamp) in lights.withIndex()) {
            p.color = lamp
            val x = start + i * dp(6f)
            canvas.drawLine(x, frame.top, x + dp(3.2f), frame.top, p)
        }
    }
}

