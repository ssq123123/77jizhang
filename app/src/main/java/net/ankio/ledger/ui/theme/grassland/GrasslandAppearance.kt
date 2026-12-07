package net.ankio.ledger.ui.theme.grassland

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

internal object GrasslandAppearance : NativeAppearance {
    override val id = "theme-38"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.GrasslandPanTheme
    override val canvas = 0xfff8fbf4.toInt()
    override val systemBar = 0xff9ed9f6.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf6.toInt(), surfaceBorder = 0xffbdcca7.toInt(), shadowColor = 0x35465a34,
        headerStart = 0xffdcf2fd.toInt(), headerEnd = 0xffddedc8.toInt(), bookWellBg = 0xfffff1c7.toInt(),
        okBadgeBg = 0xff3e7138.toInt(), timerStart = 0xff92ba73.toInt(), timerEnd = 0xff517c3c.toInt(),
        ink = 0xff302c27.toInt(), inkSecondary = 0xff534e43.toInt(), muted = 0xff706b60.toInt(),
        divider = 0xffdee5d4.toInt(), expenseInk = 0xffa73526.toInt(), incomeInk = 0xff34652e.toInt(),
        collapsedPillBg = 0xffffe7d9.toInt(), collapsedPillInk = 0xff903727.toInt(),
        collapsedIncomeBg = 0xffe1f0db.toInt(), collapsedIncomeInk = 0xff335d2c.toInt(),
        selectedCatStart = 0xffca5739.toInt(), selectedCatEnd = 0xffaa3c29.toInt(), selectedCatInk = -1,
        wellBg = 0xffedf1e6.toInt(), wellInk = 0xff49503d.toInt(), rippleColor = 0x30829e63,
        bookSelectedBg = 0xffe4f1d2.toInt(), bookSelectedInk = 0xff416438.toInt(), bookSelectedBorder = 0xffb7cf9c.toInt(),
        reimburseActiveBg = 0xffe2eff9.toInt(), reimburseActiveInk = 0xff345f77.toInt(),
        reimburseActiveBorder = 0xffaecfe1.toInt(), undoBg = 0xfff9e2ce.toInt(), undoInk = 0xff853d28.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(5), dp(3), dp(15), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(GrasslandArt.bitmap(context, if (loading) "reimburse" else "journal"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                scaleType = ImageView.ScaleType.FIT_CENTER
            }, LinearLayout.LayoutParams(dp(38), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(capsulePalette.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(85)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.GrasslandPanAlert))
}
