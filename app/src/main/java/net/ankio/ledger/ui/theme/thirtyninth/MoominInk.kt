package net.ankio.ledger.ui.theme.thirtyninth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache

internal object MoominInk {
    private const val ROOT = "web/themes/theme-39/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String,Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { bmp -> cache.put(name,bmp) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, width: Float, alpha: Int = 255) {
        val bmp = bitmap(context, name)
        val h = width * bmp.height / bmp.width
        val dst = RectF(cx-width/2f,cy-h/2f,cx+width/2f,cy+h/2f)
        canvas.drawBitmap(bmp, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha=alpha })
    }

    fun wash(context: Context, canvas: Canvas, card: RectF, name: String) {
        val w = minOf(card.width() * .31f,card.height() * .53f)
        piece(context,canvas,name,card.right-w*.68f,card.bottom-w*.64f,w,58)
    }

    fun edge(context: Context, canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2f)
        val rim = RectF(card).apply { inset(inset,inset) }
        canvas.drawRoundRect(rim,radius-inset,radius-inset,Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color=0xffc4cfbf.toInt()
            style=Paint.Style.STROKE
            strokeWidth=dp(.85f)
        })
        piece(context,canvas,"berries",card.right-radius-dp(9f),card.top+dp(7f),dp(11f))
    }
}
