package net.ankio.ledger.ui.theme.seventh

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.LruCache
import kotlin.math.min

internal object JourneyWestArt {
    private const val ROOT = "web/themes/theme-7/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val objects = LruCache<String, Bitmap>(4)

    fun bitmap(context: Context, name: String): Bitmap = objects.get(name) ?: context.assets
        .open("$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { objects.put(name, it) }
        }

    fun book(context: Context, canvas: Canvas, x: Float, y: Float, size: Float) {
        val art = bitmap(context, "books")
        val scale = size / maxOf(art.width, art.height)
        val w = art.width * scale / 2
        val h = art.height * scale / 2
        canvas.drawBitmap(art, null, RectF(x - w, y - h, x + w, y + h), Paint(Paint.FILTER_BITMAP_FLAG))
    }

    fun landscape(context: Context, canvas: Canvas, card: RectF) {
        val art = objects.get("mountains") ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/mountains.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 2 }))
                .also { bitmap -> objects.put("mountains", bitmap) }
        }
        val h = card.width() * art.height / art.width
        val target = RectF(card.left, card.top, card.right, card.top + h)
        canvas.drawBitmap(art, null, target, Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = 72 })
    }

    // Two ruled gold edges and a cloud curl sit entirely inside the unused bottom margin.
    fun border(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val edge = RectF(card).apply { inset(dp(2f), dp(2f)) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffc9aa70.toInt()
            style = Paint.Style.STROKE
            strokeWidth = dp(.85f)
            strokeCap = Paint.Cap.ROUND
        }
        val r = (radius - dp(2f)).coerceAtLeast(0f)
        canvas.drawRoundRect(edge, r, r, pen)
        val cx = card.centerX()
        val y = card.bottom - dp(4.4f)
        val width = min(card.width() * .16f, dp(28f))
        val path = Path().apply {
            moveTo(cx - width, y)
            lineTo(cx - dp(5f), y)
            cubicTo(cx - dp(3f), y, cx - dp(3f), y - dp(3f), cx, y - dp(3f))
            cubicTo(cx + dp(4f), y - dp(3f), cx + dp(3f), y, cx + dp(1f), y)
            moveTo(cx + dp(5f), y)
            lineTo(cx + width, y)
        }
        canvas.drawPath(path, pen)
    }
}
