package net.ankio.ledger.ui.theme.pinegrovehoneywages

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

internal object PinegroveHoneyWagesAppearance : NativeAppearance {
    override val id = "theme-pinegrove-honey-wages"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.PinegroveHoneyWagesTheme
    override val canvas = 0xfffaf4e9.toInt()
    override val systemBar = 0xffdaedf1.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaf2.toInt(), surfaceBorder = 0xffceae83.toInt(), shadowColor = 0x406b4b2c,
        headerStart = 0xffffe3ae.toInt(), headerEnd = 0xfffff4df.toInt(), bookWellBg = 0xfff6e6c9.toInt(),
        okBadgeBg = 0xff386647.toInt(), timerStart = 0xffc37529.toInt(), timerEnd = 0xff9c3b18.toInt(),
        ink = 0xff332318.toInt(), inkSecondary = 0xff664731.toInt(), muted = 0xff715f4d.toInt(),
        divider = 0xffe4d1b8.toInt(), expenseInk = 0xffa83a1a.toInt(), incomeInk = 0xff275d41.toInt(),
        collapsedPillBg = 0xffffe4d3.toInt(), collapsedPillInk = 0xff933713.toInt(),
        collapsedIncomeBg = 0xffe3efd9.toInt(), collapsedIncomeInk = 0xff295c3c.toInt(),
        selectedCatStart = 0xff3c7851.toInt(), selectedCatEnd = 0xff275c3b.toInt(), selectedCatInk = -1,
        wellBg = 0xfff5ebd9.toInt(), wellInk = 0xff654b34.toInt(), rippleColor = 0x29567641,
        bookSelectedBg = 0xffe6efda.toInt(), bookSelectedInk = 0xff305537.toInt(), bookSelectedBorder = 0xffabc299.toInt(),
        reimburseActiveBg = 0xffffeacc.toInt(), reimburseActiveInk = 0xff8c401b.toInt(), reimburseActiveBorder = 0xffdcaf81.toInt(),
        undoBg = 0xffe7eef0.toInt(), undoInk = 0xff315564.toInt(),
    )

    private fun bitmap(context: Context, piece: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/${PinegroveHoneyWagesAppearance.id}/assets/objects/$piece.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it))
        }

    private fun ornament(context: Context, piece: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, piece))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val part = when (surface) {
                NativePanelId.WECHAT_RECOGNITION -> return@apply // The review supplies its own heading.
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.ABOUT -> "honey-bank"
                NativePanelId.CSV_IMPORT, NativePanelId.LICENSES -> "pay-slip"
                NativePanelId.DISABLE_RECOGNITION, NativePanelId.OFFLINE_NOTICE -> "radio"
                NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "toolbox"
                NativePanelId.SHAKE_STATUS -> "scan"
            }
            val heading = content.rootView.findViewWithTag<LinearLayout>("mint-heading")
            heading.addView(ornament(context, part), 0, LinearLayout.LayoutParams(dp(38), dp(36)).apply { marginEnd = dp(7) })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(d: Int) = (context.resources.displayMetrics.density * d).roundToInt()
        return LinearLayout(context).apply {
            minimumHeight = dp(44)
            gravity = Gravity.CENTER_VERTICAL
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            setPadding(dp(7), dp(4), dp(14), dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface)).apply {
                cornerRadius = dp(19).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            // The result may need confirmation: neither the radio nor the slip is a "paid" stamp.
            addView(ornament(context, if (loading) "radio" else "pay-slip"), LinearLayout.LayoutParams(dp(36), dp(33)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxWidth = resources.displayMetrics.widthPixels - dp(82)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PinegroveHoneyWagesAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "parcel")))
}
