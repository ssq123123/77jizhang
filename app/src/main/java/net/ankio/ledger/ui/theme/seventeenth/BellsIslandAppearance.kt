package net.ankio.ledger.ui.theme.seventeenth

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

internal object BellsIslandAppearance : NativeAppearance {
    override val id = "theme-17"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.BellsIslandTheme
    override val canvas = 0xfff8faf3.toInt()
    override val systemBar = 0xffb6dff1.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf5.toInt(), surfaceBorder = 0xffc4d3b9.toInt(), shadowColor = 0x36365444,
        headerStart = 0xffdbeedb.toInt(), headerEnd = 0xfffff5df.toInt(), bookWellBg = 0xffeef4e5.toInt(),
        okBadgeBg = 0xff33774c.toInt(), timerStart = 0xff8abf72.toInt(), timerEnd = 0xff37774e.toInt(),
        ink = 0xff312d27.toInt(), inkSecondary = 0xff555244.toInt(), muted = 0xff6f6a5d.toInt(),
        divider = 0xffe0e1d0.toInt(), expenseInk = 0xffb43d28.toInt(), incomeInk = 0xff236943.toInt(),
        collapsedPillBg = 0xffffe6d9.toInt(), collapsedPillInk = 0xffa43d26.toInt(),
        collapsedIncomeBg = 0xffdef2de.toInt(), collapsedIncomeInk = 0xff21613c.toInt(),
        selectedCatStart = 0xff579451.toInt(), selectedCatEnd = 0xff336f49.toInt(), selectedCatInk = -1,
        wellBg = 0xffecf1e4.toInt(), wellInk = 0xff435942.toInt(), rippleColor = 0x30679e74,
        bookSelectedBg = 0xffdeedda.toInt(), bookSelectedInk = 0xff2b6548.toInt(), bookSelectedBorder = 0xffa5c5a5.toInt(),
        reimburseActiveBg = 0xffffeadf.toInt(), reimburseActiveInk = 0xff9b422c.toInt(),
        reimburseActiveBorder = 0xffedb69a.toInt(), undoBg = 0xffffe7dd.toInt(), undoInk = 0xffa33b2a.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val colors = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(3), dp(15), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(colors.headerStart, colors.surface)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), colors.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                setImageBitmap(BellsIslandArt.bitmap(context, if (loading) "reimburse" else "nook"))
            }, LinearLayout.LayoutParams(dp(39), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(colors.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(94)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.BellsIslandAlert))
}
