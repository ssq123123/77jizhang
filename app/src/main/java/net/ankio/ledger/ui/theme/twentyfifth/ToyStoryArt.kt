package net.ankio.ledger.ui.theme.twentyfifth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object ToyStoryArt {
    const val CATEGORY_DIR = "web/themes/theme-25/assets/category-icons"
    private const val OBJECTS = "web/themes/theme-25/assets/objects"
    private val pieces = LruCache<String, Bitmap>(12)
    private val sharedCategory = Regex("^/$CATEGORY_DIR/([a-z0-9-]+)\\.png$")

    // Shared page templates name their category resources as PNG; this pack ships WebP only.
    fun webCategory(path: String?): String? = path?.let(sharedCategory::matchEntire)?.let {
        "/$CATEGORY_DIR/${it.groupValues[1]}.webp"
    }

    fun bitmap(context: Context, name: String): Bitmap = pieces.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$OBJECTS/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { pieces.put(name, it) }
        }

    fun draw(context: Context, canvas: Canvas, key: String, cx: Float, cy: Float, width: Float, alpha: Int = 255) {
        val image = bitmap(context, key)
        val h = width * image.height / image.width
        val box = RectF(cx - width / 2, cy - h / 2, cx + width / 2, cy + h / 2)
        canvas.drawBitmap(image, null, box, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }
}
