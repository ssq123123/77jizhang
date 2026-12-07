package net.ankio.ledger.ui.theme.thirtysecond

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

internal object MoonLabAppearance : NativeAppearance {
    override val id = "theme-32"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.BananaMoonLabTheme
    override val canvas = 0xffeef2f6.toInt()
    override val systemBar = 0xffbec9d6.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffcfdfe.toInt(), surfaceBorder = 0xffb3c1ce.toInt(), shadowColor = 0x44344861,
        headerStart = 0xffdbe7f3.toInt(), headerEnd = 0xffffe8aa.toInt(), bookWellBg = 0xffffedb4.toInt(),
        okBadgeBg = 0xff29557d.toInt(), timerStart = 0xfff4bb38.toInt(), timerEnd = 0xff456e98.toInt(),
        ink = 0xff192735.toInt(), inkSecondary = 0xff3d4a58.toInt(), muted = 0xff596675.toInt(),
        divider = 0xffdce2e9.toInt(), expenseInk = 0xffb23828.toInt(), incomeInk = 0xff186343.toInt(),
        collapsedPillBg = 0xffe2ebf4.toInt(), collapsedPillInk = 0xff25476b.toInt(),
        collapsedIncomeBg = 0xffddf1e6.toInt(), collapsedIncomeInk = 0xff176345.toInt(),
        selectedCatStart = 0xff4675a1.toInt(), selectedCatEnd = 0xff244b74.toInt(), selectedCatInk = -1,
        wellBg = 0xffedf1f6.toInt(), wellInk = 0xff3b5168.toInt(), rippleColor = 0x345b7f9d,
        bookSelectedBg = 0xffffedb4.toInt(), bookSelectedInk = 0xff694a0f.toInt(), bookSelectedBorder = 0xffd4ae58.toInt(),
        reimburseActiveBg = 0xffe2edf8.toInt(), reimburseActiveInk = 0xff254d77.toInt(),
        reimburseActiveBorder = 0xffaac2d8.toInt(), undoBg = 0xffe4ecf6.toInt(), undoInk = 0xff264e73.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(46)
            setPadding(dp(6), dp(3), dp(16), dp(3))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.headerEnd)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(MoonLabArt.bitmap(context, if (loading) "scope" else "journal"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(40), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(palette.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = context.resources.displayMetrics.widthPixels - dp(94)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.BananaMoonLabAlert))
}
