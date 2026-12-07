package net.ankio.ledger.ui.theme.ninth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.LruCache

internal object BeikaOfficeArt {
    private const val ROOT = "web/themes/theme-9/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val objects = LruCache<String, Bitmap>(4)

    fun bitmap(context: Context, name: String): Bitmap = objects.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
        requireNotNull(BitmapFactory.decodeStream(it)).also { image -> objects.put(name, image) }
    }

    fun book(context: Context, canvas: Canvas, x: Float, y: Float, size: Float) {
        val h = size / 2
        canvas.drawBitmap(bitmap(context, "dossier"), null, RectF(x - h, y - h, x + h, y + h), Paint(Paint.FILTER_BITMAP_FLAG))
    }

    // A double file-cover edge and a ribbon tab leave the widget's amounts and hit targets clear.
    fun binding(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(1.7f)
        val edge = RectF(card).apply { inset(inset, inset) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xff7894af.toInt()
            style = Paint.Style.STROKE
            strokeWidth = dp(1.1f)
        }
        canvas.drawRoundRect(edge, radius - inset, radius - inset, pen)
        edge.inset(dp(1.8f), dp(1.8f))
        pen.color = 0x506784a3
        pen.strokeWidth = dp(.65f)
        canvas.drawRoundRect(edge, radius - inset - dp(1.8f), radius - inset - dp(1.8f), pen)
        val x = card.right - radius - dp(13f)
        val y = card.top + inset
        val ribbon = Path().apply {
            moveTo(x, y); rLineTo(dp(6f), 0f); rLineTo(0f, dp(7.2f))
            rLineTo(-dp(3f), -dp(2.2f)); rLineTo(-dp(3f), dp(2.2f)); close()
        }
        pen.style = Paint.Style.FILL
        pen.color = 0xffbd3f32.toInt()
        canvas.drawPath(ribbon, pen)
    }
}
