package net.ankio.ledger.ui.theme.thirteenth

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

internal object PokemonCenterAppearance : NativeAppearance {
    override val id = "theme-13"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.PokemonCenterTheme
    override val canvas = 0xffeaf1f8.toInt()
    override val systemBar = 0xffe1eaf2.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = -1, surfaceBorder = 0xffb6c6d4.toInt(), shadowColor = 0x34445a73,
        headerStart = 0xffe8f3fa.toInt(), headerEnd = 0xfffff0ed.toInt(), bookWellBg = 0xffe6eef5.toInt(),
        okBadgeBg = 0xff177459.toInt(), timerStart = 0xff5bd9e5.toInt(), timerEnd = 0xff207f93.toInt(),
        ink = 0xff202936.toInt(), inkSecondary = 0xff3f5060.toInt(), muted = 0xff586879.toInt(),
        divider = 0xffdae2e9.toInt(), expenseInk = 0xffb7312c.toInt(), incomeInk = 0xff126e54.toInt(),
        collapsedPillBg = 0xffffe5df.toInt(), collapsedPillInk = 0xff9d2c27.toInt(),
        collapsedIncomeBg = 0xffd9f4e8.toInt(), collapsedIncomeInk = 0xff12684f.toInt(),
        selectedCatStart = 0xffe94f43.toInt(), selectedCatEnd = 0xffb52a29.toInt(), selectedCatInk = -1,
        wellBg = 0xffedf2f6.toInt(), wellInk = 0xff364a5b.toInt(), rippleColor = 0x3044a4bf,
        bookSelectedBg = 0xffdff2f6.toInt(), bookSelectedInk = 0xff176479.toInt(), bookSelectedBorder = 0xff8ac3ce.toInt(),
        reimburseActiveBg = 0xffdaf4e8.toInt(), reimburseActiveInk = 0xff15624a.toInt(),
        reimburseActiveBorder = 0xff94cdb9.toInt(), undoBg = 0xffffe7e0.toInt(), undoInk = 0xff9d3028.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(5), dp(3), dp(14), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(capsulePalette.surface, capsulePalette.headerStart)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(PokemonCenterArt.bitmap(context, if (loading) "books" else "reimburse"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = context.resources.displayMetrics.widthPixels - dp(86)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PokemonCenterAlert))
}
