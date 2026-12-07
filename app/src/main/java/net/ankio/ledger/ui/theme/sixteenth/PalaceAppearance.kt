package net.ankio.ledger.ui.theme.sixteenth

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

internal object PalaceAppearance : NativeAppearance {
    override val id = "theme-16"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.PalaceAllowanceTheme
    override val systemBar = 0xfff7e5e8.toInt()
    override val canvas = 0xfffff9f8.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf9.toInt(), surfaceBorder = 0xffd4ba9b.toInt(), shadowColor = 0x347d5958,
        headerStart = 0xfff8e5e8.toInt(), headerEnd = 0xffe4f1e9.toInt(), bookWellBg = 0xffe8f2ed.toInt(),
        okBadgeBg = 0xff256b69.toInt(), timerStart = 0xff6aaaa1.toInt(), timerEnd = 0xff226c71.toInt(),
        ink = 0xff282c2c.toInt(), inkSecondary = 0xff575253.toInt(), muted = 0xff716669.toInt(),
        divider = 0xffe3d4cc.toInt(), expenseInk = 0xffaf3d36.toInt(), incomeInk = 0xff21664f.toInt(),
        collapsedPillBg = 0xffffebe5.toInt(), collapsedPillInk = 0xffa33c36.toInt(),
        collapsedIncomeBg = 0xffe0f2e9.toInt(), collapsedIncomeInk = 0xff21634e.toInt(),
        selectedCatStart = 0xff308587.toInt(), selectedCatEnd = 0xff155c67.toInt(), selectedCatInk = -1,
        wellBg = 0xfff7efed.toInt(), wellInk = 0xff534d4e.toInt(), rippleColor = 0x35136c70,
        bookSelectedBg = 0xffdceee6.toInt(), bookSelectedInk = 0xff215e60.toInt(), bookSelectedBorder = 0xffa4c7b9.toInt(),
        reimburseActiveBg = 0xfff9e8e9.toInt(), reimburseActiveInk = 0xff8c4355.toInt(),
        reimburseActiveBorder = 0xffddb6bc.toInt(), undoBg = 0xffffece7.toInt(), undoInk = 0xff993a32.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val colors = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(42)
            setPadding(dp(8), dp(3), dp(15), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(colors.headerEnd, colors.surface, colors.headerStart)).apply {
                cornerRadius = dp(21).toFloat()
                setStroke(dp(1), colors.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(PalaceArt.bitmap(context, if (loading) "hairpin" else "seal"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(34), dp(33)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(colors.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PalaceAllowanceAlert))
}
