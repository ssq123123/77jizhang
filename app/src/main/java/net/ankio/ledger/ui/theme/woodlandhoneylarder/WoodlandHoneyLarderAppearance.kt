package net.ankio.ledger.ui.theme.woodlandhoneylarder

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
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

internal object WoodlandHoneyLarderAppearance : NativeAppearance {
    override val id = "theme-woodland-honey-larder"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffff4df.toInt()
    override val systemBar = 0xfff9edcf.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.WoodlandHoneyLarderWindow
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff9ed.toInt(), surfaceBorder = 0xffceab77.toInt(), shadowColor = 0x3d684222,
        headerStart = 0xfff7dfa9.toInt(), headerEnd = 0xfffff7e8.toInt(), bookWellBg = 0xfff4e5c6.toInt(),
        okBadgeBg = 0xff446b3a.toInt(), timerStart = 0xffd49737.toInt(), timerEnd = 0xffa94a20.toInt(),
        ink = 0xff3d2917.toInt(), inkSecondary = 0xff644b30.toInt(), muted = 0xff796348.toInt(),
        divider = 0xffe4cfad.toInt(), expenseInk = 0xffad4020.toInt(), incomeInk = 0xff37653f.toInt(),
        collapsedPillBg = 0xffffe5c4.toInt(), collapsedPillInk = 0xff92411b.toInt(),
        collapsedIncomeBg = 0xffe7eed4.toInt(), collapsedIncomeInk = 0xff365e36.toInt(),
        selectedCatStart = 0xffa9541b.toInt(), selectedCatEnd = 0xff864016.toInt(), selectedCatInk = -1,
        wellBg = 0xfff7ecd4.toInt(), wellInk = 0xff664a27.toInt(), rippleColor = 0x295e3b1d,
        bookSelectedBg = 0xfff9e3b4.toInt(), bookSelectedInk = 0xff7b421a.toInt(), bookSelectedBorder = 0xffcd9c52.toInt(),
        reimburseActiveBg = 0xffe7efdc.toInt(), reimburseActiveInk = 0xff375c38.toInt(), reimburseActiveBorder = 0xffa7bb87.toInt(),
        undoBg = 0xfff5e7c9.toInt(), undoInk = 0xff6b4b24.toInt(),
    )

    private fun ornament(context: Context, key: String) = ImageView(context).apply {
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/${WoodlandHoneyLarderAppearance.id}/assets/objects/$key.webp").use {
            setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it)))
        }
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val prop = when (surface) {
                NativePanelId.ABOUT -> "cottage"
                NativePanelId.CSV_IMPORT -> "receipt"
                NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "scales"
                NativePanelId.DISABLE_RECOGNITION -> "lens"
                NativePanelId.LICENSES -> "books"
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.SHAKE_STATUS -> "widget-voice"
                NativePanelId.OFFLINE_NOTICE -> "reimburse"
                NativePanelId.WECHAT_RECOGNITION -> return@apply
            }
            val heading = requireNotNull(dialog.window).decorView.findViewWithTag<LinearLayout>("mint-heading")
            heading.addView(ornament(context, prop), 0,
                LinearLayout.LayoutParams(dp(41), dp(37)).apply { marginEnd = dp(8) })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            setPadding(dp(8), dp(4), dp(14), dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface)).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            // Recognition is not confirmation: neither ornament implies a payment or a posted bill.
            addView(ornament(context, if (loading) "lens" else "receipt"), LinearLayout.LayoutParams(dp(37), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxWidth = resources.displayMetrics.widthPixels - dp(86)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.WoodlandHoneyLarderAlert))
}

