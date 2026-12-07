package net.ankio.ledger.ui.theme.dunesilver

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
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

internal object DuneSilverAppearance : NativeAppearance {
    override val id = "theme-dune-silver-freight"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.DuneSilverFreightWindow
    override val canvas = 0xfff3ede7.toInt()
    override val systemBar = 0xffe7d3c2.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf7.toInt(), surfaceBorder = 0xffc8bcb0.toInt(), shadowColor = 0x34463529,
        headerStart = 0xffead8c6.toInt(), headerEnd = 0xfffaf6ee.toInt(), bookWellBg = 0xffeee8e0.toInt(),
        okBadgeBg = 0xff327552.toInt(), timerStart = 0xffe68c42.toInt(), timerEnd = 0xffb74a15.toInt(),
        ink = 0xff28221d.toInt(), inkSecondary = 0xff594f47.toInt(), muted = 0xff6d655f.toInt(),
        divider = 0xffded5ca.toInt(), expenseInk = 0xffa83b15.toInt(), incomeInk = 0xff276847.toInt(),
        collapsedPillBg = 0xffffead8.toInt(), collapsedPillInk = 0xff91380d.toInt(),
        collapsedIncomeBg = 0xffe1eee3.toInt(), collapsedIncomeInk = 0xff285f41.toInt(),
        selectedCatStart = 0xffba521a.toInt(), selectedCatEnd = 0xff973b14.toInt(), selectedCatInk = 0xfffffaf6.toInt(),
        wellBg = 0xffeeeae5.toInt(), wellInk = 0xff514a42.toInt(), rippleColor = 0x29904e20,
        bookSelectedBg = 0xfffbe7d3.toInt(), bookSelectedInk = 0xff7b3b16.toInt(), bookSelectedBorder = 0xffd5ad8f.toInt(),
        reimburseActiveBg = 0xffe2eee4.toInt(), reimburseActiveInk = 0xff2d6146.toInt(), reimburseActiveBorder = 0xffaac3af.toInt(),
        undoBg = 0xffeae4dd.toInt(), undoInk = 0xff594b40.toInt(),
    )

    private fun bitmap(context: Context, part: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$part.webp").use { requireNotNull(BitmapFactory.decodeStream(it)) }

    private fun fitting(context: Context, part: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, part))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val part = when (surface) {
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.OFFLINE_NOTICE -> "radio"
                    NativePanelId.DIAGNOSTICS -> "calipers"
                    NativePanelId.CSV_IMPORT -> "manifest"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "scanner"
                    NativePanelId.ABOUT -> "pod"
                    NativePanelId.LICENSES -> "receipt"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(fitting(context, part), 0, LinearLayout.LayoutParams(dp(37), dp(37)).apply {
                    marginEnd = dp(7)
                })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun px(dp: Int) = (context.resources.displayMetrics.density * dp).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            minimumHeight = px(46)
            setPadding(px(7), px(4), px(14), px(4))
            elevation = px(3).toFloat()
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(palette.surface, palette.headerEnd, palette.headerStart)).apply {
                cornerRadius = px(17).toFloat()
                setStroke(px(1), palette.surfaceBorder)
            }
            addView(fitting(context, if (loading) "scanner" else "receipt"),
                LinearLayout.LayoutParams(px(39), px(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(palette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - px(82)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = px(7) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.DuneSilverFreightAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "safe")))
}

