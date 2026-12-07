package net.ankio.ledger.ui.theme.fourteenth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object MarigoldArt {
    private const val ROOT = "web/themes/theme-14/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(8)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
        requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
    }

    fun piece(context: Context, canvas: Canvas, name: String, x: Float, y: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val height = width * image.height / image.width
        val bounds = RectF(x - width/2, y - height/2, x + width/2, y + height/2)
        val brush = Paint(Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha }
        canvas.drawBitmap(image, null, bounds, brush)
    }

    fun garden(context: Context, canvas: Canvas, card: RectF) {
        val width = minOf(card.width() * .38f, card.height() * .78f)
        piece(context, canvas, "dave-marigold", card.right - width * .52f, card.centerY(), width, 55)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(3f)
        val edge = RectF(card).apply { inset(inset, inset) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffad9a5c.toInt(); style = Paint.Style.STROKE; strokeWidth = dp(.8f)
            pathEffect = DashPathEffect(floatArrayOf(dp(3.2f), dp(2.2f)), 0f)
        }
        canvas.drawRoundRect(edge, radius - inset, radius - inset, pen)
    }
}
