package net.ankio.ledger.ui.theme.twentyninth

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

internal object SakuraJournalAppearance : NativeAppearance {
    override val id = "theme-29"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.SakuraJournalTheme
    override val canvas = 0xfffffbfd.toInt()
    override val systemBar = 0xfffad4e0.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = canvas, surfaceBorder = 0xffe5bd68.toInt(), shadowColor = 0x385e3247,
        headerStart = 0xfffad4e0.toInt(), headerEnd = 0xfffff5f9.toInt(), bookWellBg = 0xffffe1ec.toInt(),
        okBadgeBg = 0xffa92956.toInt(), timerStart = 0xffe5bd68.toInt(), timerEnd = 0xffe11d48.toInt(),
        ink = 0xff35212f.toInt(), inkSecondary = 0xff57384b.toInt(), muted = 0xff755968.toInt(),
        divider = 0xffecd8e0.toInt(), expenseInk = 0xffa4244f.toInt(), incomeInk = 0xff35644c.toInt(),
        collapsedPillBg = 0xffffe3ed.toInt(), collapsedPillInk = 0xff892244.toInt(),
        collapsedIncomeBg = 0xffe6f0dd.toInt(), collapsedIncomeInk = 0xff335d43.toInt(),
        selectedCatStart = 0xffc74069.toInt(), selectedCatEnd = 0xffa11f4b.toInt(), selectedCatInk = -1,
        wellBg = 0xfff9edf2.toInt(), wellInk = 0xff604556.toInt(), rippleColor = 0x32cc6388,
        bookSelectedBg = 0xfffce3ed.toInt(), bookSelectedInk = 0xff86284e.toInt(), bookSelectedBorder = 0xffd99cb2.toInt(),
        reimburseActiveBg = 0xffffefcd.toInt(), reimburseActiveInk = 0xff774a23.toInt(),
        reimburseActiveBorder = 0xffd8b678.toInt(), undoBg = 0xffffe5eb.toInt(), undoInk = 0xff9b2047.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(3), dp(14), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, canvas, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            elevation = dp(4).toFloat()
            addView(ImageView(context).apply {
                setImageBitmap(SakuraJournalArt.bitmap(context, if (loading) "books" else "kero"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(92)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.SakuraJournalAlert))
}
