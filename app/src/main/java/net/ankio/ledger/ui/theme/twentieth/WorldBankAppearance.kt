package net.ankio.ledger.ui.theme.twentieth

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

internal object WorldBankAppearance : NativeAppearance {
    override val id = "theme-20"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.WorldPropertyBankTheme
    override val systemBar = 0xffdcdffc.toInt()
    override val canvas = 0xffeef3f8.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf5.toInt(), surfaceBorder = 0xffe9bcaa.toInt(), shadowColor = 0x38564854,
        headerStart = 0xffffe5d3.toInt(), headerEnd = 0xfffff7ea.toInt(), bookWellBg = 0xffffecd9.toInt(),
        okBadgeBg = 0xff297552.toInt(), timerStart = 0xffff9864.toInt(), timerEnd = 0xffd64c32.toInt(),
        ink = 0xff30282c.toInt(), inkSecondary = 0xff5c5152.toInt(), muted = 0xff71676a.toInt(),
        divider = 0xffe8dcda.toInt(), expenseInk = 0xffb43929.toInt(), incomeInk = 0xff1b7351.toInt(),
        collapsedPillBg = 0xffffe2d4.toInt(), collapsedPillInk = 0xffa33726.toInt(),
        collapsedIncomeBg = 0xffdaf3e4.toInt(), collapsedIncomeInk = 0xff246949.toInt(),
        selectedCatStart = 0xffcf4c32.toInt(), selectedCatEnd = 0xffb8392a.toInt(), selectedCatInk = -1,
        wellBg = 0xfff3eeeb.toInt(), wellInk = 0xff51464b.toInt(), rippleColor = 0x33e17f65,
        bookSelectedBg = 0xffe2f0ff.toInt(), bookSelectedInk = 0xff295e87.toInt(), bookSelectedBorder = 0xffa3c6e2.toInt(),
        reimburseActiveBg = 0xffffe8cd.toInt(), reimburseActiveInk = 0xff884b24.toInt(),
        reimburseActiveBorder = 0xffe6be8f.toInt(), undoBg = 0xffffe6df.toInt(), undoInk = 0xffa13629.toInt(),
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
                setImageBitmap(WorldBankArt.bitmap(context, if (loading) "books" else "reimburse"))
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
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.WorldPropertyBankAlert))
}
