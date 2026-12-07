package net.ankio.ledger.ui.theme.seventeenth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object BellsIslandArt {
    private const val ROOT = "web/themes/theme-17/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val illustrations = LruCache<String, Bitmap>(8)

    fun bitmap(context: Context, name: String): Bitmap =
        illustrations.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { illustrations.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale * .5f
        val h = image.height * scale * .5f
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, item: String) {
        val size = minOf(card.height() * .85f, card.width() * .38f)
        piece(context, canvas, item, card.right - size * .55f, card.centerY(), size, 49)
    }

    fun edge(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.2f)
        val frame = RectF(card).apply { inset(inset, inset) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1f)
            color = 0xffb7cbb3.toInt()
        }
        canvas.drawRoundRect(frame, radius - inset, radius - inset, pen)
    }
}
