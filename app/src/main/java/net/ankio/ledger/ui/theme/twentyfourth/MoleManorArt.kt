package net.ankio.ledger.ui.theme.twentyfourth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object MoleManorArt {
    private const val ROOT = "web/themes/theme-24/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(9)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val height = width * image.height / image.width
        val bounds = RectF(cx - width / 2, cy - height / 2, cx + width / 2, cy + height / 2)
        canvas.drawBitmap(image, null, bounds, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun backdrop(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .33f, card.height() * .67f)
        piece(context, canvas, name, card.right - size * .65f, card.centerY(), size, 63)
    }

    fun awning(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val height = minOf(dp(7f), card.height() * .07f)
        val width = minOf(dp(13f), card.width() * .063f)
        val right = card.right - radius * .83f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(6) { i ->
            paint.color = if (i % 2 == 0) 0xffed7954.toInt() else 0xffffedcd.toInt()
            val x = right - (i + 1) * width
            canvas.drawRoundRect(x, card.top + dp(1.3f), x + width, card.top + height, height * .34f, height * .34f, paint)
        }
    }
}
