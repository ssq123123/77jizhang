package net.ankio.ledger.ui.theme.fifteenth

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

internal object TongfuAppearance : NativeAppearance {
    override val id = "theme-15"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.TongfuInnTheme
    override val systemBar = 0xffd2dfe0.toInt()
    override val canvas = 0xfff9f7f3.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf8.toInt(), surfaceBorder = 0xffd7c6b0.toInt(), shadowColor = 0x384c3b2b,
        headerStart = 0xfff4e7d6.toInt(), headerEnd = 0xfffffbf2.toInt(), bookWellBg = 0xfff1eadd.toInt(),
        okBadgeBg = 0xff456f61.toInt(), timerStart = 0xffca8b55.toInt(), timerEnd = 0xffa64328.toInt(),
        ink = 0xff30271f.toInt(), inkSecondary = 0xff51473e.toInt(), muted = 0xff73685e.toInt(),
        divider = 0xffe5dacb.toInt(), expenseInk = 0xffae3822.toInt(), incomeInk = 0xff296348.toInt(),
        collapsedPillBg = 0xffffeadc.toInt(), collapsedPillInk = 0xff973620.toInt(),
        collapsedIncomeBg = 0xffe5f1e7.toInt(), collapsedIncomeInk = 0xff275d47.toInt(),
        selectedCatStart = 0xffac512c.toInt(), selectedCatEnd = 0xff8d361f.toInt(), selectedCatInk = -1,
        wellBg = 0xfff0ebe3.toInt(), wellInk = 0xff554937.toInt(), rippleColor = 0x306d4c34,
        bookSelectedBg = 0xffe2ecea.toInt(), bookSelectedInk = 0xff335f60.toInt(), bookSelectedBorder = 0xffabc2bf.toInt(),
        reimburseActiveBg = 0xffffeadc.toInt(), reimburseActiveInk = 0xff943f25.toInt(),
        reimburseActiveBorder = 0xffdeb896.toInt(), undoBg = 0xfff8e7db.toInt(), undoInk = 0xff8e4027.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val colors = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(3), dp(14), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(colors.headerStart, colors.surface)).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), colors.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(TongfuArt.bitmap(context, if (loading) "abacus" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(colors.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.TongfuInnAlert))
}
