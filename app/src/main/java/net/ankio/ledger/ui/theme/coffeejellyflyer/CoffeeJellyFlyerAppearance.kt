package net.ankio.ledger.ui.theme.coffeejellyflyer

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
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

internal object CoffeeJellyFlyerAppearance : NativeAppearance {
    override val id = "theme-coffee-jelly-flyer"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.CoffeeJellyFlyerTheme
    override val canvas = 0xfff9e8ea.toInt()
    override val systemBar = 0xffc0e4fc.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf7.toInt(), surfaceBorder = 0xffc1969c.toInt(), shadowColor = 0x38573041,
        headerStart = 0xfff8dbe2.toInt(), headerEnd = 0xffe4f5ed.toInt(), bookWellBg = 0xfff6ece7.toInt(),
        okBadgeBg = 0xff176f59.toInt(), timerStart = 0xffed7997.toInt(), timerEnd = 0xffa83d57.toInt(),
        ink = 0xff342b30.toInt(), inkSecondary = 0xff574249.toInt(), muted = 0xff6d5960.toInt(),
        divider = 0xffe1cfd1.toInt(), expenseInk = 0xffaa353a.toInt(), incomeInk = 0xff126852.toInt(),
        collapsedPillBg = 0xffffe5e8.toInt(), collapsedPillInk = 0xff9e3247.toInt(),
        collapsedIncomeBg = 0xffdef3e8.toInt(), collapsedIncomeInk = 0xff175e4d.toInt(),
        selectedCatStart = 0xff287760.toInt(), selectedCatEnd = 0xff145f4d.toInt(), selectedCatInk = -1,
        wellBg = 0xfff7efeb.toInt(), wellInk = 0xff564046.toInt(), rippleColor = 0x28278067,
        bookSelectedBg = 0xffe0f4e8.toInt(), bookSelectedInk = 0xff175e4d.toInt(),
        bookSelectedBorder = 0xff80b59e.toInt(), reimburseActiveBg = 0xffffe3e7.toInt(),
        reimburseActiveInk = 0xff9d334c.toInt(), reimburseActiveBorder = 0xffdc9cab.toInt(),
        undoBg = 0xfff4e8d3.toInt(), undoInk = 0xff694b24.toInt(),
    )

    private fun bitmap(context: Context, piece: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$piece.webp").use { requireNotNull(BitmapFactory.decodeStream(it)) }

    private fun sticker(context: Context, piece: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, piece))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val piece = when (surface) {
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.CSV_IMPORT -> "reimburse"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.OFFLINE_NOTICE -> "signal"
                    NativePanelId.SHAKE_STATUS -> "widget-voice"
                    NativePanelId.DIAGNOSTICS -> "gear"
                    NativePanelId.LICENSES -> "books"
                    NativePanelId.ABOUT -> "widget-mark"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(sticker(context, piece), 0, LinearLayout.LayoutParams(dp(41), dp(38)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val colors = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            minimumHeight = dp(44)
            setPadding(dp(7), dp(4), dp(13), dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(colors.headerStart, colors.surface, colors.headerEnd)).apply {
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), colors.surfaceBorder, dp(4).toFloat(), dp(2).toFloat())
            }
            addView(sticker(context, if (loading) "scan" else "receipt"), LinearLayout.LayoutParams(dp(38), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(colors.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(81)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.CoffeeJellyFlyerAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "books")))
}
