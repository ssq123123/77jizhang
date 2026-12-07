package net.ankio.ledger.ui.theme.twentyfirst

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

internal object TopazAppearance : NativeAppearance {
    override val id = "theme-21"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.TopazNumbyTheme
    override val systemBar = 0xfff3e7ed.toInt()
    override val canvas = 0xfff5f2f6.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaf9.toInt(), surfaceBorder = 0xffc6a997.toInt(), shadowColor = 0x38684962,
        headerStart = 0xfff3e7f2.toInt(), headerEnd = 0xfffff0e4.toInt(), bookWellBg = 0xfff2eaf0.toInt(),
        okBadgeBg = 0xff9d372e.toInt(), timerStart = 0xffd58366.toInt(), timerEnd = 0xffb03b34.toInt(),
        ink = 0xff302731.toInt(), inkSecondary = 0xff554854.toInt(), muted = 0xff6e606a.toInt(),
        divider = 0xffdfd3d5.toInt(), expenseInk = 0xffad382f.toInt(), incomeInk = 0xff246951.toInt(),
        collapsedPillBg = 0xffffeae5.toInt(), collapsedPillInk = 0xff9d352f.toInt(),
        collapsedIncomeBg = 0xffe3f4eb.toInt(), collapsedIncomeInk = 0xff25654f.toInt(),
        selectedCatStart = 0xffc84736.toInt(), selectedCatEnd = 0xffa23330.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4eef2.toInt(), wellInk = 0xff594753.toInt(), rippleColor = 0x30ab555c,
        bookSelectedBg = 0xffffeae5.toInt(), bookSelectedInk = 0xff98332f.toInt(), bookSelectedBorder = 0xffd3a49a.toInt(),
        reimburseActiveBg = 0xffeee7fa.toInt(), reimburseActiveInk = 0xff684673.toInt(),
        reimburseActiveBorder = 0xffc7b6d9.toInt(), undoBg = 0xfff8eae4.toInt(), undoInk = 0xff8d3832.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(3), dp(14), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(palette.headerStart, palette.surface, palette.headerEnd)).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(TopazArt.bitmap(context, if (loading) "numby" else "dossier"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(40), dp(36)))
            addView(TextView(context).apply {
                text = message; textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(palette.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine(); ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.TopazNumbyAlert))
}
