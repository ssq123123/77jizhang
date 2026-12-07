package net.ankio.ledger.ui.theme.bagendarkenstone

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

internal object BagendArkenstoneAppearance : NativeAppearance {
    override val id = "theme-bagend-arkenstone"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.BagendArkenstoneTheme
    override val canvas = 0xfff6e8cd.toInt()
    override val systemBar = 0xfff5e7cb.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff3dc.toInt(), surfaceBorder = 0xffb99660.toInt(), shadowColor = 0x49573020,
        headerStart = 0xffe8d5af.toInt(), headerEnd = 0xfffff0d7.toInt(), bookWellBg = 0xffecddbe.toInt(),
        okBadgeBg = 0xff426441.toInt(), timerStart = 0xffba8c42.toInt(), timerEnd = 0xff7f3b30.toInt(),
        ink = 0xff34291e.toInt(), inkSecondary = 0xff594833.toInt(), muted = 0xff6b5847.toInt(),
        divider = 0xffd9c3a0.toInt(), expenseInk = 0xff92372c.toInt(), incomeInk = 0xff2f603a.toInt(),
        collapsedPillBg = 0xfff7dfca.toInt(), collapsedPillInk = 0xff80342b.toInt(),
        collapsedIncomeBg = 0xffe0ebd4.toInt(), collapsedIncomeInk = 0xff315b36.toInt(),
        selectedCatStart = 0xff59784b.toInt(), selectedCatEnd = 0xff365437.toInt(), selectedCatInk = 0xfffffae6.toInt(),
        wellBg = 0xfff1e2c7.toInt(), wellInk = 0xff57432d.toInt(), rippleColor = 0x2849663b,
        bookSelectedBg = 0xffe0e8ce.toInt(), bookSelectedInk = 0xff365538.toInt(), bookSelectedBorder = 0xff9cad84.toInt(),
        reimburseActiveBg = 0xfff7e0c9.toInt(), reimburseActiveInk = 0xff83362d.toInt(), reimburseActiveBorder = 0xffc99372.toInt(),
        undoBg = 0xffede0bb.toInt(), undoInk = 0xff665029.toInt(),
    )

    private fun art(context: Context, name: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$name.webp").use { requireNotNull(BitmapFactory.decodeStream(it)) }

    private fun illustration(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(art(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val prop = when (surface) {
                    NativePanelId.CSV_IMPORT -> "objects/letters"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "objects/privacy-lock"
                    NativePanelId.LICENSES -> "entries/books"
                    NativePanelId.ABOUT -> "objects/door"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "objects/lens"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.SHAKE_STATUS -> "objects/lamp"
                    NativePanelId.OFFLINE_NOTICE -> "objects/map"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(illustration(context, prop), 0,
                    LinearLayout.LayoutParams(dp(36), dp(34)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(8), dp(4), dp(13), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            elevation = dp(3).toFloat()
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(capsulePalette.headerEnd, capsulePalette.surface, capsulePalette.headerStart)).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(illustration(context, if (loading) "objects/lamp" else "entries/reimburse"),
                LinearLayout.LayoutParams(dp(36), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(76)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.BagendArkenstoneAlert))
            .setIcon(BitmapDrawable(context.resources, art(context, "objects/letters")))
}

