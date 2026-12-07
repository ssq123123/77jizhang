package net.ankio.ledger.ui.theme.eighteenth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.LruCache

internal object HyruleArt {
    private const val ROOT = "web/themes/theme-18/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(8)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale / 2f
        val h = image.height * scale / 2f
        canvas.drawBitmap(image, null, RectF(cx-w, cy-h, cx+w, cy+h), Paint(Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun hillside(context: Context, canvas: Canvas, card: RectF) {
        val size = minOf(card.width() * .39f, card.height() * .73f)
        piece(context, canvas, "hiding", card.right - size * .54f, card.centerY() + card.height() * .04f, size, 82)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val gap = dp(2.6f)
        val r = RectF(card).apply { inset(gap, gap) }
        val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = 0xffbfaa71.toInt(); strokeWidth = dp(.8f)
        }
        canvas.drawRoundRect(r, radius-gap, radius-gap, gold)
        val x = r.centerX()
        val y = r.top + dp(2.4f)
        val unit = dp(1f)
        canvas.drawPath(Path().apply {
            moveTo(x-6*unit, y); quadTo(x, y-4.8f*unit, x+6*unit, y)
            quadTo(x, y+5*unit, x-6*unit, y); close()
        }, gold)
        gold.style = Paint.Style.FILL
        canvas.drawCircle(x, y, dp(1.35f), gold)
    }
}
