package net.ankio.ledger.ui.theme.fourth

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel
import kotlin.math.roundToInt

internal object MilkyCatAppearance : NativeAppearance {
    override val id = "theme-4"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.MilkyCatAppTheme
    override val canvas = 0xfff6f5fb.toInt()
    override val systemBar = 0xffe0e5fa.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf8.toInt(), surfaceBorder = 0xffc3c7df.toInt(), shadowColor = 0x33515c8d,
        headerStart = 0xffe1e5fa.toInt(), headerEnd = 0xfff9f4eb.toInt(), bookWellBg = 0xffedecf6.toInt(),
        okBadgeBg = 0xff36745c.toInt(), timerStart = 0xff8292c0.toInt(), timerEnd = 0xff5868a2.toInt(),
        ink = 0xff2c2b37.toInt(), inkSecondary = 0xff514e60.toInt(), muted = 0xff625f72.toInt(),
        divider = 0xffdcdce8.toInt(), expenseInk = 0xffa14836.toInt(), incomeInk = 0xff236849.toInt(),
        collapsedPillBg = 0xffe8e9f9.toInt(), collapsedPillInk = 0xff43538c.toInt(),
        collapsedIncomeBg = 0xffe5f1e8.toInt(), collapsedIncomeInk = 0xff236849.toInt(),
        selectedCatStart = 0xff7384b7.toInt(), selectedCatEnd = 0xff515f9b.toInt(), selectedCatInk = -1,
        wellBg = 0xffeeedf6.toInt(), wellInk = 0xff514e60.toInt(), rippleColor = 0x225c6eaa,
        bookSelectedBg = 0xffe2e7f8.toInt(), bookSelectedInk = 0xff40528d.toInt(), bookSelectedBorder = 0xffa4b1d6.toInt(),
        reimburseActiveBg = 0xffe3f0e7.toInt(), reimburseActiveInk = 0xff306b50.toInt(), reimburseActiveBorder = 0xffa6c6b4.toInt(),
        undoBg = 0xfff8e7e1.toInt(), undoInk = 0xff994835.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(9), dp(5), dp(16), dp(5))
            minimumHeight = dp(40)
            elevation = dp(6).toFloat()
            background = GradientDrawable().apply {
                setColor(capsulePalette.surface)
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder, dp(3).toFloat(), dp(2).toFloat())
            }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            val file = if (loading) "books" else "coin-cat"
            val path = "web/themes/theme-4/assets/objects/$file.webp"
            addView(ImageView(context).apply {
                setImageDrawable(net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, file) })
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(29), dp(29)).apply { marginEnd = dp(7) })
            addView(TextView(context).apply {
                text = message
                textSize = 13f
                setTypeface(typeface, Typeface.BOLD)
                fontFeatureSettings = "tnum"
                setTextColor(capsulePalette.ink)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = context.resources.displayMetrics.widthPixels - dp(100)
            })
        }
    }

    override fun backupConfirmation(context: Context) = AlertDialog.Builder(ContextThemeWrapper(context, R.style.MilkyCatAlertDialog))
}
