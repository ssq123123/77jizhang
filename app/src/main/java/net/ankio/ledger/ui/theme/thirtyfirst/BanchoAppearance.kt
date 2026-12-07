package net.ankio.ledger.ui.theme.thirtyfirst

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

internal object BanchoAppearance : NativeAppearance {
    override val id = "theme-31"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.BanchoTheme
    override val canvas = 0xfffff9ed.toInt()
    override val systemBar = 0xffade1e7.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf5.toInt(), surfaceBorder = 0xffc69b71.toInt(), shadowColor = 0x35472b18,
        headerStart = 0xffdbf0f1.toInt(), headerEnd = 0xffffe8c7.toInt(), bookWellBg = 0xfff4e0bb.toInt(),
        okBadgeBg = 0xff236448.toInt(), timerStart = 0xffe67d4f.toInt(), timerEnd = 0xffa83e29.toInt(),
        ink = 0xff29221f.toInt(), inkSecondary = 0xff544638.toInt(), muted = 0xff746354.toInt(),
        divider = 0xffe8d9c7.toInt(), expenseInk = 0xff9d3b28.toInt(), incomeInk = 0xff25674b.toInt(),
        collapsedPillBg = 0xfffce9ce.toInt(), collapsedPillInk = 0xff753d24.toInt(),
        collapsedIncomeBg = 0xffd9f0e4.toInt(), collapsedIncomeInk = 0xff236448.toInt(),
        selectedCatStart = 0xffb74c31.toInt(), selectedCatEnd = 0xff9d3623.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4ecdf.toInt(), wellInk = 0xff544638.toInt(), rippleColor = 0x3377b4c2,
        bookSelectedBg = 0xffffe8bb.toInt(), bookSelectedInk = 0xff714522.toInt(), bookSelectedBorder = 0xffc69b71.toInt(),
        reimburseActiveBg = 0xffdeeff0.toInt(), reimburseActiveInk = 0xff235868.toInt(),
        reimburseActiveBorder = 0xffa5cbd1.toInt(), undoBg = 0xffffe4d0.toInt(), undoInk = 0xff8b3620.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(size: Int) = (context.resources.displayMetrics.density * size).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(3), dp(15), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.headerEnd)).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(BanchoArt.bitmap(context, if (loading) "reimburse" else "receipt"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(40), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(palette.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setSingleLine()
                maxWidth = context.resources.displayMetrics.widthPixels - dp(92)
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.BanchoAlert))
}

