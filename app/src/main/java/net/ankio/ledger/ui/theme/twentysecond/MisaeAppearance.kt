package net.ankio.ledger.ui.theme.twentysecond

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

internal object MisaeAppearance : NativeAppearance {
    override val id = "theme-22"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.MisaeNotebookTheme
    override val canvas = 0xfffffaf1.toInt()
    override val systemBar = 0xffffeee2.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf6.toInt(), surfaceBorder = 0xffe2af95.toInt(), shadowColor = 0x347d523a,
        headerStart = 0xffffe5d5.toInt(), headerEnd = 0xfffff0cb.toInt(), bookWellBg = 0xfff8f0de.toInt(),
        okBadgeBg = 0xffae422e.toInt(), timerStart = 0xffe96c48.toInt(), timerEnd = 0xffcc4035.toInt(),
        ink = 0xff302922.toInt(), inkSecondary = 0xff54483e.toInt(), muted = 0xff706455.toInt(),
        divider = 0xffe6d4bf.toInt(), expenseInk = 0xffb5392c.toInt(), incomeInk = 0xff326540.toInt(),
        collapsedPillBg = 0xffffe6db.toInt(), collapsedPillInk = 0xff9f382c.toInt(),
        collapsedIncomeBg = 0xffe6f2d7.toInt(), collapsedIncomeInk = 0xff31663b.toInt(),
        selectedCatStart = 0xffd95538.toInt(), selectedCatEnd = 0xffbb392d.toInt(), selectedCatInk = -1,
        wellBg = 0xfff7efe3.toInt(), wellInk = 0xff594738.toInt(), rippleColor = 0x2bd55843,
        bookSelectedBg = 0xffffe7d9.toInt(), bookSelectedInk = 0xff9b3e2e.toInt(), bookSelectedBorder = 0xffddab92.toInt(),
        reimburseActiveBg = 0xffffedbb.toInt(), reimburseActiveInk = 0xff765516.toInt(),
        reimburseActiveBorder = 0xffd9bd7a.toInt(), undoBg = 0xfff5eada.toInt(), undoInk = 0xff884c32.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(3), dp(15), dp(3))
            background = GradientDrawable().apply {
                cornerRadius = dp(15).toFloat()
                setColor(capsulePalette.surface)
                setStroke(dp(1).coerceAtLeast(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(MisaeArt.bitmap(context, if (loading) "reimburse" else "hero"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(42), dp(36)))
            addView(TextView(context).apply {
                text = message
                setTextColor(capsulePalette.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(100)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }
    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.MisaeNotebookAlert))
}
