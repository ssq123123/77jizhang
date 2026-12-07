package net.ankio.ledger.ui.theme.twentyseventh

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

internal object PeanutVaultAppearance : NativeAppearance {
    override val id = "theme-27"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.PeanutVaultTheme
    override val systemBar = 0xffcfded7.toInt()
    override val canvas = 0xfffcfbf7.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffcfbf7.toInt(), surfaceBorder = 0xffb7a46a.toInt(), shadowColor = 0x351e2229,
        headerStart = 0xffcfded7.toInt(), headerEnd = 0xfff8dce3.toInt(), bookWellBg = 0xffe2eae3.toInt(),
        okBadgeBg = 0xff4a6b5d.toInt(), timerStart = 0xffd4af37.toInt(), timerEnd = 0xffb6617d.toInt(),
        ink = 0xff1e2229.toInt(), inkSecondary = 0xff405348.toInt(), muted = 0xff59675e.toInt(),
        divider = 0xffd9dcd1.toInt(), expenseInk = 0xff954457.toInt(), incomeInk = 0xff365f4d.toInt(),
        collapsedPillBg = 0xfff7d7df.toInt(), collapsedPillInk = 0xff76354c.toInt(),
        collapsedIncomeBg = 0xffd9e8dd.toInt(), collapsedIncomeInk = 0xff365a47.toInt(),
        selectedCatStart = 0xff4a6b5d.toInt(), selectedCatEnd = 0xff314b40.toInt(), selectedCatInk = -1,
        wellBg = 0xffedf0e9.toInt(), wellInk = 0xff394c42.toInt(), rippleColor = 0x304a6b5d,
        bookSelectedBg = 0xfff6edce.toInt(), bookSelectedInk = 0xff5c481b.toInt(), bookSelectedBorder = 0xffcfb86f.toInt(),
        reimburseActiveBg = 0xfff9dde5.toInt(), reimburseActiveInk = 0xff864158.toInt(),
        reimburseActiveBorder = 0xffdbabc0.toInt(), undoBg = 0xffe5ede6.toInt(), undoInk = 0xffa13629.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(v: Int) = (context.resources.displayMetrics.density * v).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(3), dp(14), dp(3))
            minimumHeight = dp(44)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(palette.headerEnd, palette.headerStart)).apply {
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(PeanutVaultArt.bitmap(context, if (loading) "reimburse" else "anya"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(palette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(94)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PeanutVaultAlert))
}
