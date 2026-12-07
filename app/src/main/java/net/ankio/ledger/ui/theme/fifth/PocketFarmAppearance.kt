package net.ankio.ledger.ui.theme.fifth

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel
import kotlin.math.roundToInt

internal object PocketFarmAppearance : NativeAppearance {
    override val id = "theme-5"
    override val windowStyle = R.style.PocketFarmAppTheme
    override val canvas = 0xfff5f8ef.toInt()
    override val systemBar = canvas
    override val darkSystemIcons = true
    override val isExtended = true
    override val isVipTheme = true
    private val leaf = 0xff386f38.toInt()
    private val meadow = 0xffe3f1d0.toInt()
    private val paper = 0xfffffdf3.toInt()
    private val inkColor = 0xff243021.toInt()
    private val rim = 0xffbdcfa6.toInt()
    private val coral = 0xffae4329.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = paper, surfaceBorder = rim, shadowColor = 0x33495730,
        headerStart = 0xfff4f8d9.toInt(), headerEnd = paper, bookWellBg = meadow, okBadgeBg = meadow,
        timerStart = 0xff9abf5a.toInt(), timerEnd = leaf, ink = inkColor, inkSecondary = 0xff47563d.toInt(),
        muted = 0xff5c6957.toInt(), divider = 0xffd7e1c7.toInt(), expenseInk = coral, incomeInk = leaf,
        collapsedPillBg = 0xffffedd9.toInt(), collapsedPillInk = coral,
        collapsedIncomeBg = meadow, collapsedIncomeInk = leaf, selectedCatStart = 0xff588a45.toInt(),
        selectedCatEnd = leaf, selectedCatInk = 0xffffffff.toInt(), wellBg = 0xffeff3e3.toInt(),
        wellInk = inkColor, rippleColor = 0x304e823a, bookSelectedBg = meadow, bookSelectedInk = leaf,
        bookSelectedBorder = rim, reimburseActiveBg = 0xffffefc2.toInt(), reimburseActiveInk = 0xff76551e.toInt(),
        reimburseActiveBorder = 0xffd6bb70.toInt(), undoBg = 0xffffe7dc.toInt(), undoInk = coral,
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(40)
            setPadding(dp(9), dp(4), dp(13), dp(4))
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(paper)
                setStroke(dp(1), rim)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(PocketFarmArt.bitmap(context, if (loading) "seedlings" else "chick"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(32), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 13f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(inkColor)
                setSingleLine(true)
                ellipsize = TextUtils.TruncateAt.END
                fontFeatureSettings = "tnum"
                maxWidth = context.resources.displayMetrics.widthPixels - dp(95)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PocketFarmAlertDialog))
}
