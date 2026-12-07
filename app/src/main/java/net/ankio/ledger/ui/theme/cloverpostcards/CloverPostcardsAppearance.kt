package net.ankio.ledger.ui.theme.cloverpostcards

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

internal object CloverPostcardsAppearance : NativeAppearance {
    override val id = "theme-clover-postcards"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.CloverPostcardsTheme
    override val canvas = 0xfffff5e7.toInt()
    override val systemBar = 0xfffff5e7.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaee.toInt(), surfaceBorder = 0xffc5aa80.toInt(), shadowColor = 0x325b462c,
        headerStart = 0xffdce7c7.toInt(), headerEnd = 0xffffefd3.toInt(), bookWellBg = 0xfff3e8cc.toInt(),
        okBadgeBg = 0xff447047.toInt(), timerStart = 0xffa9b775.toInt(), timerEnd = 0xff618052.toInt(),
        ink = 0xff382e22.toInt(), inkSecondary = 0xff61513d.toInt(), muted = 0xff75664e.toInt(),
        divider = 0xffe3d4b7.toInt(), expenseInk = 0xffa64329.toInt(), incomeInk = 0xff335e3f.toInt(),
        collapsedPillBg = 0xfffae7d4.toInt(), collapsedPillInk = 0xff813823.toInt(),
        collapsedIncomeBg = 0xffe2eed3.toInt(), collapsedIncomeInk = 0xff365f3b.toInt(),
        selectedCatStart = 0xff69844f.toInt(), selectedCatEnd = 0xff48683e.toInt(), selectedCatInk = -1,
        wellBg = 0xfff5ecd9.toInt(), wellInk = 0xff584a34.toInt(), rippleColor = 0x295d7947,
        bookSelectedBg = 0xffe8efd6.toInt(), bookSelectedInk = 0xff3b603b.toInt(), bookSelectedBorder = 0xffa4b887.toInt(),
        reimburseActiveBg = 0xffffead4.toInt(), reimburseActiveInk = 0xff8e4027.toInt(), reimburseActiveBorder = 0xffd9b189.toInt(),
        undoBg = 0xffebe2c9.toInt(), undoInk = 0xff73532e.toInt()
    )

    private fun illustration(context: Context, name: String) = ImageView(context).apply {
        val asset = "web/themes/theme-clover-postcards/assets/objects/$name.webp"
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, asset).use { setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it))) }
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val mark = when (surface) {
                NativePanelId.CSV_IMPORT -> "letter-bundle"
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.WECHAT_RECOGNITION, NativePanelId.DISABLE_RECOGNITION -> "postmaster"
                NativePanelId.SHAKE_STATUS -> "widget-voice"
                NativePanelId.DIAGNOSTICS, NativePanelId.DEBUG_CONNECTION -> "field-search"
                NativePanelId.ABOUT, NativePanelId.LICENSES -> "field-ledger"
                NativePanelId.OFFLINE_NOTICE -> "mailbox"
            }
            content.addView(illustration(context, mark), LinearLayout.LayoutParams(dp(58), dp(36)).apply {
                gravity = Gravity.END
            })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        val ink = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(4), dp(14), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(ink.headerStart, ink.surface, ink.headerEnd)).apply {
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), ink.surfaceBorder)
            }
            addView(illustration(context, if (loading) "field-search" else "postmaster"), LinearLayout.LayoutParams(dp(40), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(ink.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(88)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.CloverPostcardsAlert))
}
