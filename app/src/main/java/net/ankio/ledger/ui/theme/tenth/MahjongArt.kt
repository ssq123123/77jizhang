package net.ankio.ledger.ui.theme.tenth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object MahjongArt {
    private const val ROOT = "web/themes/theme-10/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val objects = LruCache<String, Bitmap>(5)

    fun bitmap(context: Context, name: String): Bitmap = objects.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
        requireNotNull(BitmapFactory.decodeStream(it)).also { value -> objects.put(name, value) }
    }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float) {
        val img = bitmap(context, name)
        val h = size / 2f * img.height / img.width
        canvas.drawBitmap(img, null, RectF(cx - size / 2f, cy - h, cx + size / 2f, cy + h), Paint(Paint.FILTER_BITMAP_FLAG))
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF) {
        val image = bitmap(context, "rack")
        val width = minOf(card.width() * .44f, card.height() * .96f)
        val height = width * image.height / image.width
        val x = card.right - width * .14f
        val y = card.centerY() + height * .08f
        val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = 43 }
        canvas.drawBitmap(image, null, RectF(x - width, y - height / 2, x, y + height / 2), paint)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val edge = RectF(card).apply { inset(dp(2f), dp(2f)) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffb79961.toInt()
            style = Paint.Style.STROKE
            strokeWidth = dp(1.15f)
        }
        canvas.drawRoundRect(edge, radius - dp(2f), radius - dp(2f), pen)
        // A run of green tile backs on the lower rail, outside the rows and hit targets.
        pen.style = Paint.Style.FILL
        val width = dp(6f)
        val start = card.centerX() - width * 3f
        repeat(6) {
            val x = start + width * it
            pen.color = 0xff3c734c.toInt()
            canvas.drawRoundRect(x, edge.bottom - dp(3.4f), x + width - dp(.65f), edge.bottom - dp(.2f), dp(.8f), dp(.8f), pen)
            pen.color = 0xffe6d298.toInt()
            canvas.drawRect(x + dp(.6f), edge.bottom - dp(1.4f), x + width - dp(1.25f), edge.bottom - dp(.55f), pen)
        }
    }
}
