package net.ankio.ledger.ui.theme.marmaladesuitcase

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

internal object MarmaladeSuitcaseAppearance : NativeAppearance {
    override val id = "theme-marmalade-suitcase"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = false
    override val windowStyle = R.style.MarmaladeSuitcaseTheme
    override val canvas = 0xff233a55.toInt()
    override val systemBar = 0xff21354d.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff9ee.toInt(), surfaceBorder = 0xffb48d59.toInt(), shadowColor = 0x40442e20,
        headerStart = 0xfff1dcc0.toInt(), headerEnd = 0xfffff8ec.toInt(), bookWellBg = 0xfff6e5c9.toInt(),
        okBadgeBg = 0xff29644c.toInt(), timerStart = 0xffdb861f.toInt(), timerEnd = 0xffa53c1b.toInt(),
        ink = 0xff2c221e.toInt(), inkSecondary = 0xff584736.toInt(), muted = 0xff695b4c.toInt(),
        divider = 0xffe5d3b9.toInt(), expenseInk = 0xff9f381b.toInt(), incomeInk = 0xff286446.toInt(),
        collapsedPillBg = 0xffffe8d4.toInt(), collapsedPillInk = 0xff903215.toInt(),
        collapsedIncomeBg = 0xffe6f2e2.toInt(), collapsedIncomeInk = 0xff235a3e.toInt(),
        selectedCatStart = 0xff354e68.toInt(), selectedCatEnd = 0xff21354d.toInt(), selectedCatInk = 0xfffff9ef.toInt(),
        wellBg = 0xfff7ebdc.toInt(), wellInk = 0xff67482e.toInt(), rippleColor = 0x2c805428,
        bookSelectedBg = 0xffede5d3.toInt(), bookSelectedInk = 0xff473624.toInt(), bookSelectedBorder = 0xffad8853.toInt(),
        reimburseActiveBg = 0xffffead9.toInt(), reimburseActiveInk = 0xff923d20.toInt(), reimburseActiveBorder = 0xffbd8663.toInt(),
        undoBg = 0xffe4eaf0.toInt(), undoInk = 0xff294461.toInt(),
    )

    private fun art(context: Context, part: String) = net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$part.webp").use {
        requireNotNull(BitmapFactory.decodeStream(it)) { part }
    }

    private fun miniature(context: Context, part: String) = ImageView(context).apply {
        setImageBitmap(art(context, part))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val part = when (surface) {
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "objects/privacy-lock"
                    NativePanelId.CSV_IMPORT -> "entries/reimburse"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "entries/gear"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.OFFLINE_NOTICE -> "objects/post"
                    NativePanelId.SHAKE_STATUS -> "objects/widget-voice"
                    NativePanelId.LICENSES -> "entries/books"
                    NativePanelId.ABOUT -> "objects/hat"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(miniature(context, part), 0,
                    LinearLayout.LayoutParams(dp(36), dp(38)).apply { marginEnd = dp(8) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(9), dp(5), dp(15), dp(5))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(0xff233a55.toInt(), 0xff304965.toInt(), 0xff21354d.toInt())).apply {
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), 0xffd7ad6a.toInt(), dp(4).toFloat(), dp(2).toFloat())
            }
            addView(miniature(context, if (loading) "objects/post" else "entries/reimburse"),
                LinearLayout.LayoutParams(dp(34), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(0xfffff6df.toInt())
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(86)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(8) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.MarmaladeSuitcaseAlert))
            .setIcon(BitmapDrawable(context.resources, art(context, "objects/widget-mark")))
}
