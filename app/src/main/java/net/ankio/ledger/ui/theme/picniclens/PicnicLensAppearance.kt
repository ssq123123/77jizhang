package net.ankio.ledger.ui.theme.picniclens

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.LruCache
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel

internal object PicnicLensAppearance : NativeAppearance {
    override val id = "theme-picnic-lens"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xffffefea.toInt()
    override val systemBar = 0xfffff2ed.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.PicnicLensAppTheme
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff9f2.toInt(), surfaceBorder = 0xffdca4b2.toInt(), shadowColor = 0x386c3c4a,
        headerStart = 0xfff9d8df.toInt(), headerEnd = 0xffffefdd.toInt(), bookWellBg = 0xfff7e7ed.toInt(),
        okBadgeBg = 0xff42765b.toInt(), timerStart = 0xffcb7d99.toInt(), timerEnd = 0xff9c608b.toInt(),
        ink = 0xff3e2a2d.toInt(), inkSecondary = 0xff604950.toInt(), muted = 0xff775e63.toInt(),
        divider = 0xffebd3cd.toInt(), expenseInk = 0xffa8444c.toInt(), incomeInk = 0xff2d674c.toInt(),
        collapsedPillBg = 0xffffe1db.toInt(), collapsedPillInk = 0xff91394b.toInt(),
        collapsedIncomeBg = 0xffddefdf.toInt(), collapsedIncomeInk = 0xff2e6249.toInt(),
        selectedCatStart = 0xff965878.toInt(), selectedCatEnd = 0xff774762.toInt(), selectedCatInk = -1,
        wellBg = 0xfffbefe9.toInt(), wellInk = 0xff634a48.toInt(), rippleColor = 0x2d9b5870,
        bookSelectedBg = 0xffeee0f0.toInt(), bookSelectedInk = 0xff6e467c.toInt(), bookSelectedBorder = 0xffc3a1cc.toInt(),
        reimburseActiveBg = 0xffffead1.toInt(), reimburseActiveInk = 0xff805529.toInt(), reimburseActiveBorder = 0xffdeb98d.toInt(),
        undoBg = 0xfff8dce6.toInt(), undoInk = 0xff834459.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).also {
            it.content.background = EmbroideredHem(context)
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(42)
            setPadding(dp(7), dp(3), dp(15), dp(3))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(p.headerStart, p.surface)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), p.surfaceBorder, dp(3).toFloat(), dp(2).toFloat())
            }
            addView(ImageView(context).apply {
                setImageBitmap(PicnicLensArt.bitmap(context, if (loading) "detective" else "floral-stamp"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(39), dp(36)))
            addView(TextView(context).apply {
                text = message
                setTextColor(p.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = context.resources.displayMetrics.widthPixels - dp(88)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PicnicLensAlert))
}

internal object PicnicLensArt {
    const val CATEGORY_DIR = "web/themes/theme-picnic-lens/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(8)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-picnic-lens/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }
}

/** A selvage in the panel's existing gutter, underneath (never over) the native controls. */
private class EmbroideredHem(context: Context) : Drawable() {
    private val density = context.resources.displayMetrics.density
    private val thread = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x94d798a7.toInt(); strokeWidth = density }
    private val flower = PicnicLensArt.bitmap(context, "orchid")
    private val boundsF = RectF()
    private val fabric = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 150 }

    override fun draw(canvas: Canvas) {
        val x = bounds.left + 7 * density
        var y = bounds.top + 8 * density
        while (y + 4 * density < bounds.bottom) {
            canvas.drawLine(x, y, x, y + 3 * density, thread)
            y += 7 * density
        }
        val size = 14 * density
        boundsF.set(x - 3 * density, bounds.top.toFloat(), x - 3 * density + size, bounds.top + size)
        canvas.drawBitmap(flower, null, boundsF, fabric)
    }

    override fun setAlpha(alpha: Int) { thread.alpha = alpha * 148 / 255; fabric.alpha = alpha * 150 / 255; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { thread.colorFilter = colorFilter; fabric.colorFilter = colorFilter; invalidateSelf() }
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
