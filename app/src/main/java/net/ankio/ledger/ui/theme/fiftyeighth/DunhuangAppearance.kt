package net.ankio.ledger.ui.theme.fiftyeighth

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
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

internal object DunhuangAppearance : NativeAppearance {
    override val id = "theme-58"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.DunhuangLotusTheme
    override val canvas = 0xfffcf2df.toInt()
    override val systemBar = 0xfff9ebd3.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff8e9.toInt(), surfaceBorder = 0xffcca967.toInt(), shadowColor = 0x365c482c,
        headerStart = 0xfff1dfb3.toInt(), headerEnd = 0xfffaf0da.toInt(), bookWellBg = 0xfff3e5c9.toInt(),
        okBadgeBg = 0xff326f55.toInt(), timerStart = 0xffe8b663.toInt(), timerEnd = 0xffbb5935.toInt(),
        ink = 0xff342a22.toInt(), inkSecondary = 0xff65523f.toInt(), muted = 0xff796750.toInt(),
        divider = 0xffead8b6.toInt(), expenseInk = 0xffa63a27.toInt(), incomeInk = 0xff23654e.toInt(),
        collapsedPillBg = 0xffffe3ce.toInt(), collapsedPillInk = 0xff9b3926.toInt(),
        collapsedIncomeBg = 0xffdcebd4.toInt(), collapsedIncomeInk = 0xff276448.toInt(),
        selectedCatStart = 0xff487f73.toInt(), selectedCatEnd = 0xff2b6558.toInt(), selectedCatInk = -1,
        wellBg = 0xfff3ead9.toInt(), wellInk = 0xff5c4d3b.toInt(), rippleColor = 0x29397a68,
        bookSelectedBg = 0xffe0eddb.toInt(), bookSelectedInk = 0xff295e4b.toInt(), bookSelectedBorder = 0xffa4bfa5.toInt(),
        reimburseActiveBg = 0xffffe7d5.toInt(), reimburseActiveInk = 0xff943a27.toInt(), reimburseActiveBorder = 0xffddb584.toInt(),
        undoBg = 0xfff2e0c4.toInt(), undoInk = 0xff7d5135.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            setPadding(dp(7), dp(4), dp(15), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.surface)).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(DunhuangArt.bitmap(context, if (loading) "deer" else "receipt"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(p.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(86)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.DunhuangLotusAlert))
}

internal object DunhuangArt {
    const val CATEGORY_DIR = "web/themes/theme-58/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-58/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale * .5f
        val h = image.height * scale * .5f
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .34f, card.height() * .72f)
        piece(context, canvas, name, card.right - size * .64f, card.centerY(), size, 66)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.5f)
        val line = RectF(card).apply { inset(inset, inset) }
        val r = (radius - inset).coerceAtLeast(0f)
        canvas.drawRoundRect(line, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xd1bc934d.toInt()
            strokeWidth = dp(.75f)
        })
    }
}
