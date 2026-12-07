package net.ankio.ledger.ui.theme.eighth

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

internal object RiftShopAppearance : NativeAppearance {
    override val id = "theme-8"
    override val isVipTheme = true
    override val isExtended = true
    override val windowStyle = R.style.RiftShopAppTheme
    override val canvas = 0xff193c38.toInt()
    override val systemBar = canvas
    override val darkSystemIcons = false

    private val paper = 0xfffffaf0.toInt()
    private val inkColor = 0xff302b23.toInt()
    private val brass = 0xffad8648.toInt()
    private val pine = 0xff21634a.toInt()
    private val sage = 0xffdceadb.toInt()
    private val vermilion = 0xffa94327.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = paper, surfaceBorder = brass, shadowColor = 0x38263c30,
        headerStart = 0xfff1e4c9.toInt(), headerEnd = paper, bookWellBg = 0xfff1e9d6.toInt(),
        okBadgeBg = pine, timerStart = 0xff56a6a4.toInt(), timerEnd = pine,
        ink = inkColor, inkSecondary = 0xff534c3e.toInt(), muted = 0xff6b614f.toInt(),
        divider = 0xffded4bb.toInt(), expenseInk = vermilion, incomeInk = pine,
        collapsedPillBg = 0xfffae7cf.toInt(), collapsedPillInk = vermilion,
        collapsedIncomeBg = sage, collapsedIncomeInk = pine,
        selectedCatStart = 0xff377762.toInt(), selectedCatEnd = pine, selectedCatInk = paper,
        wellBg = 0xffeee6d4.toInt(), wellInk = inkColor, rippleColor = 0x342c7864,
        bookSelectedBg = sage, bookSelectedInk = pine, bookSelectedBorder = 0xff9bb5a0.toInt(),
        reimburseActiveBg = 0xffdeeff1.toInt(), reimburseActiveInk = 0xff246577.toInt(),
        reimburseActiveBorder = 0xff99c0c8.toInt(), undoBg = 0xfffae5d9.toInt(), undoInk = vermilion,
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            minimumHeight = dp(40)
            setPadding(dp(8), dp(4), dp(14), dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(canvas, 0xff244b3e.toInt())).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), brass)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(RiftShopArt.bitmap(context, if (loading) "nexus" else "reimburse"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(32), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 13f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(paper)
                fontFeatureSettings = "tnum"
                maxWidth = context.resources.displayMetrics.widthPixels - dp(88)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.RiftShopAlertDialog))
}
