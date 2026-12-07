package net.ankio.ledger.ui.theme.fifteenth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object TongfuArt {
    private const val ROOT = "web/themes/theme-15/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale / 2f
        val h = image.height * scale / 2f
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun counter(context: Context, canvas: Canvas, bounds: RectF) {
        val width = minOf(bounds.width() * .34f, bounds.height() * .95f)
        piece(context, canvas, "keepers", bounds.right - width * .57f, bounds.centerY(), width, 55)
    }

    fun trim(canvas: Canvas, bounds: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.4f)
        val edge = RectF(bounds).apply { inset(inset, inset) }
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffb59a71.toInt(); style = Paint.Style.STROKE; strokeWidth = dp(.8f)
        }
        canvas.drawRoundRect(edge, radius - inset, radius - inset, p)
    }
}
