package net.ankio.ledger.ui.theme.yuukacalculator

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
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel
import kotlin.math.roundToInt

internal object YuukaCalculatorAppearance : NativeAppearance {
    override val id = "theme-yuuka-calculator"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.YuukaCalculatorTheme
    override val canvas = 0xffecf5ff.toInt()
    override val systemBar = 0xffc2dcf7.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfff8fbff.toInt(), surfaceBorder = 0xffb6cdea.toInt(), shadowColor = 0x36416592,
        headerStart = 0xffe8f6ff.toInt(), headerEnd = 0xffebeaff.toInt(), bookWellBg = 0xffe4efff.toInt(),
        okBadgeBg = 0xff176e59.toInt(), timerStart = 0xff79dce8.toInt(), timerEnd = 0xffa68fe3.toInt(),
        ink = 0xff18294d.toInt(), inkSecondary = 0xff405579.toInt(), muted = 0xff596b88.toInt(),
        divider = 0xffc9daef.toInt(), expenseInk = 0xffa4234b.toInt(), incomeInk = 0xff176953.toInt(),
        collapsedPillBg = 0xffe3edff.toInt(), collapsedPillInk = 0xff294b96.toInt(),
        collapsedIncomeBg = 0xffdef5ed.toInt(), collapsedIncomeInk = 0xff1a604e.toInt(),
        selectedCatStart = 0xff466fc8.toInt(), selectedCatEnd = 0xff3356ad.toInt(), selectedCatInk = -1,
        wellBg = 0xffedf4fc.toInt(), wellInk = 0xff364c70.toInt(), rippleColor = 0x323273c5,
        bookSelectedBg = 0xffe2efff.toInt(), bookSelectedInk = 0xff2d54a6.toInt(), bookSelectedBorder = 0xff99b9e3.toInt(),
        reimburseActiveBg = 0xffe0f4f2.toInt(), reimburseActiveInk = 0xff27655e.toInt(), reimburseActiveBorder = 0xffa8d5ce.toInt(),
        undoBg = 0xffeeeaff.toInt(), undoInk = 0xff554a87.toInt(),
    )

    private val marks = LruCache<String, Bitmap>(12)
    private fun asset(context: Context, name: String): Bitmap =
        marks.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { marks.put(name, it) }
        }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val instrument = when (surface) {
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.WECHAT_RECOGNITION, NativePanelId.DISABLE_RECOGNITION -> "reader"
                NativePanelId.CSV_IMPORT -> "file-in"
                NativePanelId.DEBUG_CONNECTION -> "signal"
                NativePanelId.DIAGNOSTICS -> "calc"
                NativePanelId.OFFLINE_NOTICE -> "warning"
                NativePanelId.SHAKE_STATUS -> "handset"
                NativePanelId.ABOUT -> "staff-id"
                NativePanelId.LICENSES -> "books"
            }
            content.background = OfficeStationery(asset(context, instrument), context.resources.displayMetrics.density)
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(4), dp(15), dp(4))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(-1, capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(asset(context, if (loading) "reader" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(35), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.YuukaCalculatorAlert))
}

/** The slanted halo and departmental seal are decoration, not children of the panel's scroll or focus tree. */
private class OfficeStationery(private val mark: Bitmap, private val density: Float) : Drawable() {
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val frame = RectF()
    private var opacity = 255

    override fun draw(canvas: Canvas) {
        val scale = minOf(51 * density, bounds.width() * .16f, bounds.height() * .26f) / maxOf(mark.width, mark.height)
        val right = bounds.right - 6 * density
        val bottom = bounds.bottom - 5 * density
        frame.set(right - mark.width * scale, bottom - mark.height * scale, right, bottom)
        pen.style = Paint.Style.STROKE
        pen.strokeWidth = 1.15f * density
        pen.color = 0xff669dd6.toInt()
        pen.alpha = opacity / 3
        val state = canvas.save()
        canvas.rotate(-16f, frame.centerX(), frame.centerY())
        canvas.drawOval(frame.left - 4 * density, frame.centerY() - 6 * density,
            frame.right + 3 * density, frame.centerY() + 6 * density, pen)
        canvas.restoreToCount(state)
        pen.style = Paint.Style.FILL
        pen.color = -1
        pen.alpha = opacity / 5
        canvas.drawBitmap(mark, null, frame, pen)
    }

    override fun setAlpha(alpha: Int) { opacity = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { pen.colorFilter = colorFilter; invalidateSelf() }
    @Deprecated("Required by Drawable") override fun getOpacity() = PixelFormat.TRANSLUCENT
}

