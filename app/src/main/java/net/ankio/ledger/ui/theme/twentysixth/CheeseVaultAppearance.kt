package net.ankio.ledger.ui.theme.twentysixth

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

internal object CheeseVaultAppearance : NativeAppearance {
    override val id = "theme-26"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.CheeseVaultTheme
    override val canvas = 0xfffffdf7.toInt()
    override val systemBar = 0xfffff0cf.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf7.toInt(), surfaceBorder = 0xffd9b778.toInt(), shadowColor = 0x386b4423,
        headerStart = 0xffffedc1.toInt(), headerEnd = 0xfffff9e8.toInt(), bookWellBg = 0xfffff1cd.toInt(),
        okBadgeBg = 0xff754819.toInt(), timerStart = 0xffffd23f.toInt(), timerEnd = 0xffbf7916.toInt(),
        ink = 0xff342318.toInt(), inkSecondary = 0xff59422f.toInt(), muted = 0xff78614d.toInt(),
        divider = 0xffe9d8b9.toInt(), expenseInk = 0xff933c27.toInt(), incomeInk = 0xff25624c.toInt(),
        collapsedPillBg = 0xfffff0bd.toInt(), collapsedPillInk = 0xff6b4423.toInt(),
        collapsedIncomeBg = 0xffe3f2e7.toInt(), collapsedIncomeInk = 0xff285e45.toInt(),
        selectedCatStart = 0xffffdd6b.toInt(), selectedCatEnd = 0xffffc22e.toInt(), selectedCatInk = 0xff442a12.toInt(),
        wellBg = 0xfffaf2e1.toInt(), wellInk = 0xff654932.toInt(), rippleColor = 0x30cd9a34,
        bookSelectedBg = 0xfffff1c8.toInt(), bookSelectedInk = 0xff6b4423.toInt(), bookSelectedBorder = 0xffdec28b.toInt(),
        reimburseActiveBg = 0xffe1f3e9.toInt(), reimburseActiveInk = 0xff2d644b.toInt(),
        reimburseActiveBorder = 0xffa7cdb7.toInt(), undoBg = 0xfffff0bd.toInt(), undoInk = 0xff75491d.toInt()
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
                setImageBitmap(CheeseVaultArt.bitmap(context, if (loading) "books" else "jerry"))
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
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.CheeseVaultAlert))
}
