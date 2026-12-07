package net.ankio.ledger.ui.theme.eighth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.LruCache

internal object RiftShopArt {
    const val CATEGORY_DIR = "web/themes/theme-8/assets/category-icons"
    private val bitmaps = LruCache<String, Bitmap>(4)

    fun bitmap(context: Context, item: String): Bitmap = bitmaps.get(item) ?: context.assets
        .open("web/themes/theme-8/assets/items/$item.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { bitmaps.put(item, it) }
        }

    fun book(context: Context, canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val half = size * .5f
        canvas.drawBitmap(bitmap(context, "ledger"), null, RectF(cx-half, cy-half, cx+half, cy+half),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }

    // The etched edge and four brass rivets stay outside the existing text and tap regions.
    fun fittings(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.2f)
        val border = RectF(card).apply { inset(inset, inset) }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(.9f)
            color = 0xffad9056.toInt()
        }
        canvas.drawRoundRect(border, radius-inset, radius-inset, paint)
        paint.style = Paint.Style.FILL
        val half = dp(2.1f)
        val gem = Path()
        for (cx in listOf(card.left+radius, card.right-radius)) {
            for (cy in listOf(border.top, border.bottom)) {
                gem.rewind()
                gem.moveTo(cx-half*1.6f, cy)
                gem.lineTo(cx, cy-half)
                gem.lineTo(cx+half*1.6f, cy)
                gem.lineTo(cx, cy+half)
                gem.close()
                canvas.drawPath(gem, paint)
            }
        }
    }
}
