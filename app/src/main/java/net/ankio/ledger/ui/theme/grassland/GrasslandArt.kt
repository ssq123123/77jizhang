package net.ankio.ledger.ui.theme.grassland

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object GrasslandArt {
    private const val ROOT = "web/themes/theme-38/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name) ?: run {
        val path = when (name) {
            "photography", "karaoke" -> "$CATEGORY_DIR/$name.png"
            else -> "$ROOT/props/$name.webp"
        }
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { requireNotNull(BitmapFactory.decodeStream(it)) }
            .also { cache.put(name, it) }
    }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val h = width * image.height / image.width
        val bounds = RectF(cx - width / 2, cy - h / 2, cx + width / 2, cy + h / 2)
        canvas.drawBitmap(image, null, bounds, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun vignette(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .32f, card.height() * .54f)
        piece(context, canvas, name, card.right - size * .69f, card.centerY(), size, 62)
    }

    fun seam(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(3.3f)
        val stitch = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = dp(.8f)
            color = 0xffa9be91.toInt()
            pathEffect = DashPathEffect(floatArrayOf(dp(2.4f), dp(2.8f)), 0f)
        }
        canvas.drawRoundRect(RectF(card).apply { inset(inset, inset) }, radius - inset, radius - inset, stitch)
        // One embroidered daisy on the seam, clear of the content and tap targets.
        val x = card.right - radius - dp(6f)
        val y = card.top + inset
        stitch.pathEffect = null
        stitch.style = Paint.Style.FILL
        stitch.color = 0xfffffbea.toInt()
        val count = canvas.save()
        repeat(5) {
            canvas.drawOval(x - dp(1.5f), y - dp(4.1f), x + dp(1.5f), y, stitch)
            canvas.rotate(72f, x, y)
        }
        canvas.restoreToCount(count)
        stitch.color = 0xffd39c3f.toInt()
        canvas.drawCircle(x, y, dp(1.3f), stitch)
    }
}
