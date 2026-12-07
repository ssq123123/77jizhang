package net.ankio.ledger.ui.theme.willowplumbob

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

internal object WillowPlumbobAppearance : NativeAppearance {
    override val id = "theme-willow-plumbob"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.WillowPlumbobTheme
    override val canvas = 0xfff4f6eb.toInt()
    override val systemBar = 0xffddecde.toInt()

    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffafbf4.toInt(), surfaceBorder = 0xff9fb4a3.toInt(), shadowColor = 0x37495846,
        headerStart = 0xffd5e9dc.toInt(), headerEnd = 0xfffffcf1.toInt(), bookWellBg = 0xffebf0e4.toInt(),
        okBadgeBg = 0xff316b4a.toInt(), timerStart = 0xffac821e.toInt(), timerEnd = 0xffbd5940.toInt(),
        ink = 0xff223326.toInt(), inkSecondary = 0xff42594b.toInt(), muted = 0xff58695b.toInt(),
        divider = 0xffcdd9ca.toInt(), expenseInk = 0xffa83e28.toInt(), incomeInk = 0xff266140.toInt(),
        collapsedPillBg = 0xffffede4.toInt(), collapsedPillInk = 0xffa83e28.toInt(),
        collapsedIncomeBg = 0xffe0f2dd.toInt(), collapsedIncomeInk = 0xff266140.toInt(),
        selectedCatStart = 0xff4a7659.toInt(), selectedCatEnd = 0xff305940.toInt(), selectedCatInk = -1,
        wellBg = 0xffedf2e8.toInt(), wellInk = 0xff354d3d.toInt(), rippleColor = 0x28457056,
        bookSelectedBg = 0xffe2efdf.toInt(), bookSelectedInk = 0xff315b3e.toInt(), bookSelectedBorder = 0xff9fb796.toInt(),
        reimburseActiveBg = 0xffffecde.toInt(), reimburseActiveInk = 0xff963e25.toInt(), reimburseActiveBorder = 0xffe9b59d.toInt(),
        undoBg = 0xfff6ead1.toInt(), undoInk = 0xff77521b.toInt(),
    )

    private fun bitmap(context: Context, piece: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$piece.webp").use { requireNotNull(BitmapFactory.decodeStream(it)) }

    private fun picture(context: Context, piece: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, piece))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val piece = when (surface) {
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "entries/gear"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "objects/privacy-lock"
                    NativePanelId.CSV_IMPORT -> "entries/reimburse"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.SHAKE_STATUS -> "objects/scanner"
                    NativePanelId.OFFLINE_NOTICE -> "entries/subscriptions"
                    NativePanelId.ABOUT -> "objects/cottage"
                    NativePanelId.LICENSES -> "entries/books"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(picture(context, piece), 0, LinearLayout.LayoutParams(dp(38), dp(36)).apply { marginEnd = dp(8) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            minimumHeight = dp(44)
            setPadding(dp(8), dp(4), dp(14), dp(4))
            elevation = dp(3).toFloat()
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(-1, capsulePalette.headerEnd, capsulePalette.headerStart)).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(picture(context, if (loading) "objects/scanner" else "objects/receipt"),
                LinearLayout.LayoutParams(dp(34), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(80)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.WillowPlumbobAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "objects/archive")))
}

