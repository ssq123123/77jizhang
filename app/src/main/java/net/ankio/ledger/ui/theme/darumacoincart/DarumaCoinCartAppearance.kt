package net.ankio.ledger.ui.theme.darumacoincart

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

internal object DarumaCoinCartAppearance : NativeAppearance {
    override val id = "theme-daruma-coin-cart"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.DarumaCoinCartTheme
    override val canvas = 0xfffbf3e8.toInt()
    override val systemBar = 0xffc2e0f1.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf3.toInt(), surfaceBorder = 0xffbc995e.toInt(), shadowColor = 0x43462719,
        headerStart = 0xffffe5d7.toInt(), headerEnd = 0xfffff6dc.toInt(), bookWellBg = 0xfffcf1dc.toInt(),
        okBadgeBg = 0xff236d4b.toInt(), timerStart = 0xffc18a37.toInt(), timerEnd = 0xffb33128.toInt(),
        ink = 0xff30221f.toInt(), inkSecondary = 0xff59463d.toInt(), muted = 0xff705d52.toInt(),
        divider = 0xffe5d5b9.toInt(), expenseInk = 0xffa72d24.toInt(), incomeInk = 0xff246a4c.toInt(),
        collapsedPillBg = 0xffffe8dd.toInt(), collapsedPillInk = 0xff9d2c24.toInt(),
        collapsedIncomeBg = 0xffe2f1e5.toInt(), collapsedIncomeInk = 0xff245e46.toInt(),
        selectedCatStart = 0xffb83d30.toInt(), selectedCatEnd = 0xff972922.toInt(), selectedCatInk = -1,
        wellBg = 0xfff5ead6.toInt(), wellInk = 0xff51402e.toInt(), rippleColor = 0x26983126,
        bookSelectedBg = 0xffe8eff6.toInt(), bookSelectedInk = 0xff284c70.toInt(), bookSelectedBorder = 0xffa1b8cc.toInt(),
        reimburseActiveBg = 0xffe4edf7.toInt(), reimburseActiveInk = 0xff284d74.toInt(), reimburseActiveBorder = 0xffa1b8d0.toInt(),
        undoBg = 0xffffebd5.toInt(), undoInk = 0xff7b4426.toInt(),
    )

    private fun art(context: Context, name: String) = net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use {
        requireNotNull(BitmapFactory.decodeStream(it)) { "$id: $name" }
    }

    private fun ornament(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(art(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val prop = when (surface) {
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.CSV_IMPORT -> "reimburse"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "gear"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "blue-ticket"
                    NativePanelId.OFFLINE_NOTICE -> "subscriptions"
                    NativePanelId.ABOUT -> "daruma-pot"
                    NativePanelId.LICENSES -> "books"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(ornament(context, prop), 0,
                    LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginEnd = dp(8) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            minimumHeight = dp(44)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(14), dp(4))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerEnd, capsulePalette.surface, capsulePalette.headerStart)).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(ornament(context, if (loading) "blue-ticket" else "reimburse"), LinearLayout.LayoutParams(dp(36), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                maxWidth = resources.displayMetrics.widthPixels - dp(82)
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.DarumaCoinCartAlert))
            .setIcon(BitmapDrawable(context.resources, art(context, "privacy-lock")))
}
