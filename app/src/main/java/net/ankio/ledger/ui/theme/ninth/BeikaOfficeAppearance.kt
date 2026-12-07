package net.ankio.ledger.ui.theme.ninth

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

internal object BeikaOfficeAppearance : NativeAppearance {
    override val id = "theme-9"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.BeikaOfficeTheme
    override val systemBar = 0xff1b385e.toInt()
    override val canvas = systemBar
    override val darkSystemIcons = false
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf8.toInt(), surfaceBorder = 0xff98aec4.toInt(), shadowColor = 0x38203958,
        headerStart = 0xffdeebf7.toInt(), headerEnd = 0xfffafbfc.toInt(), bookWellBg = 0xffe5edf5.toInt(),
        okBadgeBg = 0xff2b6386.toInt(), timerStart = 0xff7094b8.toInt(), timerEnd = 0xff264d7a.toInt(),
        ink = 0xff18293f.toInt(), inkSecondary = 0xff36465a.toInt(), muted = 0xff58677a.toInt(),
        divider = 0xffc9d6e2.toInt(), expenseInk = 0xffb53425.toInt(), incomeInk = 0xff236846.toInt(),
        collapsedPillBg = 0xffffe9e2.toInt(), collapsedPillInk = 0xffa93826.toInt(),
        collapsedIncomeBg = 0xffe0f2e7.toInt(), collapsedIncomeInk = 0xff236846.toInt(),
        selectedCatStart = 0xff426d9c.toInt(), selectedCatEnd = 0xff233f64.toInt(), selectedCatInk = 0xffffffff.toInt(),
        wellBg = 0xffeaf0f6.toInt(), wellInk = 0xff213d60.toInt(), rippleColor = 0x304c779f,
        bookSelectedBg = 0xffe1ecf7.toInt(), bookSelectedInk = 0xff265482.toInt(), bookSelectedBorder = 0xff9dbbd4.toInt(),
        reimburseActiveBg = 0xffe1edf8.toInt(), reimburseActiveInk = 0xff245583.toInt(),
        reimburseActiveBorder = 0xff9ab6cf.toInt(), undoBg = 0xffffe8df.toInt(), undoInk = 0xff993729.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(40)
            setPadding(dp(7), dp(4), dp(13), dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(systemBar, 0xff355b82.toInt())).apply {
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), 0xff8fabc6.toInt())
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(BeikaOfficeArt.bitmap(context, if (loading) "glasses" else "reimburse"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(32), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 13f
                setTextColor(0xffffffff.toInt())
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.BeikaOfficeAlert))
}
