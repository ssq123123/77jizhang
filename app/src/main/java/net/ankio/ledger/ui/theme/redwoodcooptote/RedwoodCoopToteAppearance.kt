package net.ankio.ledger.ui.theme.redwoodcooptote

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

internal object RedwoodCoopToteAppearance : NativeAppearance {
    override val id = "theme-redwood-coop-tote"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.RedwoodCoopToteTheme
    override val canvas = 0xfff6eddb.toInt()
    override val systemBar = 0xffeae1c6.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaed.toInt(), surfaceBorder = 0xffb6a481.toInt(), shadowColor = 0x3d51442e,
        headerStart = 0xffe3ecd9.toInt(), headerEnd = 0xfffbf4e2.toInt(), bookWellBg = 0xffe3ead6.toInt(),
        okBadgeBg = 0xff2d6844.toInt(), timerStart = 0xffac863d.toInt(), timerEnd = 0xffa6422c.toInt(),
        ink = 0xff27251e.toInt(), inkSecondary = 0xff4f5040.toInt(), muted = 0xff676353.toInt(),
        divider = 0xffd9ccb1.toInt(), expenseInk = 0xff9e3926.toInt(), incomeInk = 0xff285e3e.toInt(),
        collapsedPillBg = 0xfff9e3d2.toInt(), collapsedPillInk = 0xff8d3625.toInt(),
        collapsedIncomeBg = 0xffe1ecd8.toInt(), collapsedIncomeInk = 0xff28583b.toInt(),
        selectedCatStart = 0xff3d7152.toInt(), selectedCatEnd = 0xff23563d.toInt(), selectedCatInk = 0xfffffbed.toInt(),
        wellBg = 0xfff0e6d2.toInt(), wellInk = 0xff4e513f.toInt(), rippleColor = 0x30276040,
        bookSelectedBg = 0xffdfebd6.toInt(), bookSelectedInk = 0xff285c3e.toInt(), bookSelectedBorder = 0xff95ad88.toInt(),
        reimburseActiveBg = 0xfff9e2ce.toInt(), reimburseActiveInk = 0xff943b26.toInt(), reimburseActiveBorder = 0xffc99c79.toInt(),
        undoBg = 0xffeee1be.toInt(), undoInk = 0xff705321.toInt(),
    )

    private fun bitmap(context: Context, piece: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$piece.webp").use { requireNotNull(BitmapFactory.decodeStream(it)) }

    private fun objectView(context: Context, piece: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, piece))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val piece = when (surface) {
                    NativePanelId.ABOUT -> "tote"
                    NativePanelId.LICENSES -> "books"
                    NativePanelId.CSV_IMPORT -> "reimburse"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "scanner"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.OFFLINE_NOTICE -> "router"
                    NativePanelId.DIAGNOSTICS -> "gear"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(objectView(context, piece), 0, LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginEnd = dp(9) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(46)
            setPadding(dp(9), dp(4), dp(12), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface)).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder, dp(4).toFloat(), dp(2).toFloat())
            }
            elevation = dp(3).toFloat()
            addView(objectView(context, if (loading) "scanner" else "reimburse"), LinearLayout.LayoutParams(dp(33), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(76)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(7) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.RedwoodCoopToteAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "archive")))
}
