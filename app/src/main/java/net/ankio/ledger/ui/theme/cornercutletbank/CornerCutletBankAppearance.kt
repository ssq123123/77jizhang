package net.ankio.ledger.ui.theme.cornercutletbank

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

internal object CornerCutletBankAppearance : NativeAppearance {
    override val id = "theme-corner-cutlet-bank"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.CornerCutletBankWindow
    override val canvas = 0xFFFFF8ED.toInt()
    override val systemBar = 0xFFFFF2D9.toInt()
    override val darkSystemIcons = true

    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xFFFFFBF6.toInt(), surfaceBorder = 0xFFB99B83.toInt(), shadowColor = 0x306D5040,
        headerStart = 0xFFF9E7D8.toInt(), headerEnd = 0xFFFAF3E2.toInt(), bookWellBg = 0xFFEAF0E0.toInt(),
        okBadgeBg = 0xFF456449.toInt(), timerStart = 0xFFE48B7D.toInt(), timerEnd = 0xFFA74533.toInt(),
        ink = 0xFF352C25.toInt(), inkSecondary = 0xFF54453B.toInt(), muted = 0xFF6D5F53.toInt(),
        divider = 0xFFE1D2C3.toInt(), expenseInk = 0xFFA03826.toInt(), incomeInk = 0xFF345F43.toInt(),
        collapsedPillBg = 0xFFFBE9DE.toInt(), collapsedPillInk = 0xFF943F2F.toInt(),
        collapsedIncomeBg = 0xFFE4EFDC.toInt(), collapsedIncomeInk = 0xFF335E40.toInt(),
        selectedCatStart = 0xFFA54B37.toInt(), selectedCatEnd = 0xFF93402D.toInt(), selectedCatInk = -1,
        wellBg = 0xFFF5EDDF.toInt(), wellInk = 0xFF58493F.toInt(), rippleColor = 0x286B4E36,
        bookSelectedBg = 0xFFF8DCD2.toInt(), bookSelectedInk = 0xFF923F2E.toInt(), bookSelectedBorder = 0xFFB77D6B.toInt(),
        reimburseActiveBg = 0xFFE4EFDE.toInt(), reimburseActiveInk = 0xFF345E40.toInt(), reimburseActiveBorder = 0xFF8CA486.toInt(),
        undoBg = 0xFFF7E6CB.toInt(), undoInk = 0xFF735133.toInt(),
    )

    private fun Context.px(dp: Int) = (resources.displayMetrics.density * dp).roundToInt()

    private fun patch(context: Context, art: String) = ImageView(context).apply {
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$art").use {
            setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it)))
        }
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            // The recognition controller owns and replaces the entire payment header.
            val art = when (surface) {
                NativePanelId.WECHAT_RECOGNITION -> return@apply
                NativePanelId.PRIVACY -> "category-icons/insurance.png"
                NativePanelId.LICENSES -> "objects/books.webp"
                NativePanelId.CSV_IMPORT -> "objects/reimburse.webp"
                NativePanelId.SHAKE_STATUS -> "objects/cutlet-bank.webp"
                NativePanelId.DISABLE_RECOGNITION -> "objects/microphone.webp"
                NativePanelId.DEBUG_CONNECTION -> "objects/net-stamp.webp"
                NativePanelId.DIAGNOSTICS -> "objects/gear.webp"
                NativePanelId.OFFLINE_NOTICE -> "objects/bear.webp"
                NativePanelId.ABOUT -> "objects/companions.webp"
            }
            val header = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
            header.addView(patch(context, art), 0, LinearLayout.LayoutParams(dp(40), dp(34)).apply {
                marginEnd = dp(7)
            })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean) = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = context.px(45)
        setPadding(context.px(8), context.px(3), context.px(16), context.px(3))
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        background = GradientDrawable().apply {
            cornerRadius = context.px(22).toFloat()
            setColor(capsulePalette.surface)
            setStroke(context.px(1), capsulePalette.surfaceBorder, context.px(4).toFloat(), context.px(2).toFloat())
        }
        addView(patch(context, if (loading) "objects/bear.webp" else "objects/cutlet-bank.webp"),
            LinearLayout.LayoutParams(context.px(36), context.px(36)))
        addView(TextView(context).apply {
            text = message
            textSize = 14f
            setTextColor(capsulePalette.ink)
            setTypeface(typeface, Typeface.BOLD)
            maxWidth = context.resources.displayMetrics.widthPixels - context.px(92)
        }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = context.px(6) })
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.CornerCutletBankAlert))
}
