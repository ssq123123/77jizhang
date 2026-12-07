package net.ankio.ledger.ui.theme.twentyfourth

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

internal object MoleManorAppearance : NativeAppearance {
    override val id = "theme-24"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.MoleManorTheme
    override val canvas = 0xfff4f6f4.toInt()
    override val systemBar = 0xffb5e2fb.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf7.toInt(), surfaceBorder = 0xffe7c8ac.toInt(), shadowColor = 0x38674832,
        headerStart = 0xffffe2cf.toInt(), headerEnd = 0xfffff1d8.toInt(), bookWellBg = 0xffffedd6.toInt(),
        okBadgeBg = 0xffab3b24.toInt(), timerStart = 0xfff69948.toInt(), timerEnd = 0xffd34c2c.toInt(),
        ink = 0xff30241d.toInt(), inkSecondary = 0xff55453b.toInt(), muted = 0xff766459.toInt(),
        divider = 0xffeaddcd.toInt(), expenseInk = 0xffb53d23.toInt(), incomeInk = 0xff256443.toInt(),
        collapsedPillBg = 0xffffe3cf.toInt(), collapsedPillInk = 0xffa13720.toInt(),
        collapsedIncomeBg = 0xffe1f4de.toInt(), collapsedIncomeInk = 0xff266444.toInt(),
        selectedCatStart = 0xffd55a32.toInt(), selectedCatEnd = 0xffbd3a23.toInt(), selectedCatInk = -1,
        wellBg = 0xfff6eee4.toInt(), wellInk = 0xff624636.toInt(), rippleColor = 0x30e87347,
        bookSelectedBg = 0xffffe9d4.toInt(), bookSelectedInk = 0xff9b3a21.toInt(), bookSelectedBorder = 0xffe8b296.toInt(),
        reimburseActiveBg = 0xffe4f1df.toInt(), reimburseActiveInk = 0xff39613f.toInt(),
        reimburseActiveBorder = 0xffb9d6ad.toInt(), undoBg = 0xffffe3cf.toInt(), undoInk = 0xff923a22.toInt()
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
                setImageBitmap(MoleManorArt.bitmap(context, if (loading) "journal" else "mole"))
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
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.MoleManorAlert))
}
