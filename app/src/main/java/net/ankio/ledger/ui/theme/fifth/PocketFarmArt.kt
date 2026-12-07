package net.ankio.ledger.ui.theme.fifth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object PocketFarmArt {
    const val CATEGORY_DIR = "web/themes/theme-5/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(6)

    fun bitmap(context: Context, sprite: String): Bitmap = cache.get(sprite) ?: context.assets
        .open("web/themes/theme-5/assets/sprites/$sprite.png").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(sprite, it) }
        }

    fun stamp(context: Context, canvas: Canvas, sprite: String, cx: Float, cy: Float, size: Float) {
        val r = size / 2f
        canvas.drawBitmap(bitmap(context, sprite), null, RectF(cx - r, cy - r, cx + r, cy + r), null)
    }

    // The lawn stays in the card margin, outside the amount, chart and touch regions.
    fun field(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val unit = dp(1.45f)
        val base = card.bottom - dp(2.8f)
        val paint = Paint().apply { color = 0xffb3ce80.toInt() }
        var x = card.left + radius * .68f
        var i = 0
        while (x < card.right - radius * .68f) {
            val blade = if (i % 4 == 0) 3 else if (i % 3 == 1) 2 else 1
            canvas.drawRect(x, base - unit * blade, x + unit, base + unit, paint)
            x += unit * 2
            i++
        }
    }
}
