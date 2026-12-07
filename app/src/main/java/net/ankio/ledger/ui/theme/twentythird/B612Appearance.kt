package net.ankio.ledger.ui.theme.twentythird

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

internal object B612Appearance : NativeAppearance {
    override val id = "theme-23"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.B612RoseTheme
    override val canvas = 0xfff8f4f5.toInt()
    override val systemBar = 0xffe7e5f0.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf8.toInt(), surfaceBorder = 0xffd7c8bb.toInt(), shadowColor = 0x38525d82,
        headerStart = 0xffe2e7f5.toInt(), headerEnd = 0xffffded7.toInt(), bookWellBg = 0xffeef0f5.toInt(),
        okBadgeBg = 0xff3d745c.toInt(), timerStart = 0xffe8b154.toInt(), timerEnd = 0xffd75942.toInt(),
        ink = 0xff332e30.toInt(), inkSecondary = 0xff635650.toInt(), muted = 0xff756966.toInt(),
        divider = 0xffe6deda.toInt(), expenseInk = 0xffbc4934.toInt(), incomeInk = 0xff2d7156.toInt(),
        collapsedPillBg = 0xffffebe3.toInt(), collapsedPillInk = 0xffa04130.toInt(),
        collapsedIncomeBg = 0xffe1f0e8.toInt(), collapsedIncomeInk = 0xff32654b.toInt(),
        selectedCatStart = 0xffc4543d.toInt(), selectedCatEnd = 0xffac4130.toInt(), selectedCatInk = -1,
        wellBg = 0xfff0edf2.toInt(), wellInk = 0xff4a5269.toInt(), rippleColor = 0x30577298,
        bookSelectedBg = 0xffe7edf6.toInt(), bookSelectedInk = 0xff3b577a.toInt(), bookSelectedBorder = 0xffabbfd5.toInt(),
        reimburseActiveBg = 0xffeee9f6.toInt(), reimburseActiveInk = 0xff65527e.toInt(),
        reimburseActiveBorder = 0xffcbbdd8.toInt(), undoBg = 0xffffeadf.toInt(), undoInk = 0xff923b2f.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(v: Int) = (context.resources.displayMetrics.density * v).roundToInt()
        val ink = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(3), dp(15), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(ink.headerStart, ink.surface, ink.headerEnd)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), ink.surfaceBorder)
            }
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            elevation = dp(3).toFloat()
            addView(ImageView(context).apply {
                setImageBitmap(B612Art.bitmap(context, if (loading) "plane" else "wishes"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(40), dp(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ink.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) = AlertDialog.Builder(ContextThemeWrapper(context, R.style.B612RoseAlert))
}

