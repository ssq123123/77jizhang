package net.ankio.ledger.ui.theme.seventh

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

internal object JourneyWestAppearance : NativeAppearance {
    override val id = "theme-7"
    override val windowStyle = R.style.JourneyWestAppTheme
    override val canvas = 0xfff4f6ef.toInt()
    override val systemBar = 0xffe4f0e9.toInt()
    override val darkSystemIcons = true
    override val isExtended = true
    override val isVipTheme = true
    private val ink = 0xff213730.toInt()
    private val jade = 0xff246754.toInt()
    private val paper = 0xfffffcf3.toInt()
    private val bronze = 0xffcfb782.toInt()
    private val cinnabar = 0xffa63222.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = paper, surfaceBorder = bronze, shadowColor = 0x332d493f,
        headerStart = 0xffdfefe7.toInt(), headerEnd = paper, bookWellBg = 0xffe4f0e6.toInt(),
        okBadgeBg = 0xffd6eddf.toInt(), timerStart = 0xffc89c53.toInt(), timerEnd = jade,
        ink = ink, inkSecondary = 0xff445750.toInt(), muted = 0xff596961.toInt(),
        divider = 0xffdfdcca.toInt(), expenseInk = cinnabar, incomeInk = jade,
        collapsedPillBg = 0xffffe9dd.toInt(), collapsedPillInk = cinnabar,
        collapsedIncomeBg = 0xffdff1e6.toInt(), collapsedIncomeInk = jade,
        selectedCatStart = 0xff357865.toInt(), selectedCatEnd = 0xff1b5a50.toInt(),
        selectedCatInk = paper, wellBg = 0xfff2f2e9.toInt(), wellInk = ink,
        rippleColor = 0x28317861, bookSelectedBg = 0xffe2f0e4.toInt(), bookSelectedInk = jade,
        bookSelectedBorder = 0xffa3c4b0.toInt(), reimburseActiveBg = 0xffffedd6.toInt(),
        reimburseActiveInk = 0xff794c1f.toInt(), reimburseActiveBorder = bronze,
        undoBg = 0xfffbe4d9.toInt(), undoInk = cinnabar,
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(42)
            setPadding(dp(8), dp(4), dp(14), dp(4))
            background = GradientDrawable().apply {
                setColor(paper)
                setStroke(dp(1), bronze)
                cornerRadius = dp(18).toFloat()
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(JourneyWestArt.bitmap(context, if (loading) "scroll" else "reimburse"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(32), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 13f
                setTypeface(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(ink)
                setSingleLine(true)
                ellipsize = TextUtils.TruncateAt.END
                fontFeatureSettings = "tnum"
                maxWidth = context.resources.displayMetrics.widthPixels - dp(96)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.JourneyWestAlertDialog))
}
