package net.ankio.ledger.ui.theme.twentythird

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.LruCache

internal object B612Art {
    private const val ROOT = "web/themes/theme-23/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    private fun read(context: Context, path: String): Bitmap = cache.get(path) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/$path").use {
        requireNotNull(BitmapFactory.decodeStream(it)).also { bmp -> cache.put(path, bmp) }
    }

    fun bitmap(context: Context, name: String) = read(context, "objects/$name.webp")

    fun piece(context: Context, canvas: Canvas, name: String, x: Float, y: Float, size: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val img = when (name) {
            "camera", "voice" -> read(context, "category-icons/" + (if (name == "camera") "photography" else "karaoke") + ".png")
            else -> bitmap(context, name)
        }
        val r = size * .5f
        canvas.drawBitmap(img, null, RectF(x - r, y - r, x + r, y + r), paint)
        if (name == "star") {
            paint.color = 0xff244866.toInt()
            paint.strokeWidth = size * .074f
            paint.strokeCap = Paint.Cap.ROUND
            val arm = size * .16f
            canvas.drawLine(x - arm, y, x + arm, y, paint)
            canvas.drawLine(x, y - arm, x, y + arm, paint)
        }
    }

    fun paper(context: Context, canvas: Canvas, card: RectF, radius: Float) {
        val save = canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(card, radius, radius, Path.Direction.CW) })
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(read(context, "stationery.webp"), null, card, paint)
        val size = minOf(card.width() * .28f, card.height() * .65f)
        val x = card.right - size * .74f
        val y = card.centerY()
        paint.alpha = 75
        canvas.drawBitmap(bitmap(context, "fox"), null, RectF(x-size/2, y-size/2, x+size/2, y+size/2), paint)
        canvas.restoreToCount(save)
    }
}

