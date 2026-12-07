package net.ankio.ledger.ui.theme.eighteenth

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

internal object HyruleAppearance : NativeAppearance {
    override val id = "theme-18"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.HyruleRupeesTheme
    override val canvas = 0xfffaf7eb.toInt()
    override val systemBar = 0xffc3e8f2.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf1.toInt(), surfaceBorder = 0xffbba268.toInt(), shadowColor = 0x33344533,
        headerStart = 0xffd6edf0.toInt(), headerEnd = 0xfffff3d8.toInt(), bookWellBg = 0xfff3ecd8.toInt(),
        okBadgeBg = 0xff376d3e.toInt(), timerStart = 0xff74aa65.toInt(), timerEnd = 0xff2d7449.toInt(),
        ink = 0xff282b24.toInt(), inkSecondary = 0xff514d40.toInt(), muted = 0xff696759.toInt(),
        divider = 0xffdfd5bd.toInt(), expenseInk = 0xffa23d25.toInt(), incomeInk = 0xff24603d.toInt(),
        collapsedPillBg = 0xffffebdc.toInt(), collapsedPillInk = 0xffa13c23.toInt(),
        collapsedIncomeBg = 0xffdff1dc.toInt(), collapsedIncomeInk = 0xff24603d.toInt(),
        selectedCatStart = 0xff407c49.toInt(), selectedCatEnd = 0xff245f40.toInt(), selectedCatInk = -1,
        wellBg = 0xffefeee2.toInt(), wellInk = 0xff3e5042.toInt(), rippleColor = 0x30376d48,
        bookSelectedBg = 0xffe1eddd.toInt(), bookSelectedInk = 0xff275e3e.toInt(), bookSelectedBorder = 0xffacbf96.toInt(),
        reimburseActiveBg = 0xffffe7d6.toInt(), reimburseActiveInk = 0xff8d3b22.toInt(),
        reimburseActiveBorder = 0xffddb698.toInt(), undoBg = 0xffe4eef0.toInt(), undoInk = 0xff25596f.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val colors = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(4), dp(14), dp(4)); minimumHeight = dp(43)
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(colors.headerStart, colors.surface)).apply {
                cornerRadius = dp(18).toFloat(); setStroke(dp(1), colors.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(HyruleArt.bitmap(context, if (loading) "slate" else "books"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(35), dp(32)))
            addView(TextView(context).apply {
                text = message; textSize = 14f; setTextColor(colors.ink); setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(84)
                setSingleLine(); ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.HyruleRupeesAlert))
}
