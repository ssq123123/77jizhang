package net.ankio.ledger.ui.theme.twentyfirst

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.LruCache

internal object TopazArt {
    private const val ROOT = "web/themes/theme-21/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(8)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { bmp -> cache.put(name, bmp) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val height = width * image.height / image.width
        val dst = RectF(cx - width / 2, cy - height / 2, cx + width / 2, cy + height / 2)
        canvas.drawBitmap(image, null, dst, Paint(Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF) {
        val size = minOf(card.width() * .34f, card.height() * .72f)
        piece(context, canvas, "numby", card.right - size * .68f, card.centerY(), size, 60)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2f)
        val edge = RectF(card).apply { inset(inset, inset) }
        val foil = intArrayOf(0xffceac84.toInt(), 0xfff5e0ba.toInt(), 0xffc4b9da.toInt(), 0xffc6e1dc.toInt(), 0xffd5ad8b.toInt())
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1f)
            shader = LinearGradient(edge.left, edge.top, edge.right, edge.bottom, foil, null, Shader.TileMode.CLAMP)
        }
        canvas.drawRoundRect(edge, radius - inset, radius - inset, pen)
    }
}
