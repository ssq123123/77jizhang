package net.ankio.ledger.ui.theme.thirtysecond

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object MoonLabArt {
    private const val ROOT = "web/themes/theme-32/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val props = LruCache<String, Bitmap>(9)

    fun bitmap(context: Context, name: String): Bitmap =
        props.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { props.put(name, it) }
        }

    fun draw(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, opacity: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val dx = image.width * scale * .5f
        val dy = image.height * scale * .5f
        canvas.drawBitmap(image, null, RectF(cx-dx, cy-dy, cx+dx, cy+dy),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = opacity })
    }

    fun plate(context: Context, canvas: Canvas, rect: RectF, instrument: String) {
        val size = minOf(rect.width() * .32f, rect.height() * .66f)
        draw(context, canvas, instrument, rect.right - size * .7f, rect.centerY(), size, 60)
    }

    fun rim(canvas: Canvas, rect: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2f)
        val rim = RectF(rect).apply { inset(inset, inset) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffaab8c7.toInt()
            strokeWidth = dp(.8f)
            style = Paint.Style.STROKE
        }
        canvas.drawRoundRect(rim, radius-inset, radius-inset, pen)
        pen.style = Paint.Style.FILL
        pen.color = 0xffebbc46.toInt()
        val seam = RectF(rect.centerX()-dp(11f), rect.bottom-dp(4f), rect.centerX()+dp(11f), rect.bottom-dp(2.5f))
        canvas.drawRoundRect(seam, dp(1f), dp(1f), pen)
    }
}
