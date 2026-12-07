package net.ankio.ledger.ui.theme.twentyfifth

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

internal object ToyStoryAppearance : NativeAppearance {
    override val id = "theme-25"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.ToyStoryTheme
    override val canvas = 0xfffffdf8.toInt()
    override val systemBar = 0xff56a8e8.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf8.toInt(), surfaceBorder = 0xffdcc399.toInt(), shadowColor = 0x38584937,
        headerStart = 0xffd4edfc.toInt(), headerEnd = 0xfffff3d9.toInt(), bookWellBg = 0xffffe7b6.toInt(),
        okBadgeBg = 0xff276655.toInt(), timerStart = 0xffefbc54.toInt(), timerEnd = 0xffae4959.toInt(),
        ink = 0xff302421.toInt(), inkSecondary = 0xff55443b.toInt(), muted = 0xff705f55.toInt(),
        divider = 0xffe8d8c1.toInt(), expenseInk = 0xffa2384a.toInt(), incomeInk = 0xff196249.toInt(),
        collapsedPillBg = 0xffffe3e2.toInt(), collapsedPillInk = 0xff842f40.toInt(),
        collapsedIncomeBg = 0xffd8f0df.toInt(), collapsedIncomeInk = 0xff235f45.toInt(),
        selectedCatStart = 0xffa33b50.toInt(), selectedCatEnd = 0xff893347.toInt(), selectedCatInk = -1,
        wellBg = 0xfff6eede.toInt(), wellInk = 0xff5b483a.toInt(), rippleColor = 0x38639bc8,
        bookSelectedBg = 0xffdfedfa.toInt(), bookSelectedInk = 0xff285a7b.toInt(), bookSelectedBorder = 0xff9cc6df.toInt(),
        reimburseActiveBg = 0xffffedb6.toInt(), reimburseActiveInk = 0xff745219.toInt(),
        reimburseActiveBorder = 0xffd7b970.toInt(), undoBg = 0xffffe1dd.toInt(), undoInk = 0xff923348.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(3), dp(14), dp(3))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, canvas, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(ToyStoryArt.bitmap(context, if (loading) "journal" else "hamm"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(40), dp(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ToyStoryAlert))
}
