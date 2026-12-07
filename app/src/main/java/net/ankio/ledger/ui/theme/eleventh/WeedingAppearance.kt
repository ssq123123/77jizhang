package net.ankio.ledger.ui.theme.eleventh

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

internal object WeedingAppearance : NativeAppearance {
    override val id = "theme-11"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.WeedingTheme
    override val systemBar = 0xfffcf9f1.toInt()
    override val canvas = 0xfffcfaf4.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffef9.toInt(), surfaceBorder = 0xffc3ceaa.toInt(), shadowColor = 0x32495e35,
        headerStart = 0xffedf4dc.toInt(), headerEnd = 0xfffff5d9.toInt(), bookWellBg = 0xffeff3e3.toInt(),
        okBadgeBg = 0xff538044.toInt(), timerStart = 0xffa9c47a.toInt(), timerEnd = 0xff608e45.toInt(),
        ink = 0xff382e29.toInt(), inkSecondary = 0xff56504a.toInt(), muted = 0xff706b61.toInt(),
        divider = 0xffe4e7d9.toInt(), expenseInk = 0xffb5422c.toInt(), incomeInk = 0xff306c40.toInt(),
        collapsedPillBg = 0xffffeae3.toInt(), collapsedPillInk = 0xffad3b29.toInt(),
        collapsedIncomeBg = 0xffe3f2dd.toInt(), collapsedIncomeInk = 0xff30673c.toInt(),
        selectedCatStart = 0xff769a50.toInt(), selectedCatEnd = 0xff537e39.toInt(), selectedCatInk = -1,
        wellBg = 0xffeef2e5.toInt(), wellInk = 0xff435b37.toInt(), rippleColor = 0x387f9a5b,
        bookSelectedBg = 0xffe7f1d7.toInt(), bookSelectedInk = 0xff426b35.toInt(), bookSelectedBorder = 0xffb1c99a.toInt(),
        reimburseActiveBg = 0xffffefce.toInt(), reimburseActiveInk = 0xff835c2a.toInt(),
        reimburseActiveBorder = 0xffddc48a.toInt(), undoBg = 0xffffeee9.toInt(), undoInk = 0xffa84130.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(15), dp(4))
            minimumHeight = dp(42)
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.surface, capsulePalette.headerStart)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(WeedingArt.bitmap(context, if (loading) "books" else "chiikawa"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(36), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(94)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.WeedingAlert))
}

