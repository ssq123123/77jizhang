package net.ankio.ledger.ui.theme.wisteriacharcoalledger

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

internal object WisteriaCharcoalLedgerAppearance : NativeAppearance {
    override val id = "theme-wisteria-charcoal-ledger"
    override val windowStyle = R.style.WisteriaCharcoalLedgerTheme
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffcf5f6.toInt()
    override val systemBar = 0xfff4e2ee.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf9.toInt(), surfaceBorder = 0xffbc9eb6.toInt(), shadowColor = 0x384d354a,
        headerStart = 0xffeee1f0.toInt(), headerEnd = 0xfffff1e9.toInt(), bookWellBg = 0xffe2eee6.toInt(),
        okBadgeBg = 0xff356349.toInt(), timerStart = 0xffffaa5d.toInt(), timerEnd = 0xffb13b28.toInt(),
        ink = 0xff32282b.toInt(), inkSecondary = 0xff53444c.toInt(), muted = 0xff685762.toInt(),
        divider = 0xffe9dbe1.toInt(), expenseInk = 0xffa33525.toInt(), incomeInk = 0xff286344.toInt(),
        collapsedPillBg = 0xffffe6d9.toInt(), collapsedPillInk = 0xff953928.toInt(),
        collapsedIncomeBg = 0xffe1efe6.toInt(), collapsedIncomeInk = 0xff2d613f.toInt(),
        selectedCatStart = 0xff735278.toInt(), selectedCatEnd = 0xff54375d.toInt(), selectedCatInk = -1,
        wellBg = 0xfff6eef2.toInt(), wellInk = 0xff4c3b47.toInt(), rippleColor = 0x307c567e,
        bookSelectedBg = 0xffdfede3.toInt(), bookSelectedInk = 0xff315d45.toInt(), bookSelectedBorder = 0xff9cb4a2.toInt(),
        reimburseActiveBg = 0xffffeadb.toInt(), reimburseActiveInk = 0xff973b25.toInt(), reimburseActiveBorder = 0xffdaac91.toInt(),
        undoBg = 0xffeee3ef.toInt(), undoInk = 0xff66466c.toInt()
    )
    private val crests = LruCache<String, Bitmap>(8)

    private fun crest(context: Context, name: String): Bitmap =
        crests.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { bitmap -> crests.put(name, bitmap) }
        }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val mark = when (surface) {
                NativePanelId.PRIVACY -> "privacy-shield"
                NativePanelId.CSV_IMPORT -> "installment"
                NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "subscriptions"
                NativePanelId.DISABLE_RECOGNITION, NativePanelId.WECHAT_RECOGNITION -> "reimburse"
                NativePanelId.SHAKE_STATUS -> "objects/widget-voice"
                NativePanelId.ABOUT, NativePanelId.LICENSES -> "books"
                NativePanelId.OFFLINE_NOTICE -> "cooling"
            }
            content.background = HaoriBinding(crest(context, mark), context.resources.displayMetrics.density)
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(5), dp(3), dp(14), dp(3))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.headerEnd)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(crest(context, if (loading) "reimburse" else "books"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(35), dp(35)))
            addView(TextView(context).apply {
                text = message
                setTextColor(p.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = context.resources.displayMetrics.widthPixels - dp(84)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.WisteriaCharcoalLedgerAlert))
}

/** A two-column ichimatsu binding in the panel's existing gutter; never a touch target. */
private class HaoriBinding(private val mark: Bitmap, private val density: Float) : Drawable() {
    private val brush = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val target = RectF()
    private var opacity = 255
    override fun draw(canvas: Canvas) {
        val cell = 3.5f * density
        val start = bounds.left + 4f * density
        var y = bounds.top.toFloat()
        var alternate = false
        while (y < bounds.bottom) {
            for (col in 0..1) {
                brush.color = if ((col == 1) == alternate) 0xff385448.toInt() else 0xff87b49e.toInt()
                brush.alpha = (opacity * .56f).toInt()
                canvas.drawRect(start + col * cell, y, start + (col + 1) * cell, minOf(y + cell, bounds.bottom.toFloat()), brush)
            }
            y += cell
            alternate = !alternate
        }
        val scale = minOf(44f * density, bounds.width() * .16f, bounds.height() * .25f) / maxOf(mark.width, mark.height)
        val right = bounds.right - 4f * density
        val bottom = bounds.bottom - 3f * density
        target.set(right - mark.width * scale, bottom - mark.height * scale, right, bottom)
        brush.alpha = opacity / 6
        canvas.drawBitmap(mark, null, target, brush)
    }
    override fun setAlpha(alpha: Int) { opacity = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { brush.colorFilter = colorFilter; invalidateSelf() }
    @Deprecated("Required by Drawable") override fun getOpacity() = PixelFormat.TRANSLUCENT
}
