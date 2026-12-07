package net.ankio.ledger.ui.theme.sundaylasagna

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
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel
import net.ankio.ledger.capture.InteractiveCapsulePalette

internal object SundayLasagnaAppearance : NativeAppearance {
    override val id = "theme-sunday-lasagna"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffff4db.toInt()
    override val systemBar = 0xffffedc8.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.SundayLasagnaWindow
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff8e9.toInt(), surfaceBorder = 0xff64452b.toInt(), shadowColor = 0x33654829,
        headerStart = 0xffffd897.toInt(), headerEnd = 0xffffefcb.toInt(), bookWellBg = 0xfff8ebd2.toInt(),
        okBadgeBg = 0xff39734c.toInt(), timerStart = 0xffefa835.toInt(), timerEnd = 0xffd24f14.toInt(),
        ink = 0xff251c15.toInt(), inkSecondary = 0xff524037.toInt(), muted = 0xff6f5947.toInt(),
        divider = 0xffdec7a1.toInt(), expenseInk = 0xff9a3514.toInt(), incomeInk = 0xff256542.toInt(),
        collapsedPillBg = 0xffffe7be.toInt(), collapsedPillInk = 0xff873410.toInt(),
        collapsedIncomeBg = 0xffe4efdc.toInt(), collapsedIncomeInk = 0xff285e3c.toInt(),
        selectedCatStart = 0xffdd6326.toInt(), selectedCatEnd = 0xffb94518.toInt(), selectedCatInk = -1,
        wellBg = 0xffffefd1.toInt(), wellInk = 0xff503d30.toInt(), rippleColor = 0x286a421a,
        bookSelectedBg = 0xffffde9f.toInt(), bookSelectedInk = 0xff673416.toInt(), bookSelectedBorder = 0xffbe8449.toInt(),
        reimburseActiveBg = 0xffe7efdc.toInt(), reimburseActiveInk = 0xff275e43.toInt(), reimburseActiveBorder = 0xff9bb797.toInt(),
        undoBg = 0xfff2e3bd.toInt(), undoInk = 0xff714525.toInt(),
    )

    private fun objectView(context: Context, name: String) = ImageView(context).apply {
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-sunday-lasagna/assets/objects/$name.webp").use {
            setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it)))
        }
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            // Payment review supplies its own header through paymentOverlay().
            val objectName = when (surface) {
                NativePanelId.DEBUG_CONNECTION -> "microphone"
                NativePanelId.CSV_IMPORT -> "filebox"
                NativePanelId.DISABLE_RECOGNITION -> "receipt-inspector"
                NativePanelId.SHAKE_STATUS -> "calculator"
                NativePanelId.PRIVACY -> "lock"
                NativePanelId.DIAGNOSTICS -> "chart"
                NativePanelId.ABOUT -> "window-cat"
                NativePanelId.LICENSES -> "ledger"
                NativePanelId.OFFLINE_NOTICE -> "empty-box"
                NativePanelId.WECHAT_RECOGNITION -> return@apply
            }
            val header = requireNotNull(dialog.window).decorView.findViewWithTag<LinearLayout>("mint-heading")
            header.addView(objectView(context, objectName), 0,
                LinearLayout.LayoutParams(dp(36), dp(33)).apply { marginEnd = dp(8) })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val icon = if (loading) "receipt-inspector" else "receipt-seal"
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(46)
            setPadding(dp(8), dp(3), dp(14), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable().apply {
                cornerRadius = dp(22).toFloat()
                setColor(capsulePalette.surface)
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(objectView(context, icon), LinearLayout.LayoutParams(dp(44), dp(37)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(98)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.SundayLasagnaAlert))
}
