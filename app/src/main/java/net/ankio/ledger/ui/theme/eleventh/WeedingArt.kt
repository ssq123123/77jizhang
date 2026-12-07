package net.ankio.ledger.ui.theme.eleventh

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.LruCache

internal object WeedingArt {
    private const val ROOT = "web/themes/theme-11/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val sprites = LruCache<String, Bitmap>(6)

    fun bitmap(context: Context, name: String): Bitmap = sprites.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { input ->
            requireNotNull(BitmapFactory.decodeStream(input)).also { sprites.put(name, it) }
        }

    fun draw(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, opacity: Int = 255) {
        val img = bitmap(context, name)
        val w = width / 2
        val h = w * img.height / img.width
        canvas.drawBitmap(img, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = opacity })
    }

    fun meadow(context: Context, canvas: Canvas, card: RectF) {
        val width = minOf(card.width() * .35f, card.height() * .83f)
        draw(context, canvas, "wages", card.right - width * .58f, card.centerY(), width, 42)
    }

    fun hem(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(1.6f)
        val edge = RectF(card).apply { inset(inset, inset) }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffbacb9c.toInt()
            style = Paint.Style.STROKE
            strokeWidth = dp(.8f)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawRoundRect(edge, radius - inset, radius - inset, paint)
        val y = edge.bottom - dp(.6f)
        val x = edge.centerX()
        val shoots = Path().apply {
            moveTo(x - dp(5f), y)
            quadTo(x - dp(7f), y - dp(4f), x - dp(9f), y - dp(4.8f))
            moveTo(x - dp(1f), y)
            quadTo(x - dp(2f), y - dp(5f), x + dp(.8f), y - dp(7f))
            moveTo(x + dp(2f), y)
            quadTo(x + dp(3f), y - dp(4.5f), x + dp(6f), y - dp(5f))
        }
        paint.color = 0xff8ca867.toInt()
        canvas.drawPath(shoots, paint)
    }
}

