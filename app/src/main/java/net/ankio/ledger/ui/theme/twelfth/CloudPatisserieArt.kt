package net.ankio.ledger.ui.theme.twelfth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache
import kotlin.math.ceil

internal object CloudPatisserieArt {
    private const val ROOT = "web/themes/theme-12/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val objects = LruCache<String, Bitmap>(8)

    fun bitmap(context: Context, key: String): Bitmap = objects.get(key)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$key.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { objects.put(key, it) }
        }

    fun draw(context: Context, canvas: Canvas, key: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, key)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale * .5f
        val h = image.height * scale * .5f
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.FILTER_BITMAP_FLAG).also { it.alpha = alpha })
    }

    fun decorate(context: Context, canvas: Canvas, card: RectF, key: String) {
        val piece = minOf(card.height() * .79f, card.width() * .40f)
        draw(context, canvas, key, card.right - piece * .55f, card.centerY() + piece * .07f, piece, 56)
        // The widget renderer clips to its own round rect; the valance stays above its hit targets.
        val drop = minOf(card.height() * .045f, card.width() * .022f)
        val stripe = drop * 2.7f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(ceil(card.width() / stripe).toInt()) { i ->
            paint.color = if (i % 2 == 0) 0xffb9dcf4.toInt() else 0xfffffdfa.toInt()
            val x = card.left + i * stripe
            canvas.drawRoundRect(x, card.top - drop, x + stripe, card.top + drop, drop * .65f, drop * .65f, paint)
        }
    }
}
