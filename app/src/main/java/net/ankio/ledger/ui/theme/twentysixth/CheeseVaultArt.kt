package net.ankio.ledger.ui.theme.twentysixth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object CheeseVaultArt {
    private const val ROOT = "web/themes/theme-26/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val props = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap =
        props.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { input ->
            requireNotNull(BitmapFactory.decodeStream(input)).also { props.put(name, it) }
        }

    fun draw(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val height = width * image.height / image.width
        canvas.drawBitmap(image, null, RectF(cx - width / 2, cy - height / 2, cx + width / 2, cy + height / 2),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }
}
