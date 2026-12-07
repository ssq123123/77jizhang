package net.ankio.ledger.ui.theme.thirtysixth

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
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

internal object StarryPaydayAppearance : NativeAppearance {
    override val id = "theme-36"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.StarryPaydayTheme
    override val canvas = 0xfffffbf7.toInt()
    override val systemBar = canvas
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdfb.toInt(), surfaceBorder = 0xffbfabb4.toInt(), shadowColor = 0x363c2b37,
        headerStart = 0xffffe0eb.toInt(), headerEnd = 0xffe8f4ff.toInt(), bookWellBg = 0xffffedb9.toInt(),
        okBadgeBg = 0xff267757.toInt(), timerStart = 0xffe579a6.toInt(), timerEnd = 0xffae3559.toInt(),
        ink = 0xff282530.toInt(), inkSecondary = 0xff514953.toInt(), muted = 0xff72636c.toInt(),
        divider = 0xffdbcdd2.toInt(), expenseInk = 0xff9f304b.toInt(), incomeInk = 0xff206c50.toInt(),
        collapsedPillBg = 0xffffe3eb.toInt(), collapsedPillInk = 0xff8c2949.toInt(),
        collapsedIncomeBg = 0xffe0f5e9.toInt(), collapsedIncomeInk = 0xff246a50.toInt(),
        selectedCatStart = 0xffbd4063.toInt(), selectedCatEnd = 0xffa12e53.toInt(), selectedCatInk = -1,
        wellBg = 0xfff7eff1.toInt(), wellInk = 0xff544653.toInt(), rippleColor = 0x30dc71a0,
        bookSelectedBg = 0xffffebcc.toInt(), bookSelectedInk = 0xff764c22.toInt(), bookSelectedBorder = 0xffd5b26c.toInt(),
        reimburseActiveBg = 0xffe5f2ff.toInt(), reimburseActiveInk = 0xff305d84.toInt(),
        reimburseActiveBorder = 0xff9ebedc.toInt(), undoBg = 0xffffe6ed.toInt(), undoInk = 0xff8d294a.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(3), dp(14), dp(3))
            minimumHeight = dp(44)
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.surface)).apply {
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder, dp(4).toFloat(), dp(2).toFloat())
            }
            elevation = dp(3).toFloat()
            addView(ImageView(context).apply {
                setImageBitmap(StarryArt.bitmap(context, if (loading) "stats" else "aa"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = context.resources.displayMetrics.widthPixels - dp(86)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }
    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.StarryPaydayAlert))
}

