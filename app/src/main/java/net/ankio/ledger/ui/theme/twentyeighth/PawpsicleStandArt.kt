package net.ankio.ledger.ui.theme.twentyeighth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object PawpsicleStandArt {
    private const val ROOT = "web/themes/theme-28/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)) { "Unreadable pawpsicle asset: $name" }
                .also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale / 2
        val h = image.height * scale / 2
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).also { it.alpha = alpha })
    }
}
