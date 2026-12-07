package net.ankio.ledger.ui.theme.fortyfirst

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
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

internal object TangerineAppearance : NativeAppearance {
    override val id = "theme-41"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.TangerineTreasuryTheme
    override val canvas = 0xfffffaf0.toInt()
    override val systemBar = 0xff94d2ee.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf6.toInt(), surfaceBorder = 0xffbd9664.toInt(), shadowColor = 0x38364e55,
        headerStart = 0xffdceff3.toInt(), headerEnd = 0xffffdfab.toInt(), bookWellBg = 0xffffedcf.toInt(),
        okBadgeBg = 0xff296551.toInt(), timerStart = 0xffffac38.toInt(), timerEnd = 0xffc34d14.toInt(),
        ink = 0xff213742.toInt(), inkSecondary = 0xff54493d.toInt(), muted = 0xff6d6155.toInt(),
        divider = 0xffe8dbc7.toInt(), expenseInk = 0xffad4015.toInt(), incomeInk = 0xff28674d.toInt(),
        collapsedPillBg = 0xffffebcd.toInt(), collapsedPillInk = 0xff86400f.toInt(),
        collapsedIncomeBg = 0xffe0f3eb.toInt(), collapsedIncomeInk = 0xff25634a.toInt(),
        selectedCatStart = 0xffc45818.toInt(), selectedCatEnd = 0xffa84112.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4ecdc.toInt(), wellInk = 0xff61462e.toInt(), rippleColor = 0x2bba5114,
        bookSelectedBg = 0xffffedc8.toInt(), bookSelectedInk = 0xff754919.toInt(), bookSelectedBorder = 0xffcda467.toInt(),
        reimburseActiveBg = 0xffdfedf5.toInt(), reimburseActiveInk = 0xff245773.toInt(),
        reimburseActiveBorder = 0xff9ebfc8.toInt(), undoBg = 0xffeedfe9.toInt(), undoInk = 0xff674b73.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            setPadding(dp(6), dp(3), dp(15), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(
                capsulePalette.headerStart, capsulePalette.surface, capsulePalette.bookWellBg,
            )).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(TangerineArt.bitmap(context, if (loading) "subscriptions" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(36)))
            addView(TextView(context).apply {
                text = message
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = context.resources.displayMetrics.widthPixels - dp(85)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.TangerineTreasuryAlert))
}

internal object TangerineArt {
    private const val ROOT = "web/themes/theme-41/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val art = bitmap(context, name)
        val halfScale = size / (2f * maxOf(art.width, art.height))
        val w = art.width * halfScale
        val h = art.height * halfScale
        canvas.drawBitmap(art, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .34f, card.height() * .72f)
        piece(context, canvas, name, card.right - size * .65f, card.centerY(), size, 66)
    }

    fun rope(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val edge = RectF(card).apply { inset(dp(2.2f), dp(2.2f)) }
        val r = (radius - dp(2.2f)).coerceAtLeast(0f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        p.strokeWidth = dp(2.3f)
        p.color = 0xffbc915d.toInt()
        canvas.drawRoundRect(edge, r, r, p)
        p.strokeWidth = dp(1.5f)
        p.color = 0xffffe5b4.toInt()
        p.pathEffect = DashPathEffect(floatArrayOf(dp(2.6f), dp(1.7f)), 0f)
        canvas.drawRoundRect(edge, r, r, p)
    }
}
