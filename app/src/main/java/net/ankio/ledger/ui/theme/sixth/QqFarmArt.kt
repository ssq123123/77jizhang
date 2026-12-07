package net.ankio.ledger.ui.theme.sixth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object QqFarmArt {
    private const val ROOT = "web/themes/theme-6/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val objects = LruCache<String, Bitmap>(5)
    private val sampler = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    fun objectBitmap(context: Context, id: String): Bitmap = objects.get(id) ?: context.assets
        .open("$ROOT/objects/$id.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { objects.put(id, it) }
        }

    fun stamp(context: Context, canvas: Canvas, id: String, cx: Float, cy: Float, size: Float) {
        val r = size / 2f
        canvas.drawBitmap(objectBitmap(context, id), null, RectF(cx - r, cy - r, cx + r, cy + r), sampler)
    }

    // Paint only the free lower margin; widget actions, amounts and touch regions remain unchanged.
    fun seedlings(canvas: Canvas, bounds: RectF, radius: Float, dp: (Float) -> Float) {
        val leaf = Paint(Paint.ANTI_ALIAS_FLAG)
        val y = bounds.bottom - dp(4.5f)
        var x = bounds.left + radius
        while (x < bounds.right - radius) {
            leaf.color = 0xffb6c989.toInt()
            canvas.drawOval(x - dp(3.5f), y - dp(1.9f), x, y, leaf)
            leaf.color = 0xff8aa965.toInt()
            canvas.drawOval(x, y - dp(3.1f), x + dp(2.9f), y - dp(.5f), leaf)
            leaf.color = 0xffd4b380.toInt()
            canvas.drawOval(x - dp(2.5f), y, x + dp(2.7f), y + dp(1.2f), leaf)
            x += dp(21f)
        }
    }
}
