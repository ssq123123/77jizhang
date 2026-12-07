package net.ankio.ledger.ui.theme.thirtyfourth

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

internal object JuxialouAppearance : NativeAppearance {
    override val id = "theme-34"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.JuxialouTheme
    override val canvas = 0xfffffdfa.toInt()
    override val systemBar = 0xfffde8df.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdfa.toInt(), surfaceBorder = 0xffd0ac76.toInt(), shadowColor = 0x384c443c,
        headerStart = 0xffffe6da.toInt(), headerEnd = 0xffedf3f8.toInt(), bookWellBg = 0xfffff0c7.toInt(),
        okBadgeBg = 0xff30567c.toInt(), timerStart = 0xfff5b16d.toInt(), timerEnd = 0xffb34229.toInt(),
        ink = 0xff29272a.toInt(), inkSecondary = 0xff584e46.toInt(), muted = 0xff716963.toInt(),
        divider = 0xffe5ded5.toInt(), expenseInk = 0xffaa3824.toInt(), incomeInk = 0xff22664f.toInt(),
        collapsedPillBg = 0xfffff0e7.toInt(), collapsedPillInk = 0xff973a22.toInt(),
        collapsedIncomeBg = 0xffe3f2e9.toInt(), collapsedIncomeInk = 0xff26634c.toInt(),
        selectedCatStart = 0xff416690.toInt(), selectedCatEnd = 0xff284f7b.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2efea.toInt(), wellInk = 0xff51483d.toInt(), rippleColor = 0x306b93bb,
        bookSelectedBg = 0xfffff2d5.toInt(), bookSelectedInk = 0xff704c24.toInt(), bookSelectedBorder = 0xffdbbd84.toInt(),
        reimburseActiveBg = 0xffe8f0f7.toInt(), reimburseActiveInk = 0xff284e77.toInt(),
        reimburseActiveBorder = 0xffb6ccdd.toInt(), undoBg = 0xfffff0e7.toInt(), undoInk = 0xff923a25.toInt()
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
                setImageBitmap(JuxialouArt.bitmap(context, if (loading) "reimburse" else "journal"))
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
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.JuxialouAlert))
}
