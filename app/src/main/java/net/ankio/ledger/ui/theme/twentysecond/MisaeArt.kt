package net.ankio.ledger.ui.theme.twentysecond

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object MisaeArt {
    private const val ROOT = "web/themes/theme-22/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { input ->
            requireNotNull(BitmapFactory.decodeStream(input)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, opacity: Int = 255) {
        val bmp = bitmap(context, name)
        val halfW = width * .5f
        val halfH = halfW * bmp.height / bmp.width
        val brush = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = opacity }
        canvas.drawBitmap(bmp, null, RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH), brush)
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .33f, card.height() * .79f)
        piece(context, canvas, name, card.right - size * .65f, card.centerY(), size, 79)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.5f)
        val bounds = RectF(card).apply { inset(inset, inset) }
        val pencil = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xffe2a48c.toInt()
            strokeWidth = dp(.9f)
            strokeCap = Paint.Cap.ROUND
            pathEffect = DashPathEffect(floatArrayOf(dp(3.5f), dp(1.6f), dp(1.2f), dp(1.4f)), 0f)
        }
        canvas.drawRoundRect(bounds, radius - inset, radius - inset, pencil)
        // Short wax strokes stay inside the outer margin, clear of amounts and touch targets.
        pencil.pathEffect = null
        pencil.strokeWidth = dp(1.4f)
        for (i in 0..4) {
            val dx = dp(2.7f * i)
            pencil.color = if (i % 2 == 0) 0x9ce58771.toInt() else 0x9ce8b855.toInt()
            canvas.drawLine(bounds.left + radius + dx, bounds.top + dp(4f),
                bounds.left + radius + dx + dp(3.2f), bounds.top + dp(1.2f), pencil)
            canvas.drawLine(bounds.right - radius - dx, bounds.bottom - dp(1.2f),
                bounds.right - radius - dx + dp(3.2f), bounds.bottom - dp(4f), pencil)
        }
    }
}
