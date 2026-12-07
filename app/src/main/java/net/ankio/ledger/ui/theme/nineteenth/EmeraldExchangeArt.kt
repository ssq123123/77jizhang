package net.ankio.ledger.ui.theme.nineteenth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object EmeraldExchangeArt {
    private const val ROOT = "web/themes/theme-19/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(8)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
        requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
    }

    fun draw(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, opacity: Int = 255) {
        val image = bitmap(context, name)
        val rect = RectF(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2)
        canvas.drawBitmap(image, null, rect, Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = opacity })
    }

    fun landscape(context: Context, canvas: Canvas, card: RectF) {
        val size = minOf(card.width() * .40f, card.height() * .76f)
        draw(context, canvas, "fox", card.right - size * .60f, card.centerY(), size, 55)
    }

    fun seams(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2f)
        val rect = RectF(card).apply { inset(inset, inset) }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(.8f)
            color = 0xffa4c6af.toInt()
        }
        canvas.drawRoundRect(rect, radius - inset, radius - inset, paint)
    }
}

