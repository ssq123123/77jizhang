package net.ankio.ledger.ui.theme.twentyninth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object SakuraJournalArt {
    private const val ROOT = "web/themes/theme-29/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
        requireNotNull(BitmapFactory.decodeStream(it)) { "Invalid Sakura artwork: $name" }.also { image -> cache.put(name, image) }
    }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val height = width * image.height / image.width
        val bounds = RectF(cx - width / 2, cy - height / 2, cx + width / 2, cy + height / 2)
        canvas.drawBitmap(image, null, bounds, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }
}
