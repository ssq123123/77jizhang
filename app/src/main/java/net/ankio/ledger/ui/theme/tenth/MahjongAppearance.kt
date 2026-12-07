package net.ankio.ledger.ui.theme.tenth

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
import kotlin.math.roundToInt
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel

internal object MahjongAppearance : NativeAppearance {
    override val id = "theme-10"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.MahjongTheme
    override val systemBar = 0xff214d39.toInt()
    override val canvas = 0xfff7f4e9.toInt()
    override val darkSystemIcons = false
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf1.toInt(), surfaceBorder = 0xffc5a56b.toInt(), shadowColor = 0x383c3624,
        headerStart = 0xffe8f1df.toInt(), headerEnd = 0xfffff3d9.toInt(), bookWellBg = 0xfff4ebd4.toInt(),
        okBadgeBg = 0xff2b7149.toInt(), timerStart = 0xff79a867.toInt(), timerEnd = 0xff245e41.toInt(),
        ink = 0xff272820.toInt(), inkSecondary = 0xff4b4e41.toInt(), muted = 0xff656858.toInt(),
        divider = 0xffdfd9c4.toInt(), expenseInk = 0xffb43e28.toInt(), incomeInk = 0xff206843.toInt(),
        collapsedPillBg = 0xffffe7dc.toInt(), collapsedPillInk = 0xffa13722.toInt(),
        collapsedIncomeBg = 0xffe1f2dd.toInt(), collapsedIncomeInk = 0xff246540.toInt(),
        selectedCatStart = 0xff477d50.toInt(), selectedCatEnd = 0xff235f43.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4efdf.toInt(), wellInk = 0xff314d39.toInt(), rippleColor = 0x30487648,
        bookSelectedBg = 0xffe3f2df.toInt(), bookSelectedInk = 0xff225c3e.toInt(), bookSelectedBorder = 0xff9dbb91.toInt(),
        reimburseActiveBg = 0xffffe7d9.toInt(), reimburseActiveInk = 0xff963b26.toInt(),
        reimburseActiveBorder = 0xffd7a58d.toInt(), undoBg = 0xffffe8dd.toInt(), undoInk = 0xff9d3924.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(px: Int) = (px * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(4), dp(14), dp(4))
            minimumHeight = dp(42)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(0xff37694b.toInt(), systemBar)).apply {
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), 0xffd3b06a.toInt())
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(MahjongArt.bitmap(context, if (loading) "rack" else "reimburse"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(40), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(0xfffffae9.toInt())
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.MahjongAlert))
}
