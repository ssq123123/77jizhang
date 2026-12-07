package net.ankio.ledger.ui.theme.thirteenth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object PokemonCenterArt {
    private const val ROOT = "web/themes/theme-13/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(5)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
        requireNotNull(BitmapFactory.decodeStream(it)).also { value -> cache.put(name, value) }
    }

    fun draw(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, opacity: Int = 255) {
        val half = size * .5f
        val area = RectF(cx - half, cy - half, cx + half, cy + half)
        canvas.drawBitmap(bitmap(context, name), null, area, Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = opacity })
    }

    fun station(context: Context, canvas: Canvas, area: RectF) {
        val size = minOf(area.width() * .43f, area.height() * .88f)
        draw(context, canvas, "recovery", area.right - size * .48f, area.centerY() + size * .10f, size, 40)
    }

    fun trim(canvas: Canvas, area: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(1.5f)
        val edge = RectF(area).apply { inset(inset, inset) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffbbcbd6.toInt()
            style = Paint.Style.STROKE
            strokeWidth = dp(1f)
        }
        canvas.drawRoundRect(edge, radius - inset, radius - inset, pen)
        val cx = edge.centerX()
        val y = edge.bottom - dp(2f)
        pen.style = Paint.Style.FILL
        pen.color = 0xffc63e37.toInt()
        canvas.drawRoundRect(cx - dp(17f), y - dp(1.5f), cx + dp(17f), y + dp(1.5f), dp(1.5f), dp(1.5f), pen)
        pen.color = 0xff36bed0.toInt()
        for (side in listOf(-1, 1)) {
            val x = cx + side * edge.width() * .32f
            canvas.drawRoundRect(x - dp(7f), y - dp(1f), x + dp(7f), y + dp(1f), dp(1f), dp(1f), pen)
        }
    }
}
