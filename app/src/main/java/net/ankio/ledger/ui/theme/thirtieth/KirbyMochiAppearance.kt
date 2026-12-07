package net.ankio.ledger.ui.theme.thirtieth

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

internal object KirbyMochiAppearance : NativeAppearance {
    override val id = "theme-30"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.KirbyMochiTheme
    override val canvas = 0xfffffbfd.toInt()
    override val systemBar = 0xffb8e6fe.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbfd.toInt(), surfaceBorder = 0xffe4bdce.toInt(), shadowColor = 0x38664558,
        headerStart = 0xffffd4e4.toInt(), headerEnd = 0xffe0f3ff.toInt(), bookWellBg = 0xffffe8a4.toInt(),
        okBadgeBg = 0xff994569.toInt(), timerStart = 0xffffb7ce.toInt(), timerEnd = 0xffac4d79.toInt(),
        ink = 0xff352935.toInt(), inkSecondary = 0xff594452.toInt(), muted = 0xff75616d.toInt(),
        divider = 0xffeeddE7.toInt(), expenseInk = 0xffab315d.toInt(), incomeInk = 0xff206751.toInt(),
        collapsedPillBg = 0xffffe2ec.toInt(), collapsedPillInk = 0xff8c3155.toInt(),
        collapsedIncomeBg = 0xffe3f6ef.toInt(), collapsedIncomeInk = 0xff306b5a.toInt(),
        selectedCatStart = 0xffc15c83.toInt(), selectedCatEnd = 0xffa53b68.toInt(), selectedCatInk = -1,
        wellBg = 0xfff8edf3.toInt(), wellInk = 0xff664a5d.toInt(), rippleColor = 0x30d77c9e,
        bookSelectedBg = 0xfffff1bf.toInt(), bookSelectedInk = 0xff744c2d.toInt(), bookSelectedBorder = 0xffe5c578.toInt(),
        reimburseActiveBg = 0xffe4f4fa.toInt(), reimburseActiveInk = 0xff365e75.toInt(),
        reimburseActiveBorder = 0xffb8dbed.toInt(), undoBg = 0xffffe2ec.toInt(), undoInk = 0xff863052.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(3), dp(15), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.headerEnd)).apply {
                cornerRadius = dp(25).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(KirbyMochiArt.bitmap(context, if (loading) "journal" else "plus"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(39), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(palette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.KirbyMochiAlert))
}
