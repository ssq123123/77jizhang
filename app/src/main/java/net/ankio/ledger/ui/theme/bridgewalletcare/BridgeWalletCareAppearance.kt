package net.ankio.ledger.ui.theme.bridgewalletcare

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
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

internal object BridgeWalletCareAppearance : NativeAppearance {
    override val id = "theme-bridge-wallet-care"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffff5f2.toInt()
    override val systemBar = 0xfffdf8f6.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.BridgeWalletCareTheme
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdfb.toInt(), surfaceBorder = 0xffd4e3dc.toInt(), shadowColor = 0x294b4b42,
        headerStart = 0xffe4f3ed.toInt(), headerEnd = 0xffffefea.toInt(), bookWellBg = 0xfff5f7f3.toInt(),
        okBadgeBg = 0xff2a795c.toInt(), timerStart = 0xfff99c78.toInt(), timerEnd = 0xffd2513e.toInt(),
        ink = 0xff302c2a.toInt(), inkSecondary = 0xff534c49.toInt(), muted = 0xff766b65.toInt(),
        divider = 0xffe8dfda.toInt(), expenseInk = 0xffb43e30.toInt(), incomeInk = 0xff226c51.toInt(),
        collapsedPillBg = 0xffffe5dc.toInt(), collapsedPillInk = 0xff9c382d.toInt(),
        collapsedIncomeBg = 0xffdbf3e7.toInt(), collapsedIncomeInk = 0xff206349.toInt(),
        selectedCatStart = 0xffb95540.toInt(), selectedCatEnd = 0xffa5382b.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2f6f3.toInt(), wellInk = 0xff504e49.toInt(), rippleColor = 0x2684bdab,
        bookSelectedBg = 0xffe1f4e9.toInt(), bookSelectedInk = 0xff22674e.toInt(), bookSelectedBorder = 0xffa7cebb.toInt(),
        reimburseActiveBg = 0xffffe9e0.toInt(), reimburseActiveInk = 0xff9e3c2c.toInt(), reimburseActiveBorder = 0xffecbaa7.toInt(),
        undoBg = 0xfffaece6.toInt(), undoInk = 0xff834937.toInt(),
    )

    private fun objectView(context: Context, art: String) = ImageView(context).apply {
        val path = "web/themes/${BridgeWalletCareAppearance.id}/assets/objects/$art.webp"
        setImageBitmap(net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { requireNotNull(BitmapFactory.decodeStream(it)) })
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val mark = when (surface) {
                NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "monitor"
                NativePanelId.CSV_IMPORT, NativePanelId.WECHAT_RECOGNITION -> "scanner"
                NativePanelId.DISABLE_RECOGNITION -> "tray"
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.SHAKE_STATUS -> "widget-voice"
                NativePanelId.ABOUT -> "widget-mark"
                NativePanelId.LICENSES -> "lamp"
                NativePanelId.OFFLINE_NOTICE -> "backup-box"
            }
            content.addView(objectView(context, mark), LinearLayout.LayoutParams(dp(60), dp(38)).apply {
                gravity = Gravity.END
            })
        }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.BridgeWalletCareAlert))

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        val paint = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            setPadding(dp(8), dp(4), dp(14), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(paint.headerStart, paint.surface)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), paint.surfaceBorder)
            }
            val art = if (loading) "scanner" else "posted-slip"
            addView(objectView(context, art), LinearLayout.LayoutParams(dp(36), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(paint.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(84)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }
}
