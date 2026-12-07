package net.ankio.ledger.ui.theme.twentieth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache
import kotlin.math.ceil

internal object WorldBankArt {
    private const val ROOT = "web/themes/theme-20/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val pieces = LruCache<String, Bitmap>(10)
    private val spaces = intArrayOf(0xffed9985.toInt(), 0xffffcd64.toInt(), 0xff86cfaa.toInt(), 0xff8bc8ef.toInt(), 0xffc3a9db.toInt(), 0xfff2aac2.toInt())

    fun bitmap(context: Context, name: String): Bitmap = pieces.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { pieces.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, x: Float, y: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val height = width * image.height / image.width
        val target = RectF(x - width / 2, y - height / 2, x + width / 2, y + height / 2)
        canvas.drawBitmap(image, null, target, Paint(Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun background(context: Context, canvas: Canvas, card: RectF, name: String) {
        val width = minOf(card.width() * .37f, card.height() * .72f)
        piece(context, canvas, name, card.right - width * .54f, card.centerY(), width, 48)
    }

    fun lane(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val left = card.left + radius * .75f
        val right = card.right - radius * .75f
        val count = ceil((right - left) / dp(15f)).toInt().coerceAtLeast(1)
        val stride = (right - left) / count
        val y = card.bottom - dp(4.8f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(count) { i ->
            val x = left + i * stride
            paint.color = spaces[i % spaces.size]
            canvas.drawRoundRect(x, y, x + stride - dp(.7f), y + dp(2.6f), dp(1f), dp(1f), paint)
        }
    }
}
