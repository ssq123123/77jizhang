package net.ankio.ledger.ui.theme.thirtyninth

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

internal object MoominHandbagAppearance : NativeAppearance {
    override val id = "theme-39"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.MoominHandbagTheme
    override val canvas = 0xfffbfaf6.toInt()
    override val systemBar = 0xffeef2eb.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffefa.toInt(), surfaceBorder = 0xffc3cdbf.toInt(), shadowColor = 0x30344838,
        headerStart = 0xffe5ede1.toInt(), headerEnd = 0xfffaf8ee.toInt(), bookWellBg = 0xffe6ecde.toInt(),
        okBadgeBg = 0xff405f49.toInt(), timerStart = 0xff88a18a.toInt(), timerEnd = 0xff46644c.toInt(),
        ink = 0xff292e28.toInt(), inkSecondary = 0xff4a5249.toInt(), muted = 0xff626a60.toInt(),
        divider = 0xffdde1d8.toInt(), expenseInk = 0xff9b4134.toInt(), incomeInk = 0xff355c44.toInt(),
        collapsedPillBg = 0xfff6e8e0.toInt(), collapsedPillInk = 0xff893a32.toInt(),
        collapsedIncomeBg = 0xffe1eee3.toInt(), collapsedIncomeInk = 0xff355c44.toInt(),
        selectedCatStart = 0xff67866a.toInt(), selectedCatEnd = 0xff425f49.toInt(), selectedCatInk = -1,
        wellBg = 0xfff0f1e9.toInt(), wellInk = 0xff475746.toInt(), rippleColor = 0x30597058,
        bookSelectedBg = 0xffe6eee3.toInt(), bookSelectedInk = 0xff34523c.toInt(), bookSelectedBorder = 0xffb3c9ad.toInt(),
        reimburseActiveBg = 0xfff8ece2.toInt(), reimburseActiveInk = 0xff884237.toInt(),
        reimburseActiveBorder = 0xffdcbbaa.toInt(), undoBg = 0xfff2e5dc.toInt(), undoInk = 0xff8e3e33.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(8), dp(4), dp(15), dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface)).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(MoominInk.bitmap(context, if (loading) "journal" else "receipt"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = context.resources.displayMetrics.widthPixels - dp(96)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2,-2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.MoominHandbagAlert))
}
