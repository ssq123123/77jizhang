package net.ankio.ledger.ui.theme.fortieth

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

internal object MendlAppearance : NativeAppearance {
    override val id = "theme-40"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.MendlConciergeTheme
    override val canvas = 0xfffff8f6.toInt()
    override val systemBar = 0xfff7c9d1.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf7.toInt(), surfaceBorder = 0xffd6b399.toInt(), shadowColor = 0x39513947,
        headerStart = 0xfffad5dc.toInt(), headerEnd = 0xffd8e9f4.toInt(), bookWellBg = 0xffffebd5.toInt(),
        okBadgeBg = 0xff79405e.toInt(), timerStart = 0xffdf9ab1.toInt(), timerEnd = 0xff9d4868.toInt(),
        ink = 0xff362631.toInt(), inkSecondary = 0xff5c4550.toInt(), muted = 0xff79636c.toInt(),
        divider = 0xffecdce0.toInt(), expenseInk = 0xffa33c51.toInt(), incomeInk = 0xff256746.toInt(),
        collapsedPillBg = 0xfff9dee3.toInt(), collapsedPillInk = 0xff80394e.toInt(),
        collapsedIncomeBg = 0xffdff1e8.toInt(), collapsedIncomeInk = 0xff286548.toInt(),
        selectedCatStart = 0xffac587a.toInt(), selectedCatEnd = 0xff793655.toInt(), selectedCatInk = -1,
        wellBg = 0xfff7e9ea.toInt(), wellInk = 0xff694758.toInt(), rippleColor = 0x30a45776,
        bookSelectedBg = 0xffffefd9.toInt(), bookSelectedInk = 0xff784e2e.toInt(), bookSelectedBorder = 0xffd1a46d.toInt(),
        reimburseActiveBg = 0xffe1eef6.toInt(), reimburseActiveInk = 0xff355a71.toInt(),
        reimburseActiveBorder = 0xffadcddd.toInt(), undoBg = 0xfff7e0e6.toInt(), undoInk = 0xff743b53.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(7), dp(4), dp(16), dp(4))
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.headerEnd)).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(MendlArt.bitmap(context, if (loading) "subscriptions" else "plus"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(palette.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = context.resources.displayMetrics.widthPixels - dp(86)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.MendlConciergeAlert))
}

internal object MendlArt {
    const val CATEGORY_DIR = "web/themes/theme-40/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-40/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(name, it) }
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
        val size = minOf(card.width() * .33f, card.height() * .7f)
        piece(context, canvas, name, card.right - size * .66f, card.centerY(), size, 72)
    }

    fun moulding(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val rim = RectF(card)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        var r = radius
        for ((color, width) in listOf(0xffebc4c9.toInt() to 1.7f, 0xffcda56e.toInt() to .8f)) {
            val step = dp(2f)
            rim.inset(step, step)
            r = (r - step).coerceAtLeast(0f)
            p.color = color
            p.strokeWidth = dp(width)
            canvas.drawRoundRect(rim, r, r, p)
        }
    }
}
