package net.ankio.ledger.ui.theme.fourteenth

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

internal object MarigoldAppearance : NativeAppearance {
    override val id = "theme-14"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.MarigoldYardTheme
    override val systemBar = 0xffa2cef0.toInt()
    override val canvas = 0xfff9f8e9.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbed.toInt(), surfaceBorder = 0xffbaaa6b.toInt(), shadowColor = 0x383c4721,
        headerStart = 0xffe4efc3.toInt(), headerEnd = 0xfffff1ce.toInt(), bookWellBg = 0xfff5edc9.toInt(),
        okBadgeBg = 0xff457527.toInt(), timerStart = 0xff8db44a.toInt(), timerEnd = 0xff487629.toInt(),
        ink = 0xff352c1c.toInt(), inkSecondary = 0xff534833.toInt(), muted = 0xff70674f.toInt(),
        divider = 0xffdedabb.toInt(), expenseInk = 0xffb94120.toInt(), incomeInk = 0xff3a6d30.toInt(),
        collapsedPillBg = 0xffffe7d4.toInt(), collapsedPillInk = 0xffa43b20.toInt(),
        collapsedIncomeBg = 0xffe6f1cf.toInt(), collapsedIncomeInk = 0xff38642a.toInt(),
        selectedCatStart = 0xff699840.toInt(), selectedCatEnd = 0xff3c702a.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2f0d9.toInt(), wellInk = 0xff4b5530.toInt(), rippleColor = 0x30557f38,
        bookSelectedBg = 0xffe5efc9.toInt(), bookSelectedInk = 0xff385e26.toInt(), bookSelectedBorder = 0xffaec181.toInt(),
        reimburseActiveBg = 0xffffe8d3.toInt(), reimburseActiveInk = 0xff953f21.toInt(),
        reimburseActiveBorder = 0xffdca67a.toInt(), undoBg = 0xffffe7d6.toInt(), undoInk = 0xff953d24.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val colors = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(3), dp(14), dp(3))
            minimumHeight = dp(42)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(colors.headerStart, colors.surface)).apply {
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), colors.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(MarigoldArt.bitmap(context, if (loading) "flower" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(36), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(colors.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.MarigoldYardAlert))
}
