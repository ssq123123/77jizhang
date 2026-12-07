package net.ankio.ledger.ui.theme.thirtyfifth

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

internal object CourtAppearance : NativeAppearance {
    override val id = "theme-35"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.SpendingCourtTheme
    override val canvas = 0xfffffcf7.toInt()
    override val systemBar = 0xfff2d7b4.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = canvas, surfaceBorder = 0xffd5ba95.toInt(), shadowColor = 0x38553b29,
        headerStart = 0xffffe6c0.toInt(), headerEnd = 0xffedf2fa.toInt(), bookWellBg = 0xfffae6bd.toInt(),
        okBadgeBg = 0xff2d5588.toInt(), timerStart = 0xff7190bb.toInt(), timerEnd = 0xff2b5283.toInt(),
        ink = 0xff292733.toInt(), inkSecondary = 0xff4e4950.toInt(), muted = 0xff6e635e.toInt(),
        divider = 0xffe7dcca.toInt(), expenseInk = 0xffa43c32.toInt(), incomeInk = 0xff296950.toInt(),
        collapsedPillBg = 0xfffae3d4.toInt(), collapsedPillInk = 0xff873e2a.toInt(),
        collapsedIncomeBg = 0xffe2f1e9.toInt(), collapsedIncomeInk = 0xff266348.toInt(),
        selectedCatStart = 0xff466b9e.toInt(), selectedCatEnd = 0xff274a7b.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2ede6.toInt(), wellInk = 0xff534738.toInt(), rippleColor = 0x34557bad,
        bookSelectedBg = 0xffffeecf.toInt(), bookSelectedInk = 0xff70471a.toInt(), bookSelectedBorder = 0xffd3ad6c.toInt(),
        reimburseActiveBg = 0xffe8f0fb.toInt(), reimburseActiveInk = 0xff254873.toInt(),
        reimburseActiveBorder = 0xffadbfdb.toInt(), undoBg = 0xffe9eff8.toInt(), undoInk = 0xff2a4f81.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(8), dp(3), dp(16), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, canvas, palette.headerEnd)).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            addView(ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                setImageBitmap(CourtArt.bitmap(context, if (loading) "casefile" else "courthouse"))
            }, LinearLayout.LayoutParams(dp(37), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(palette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(92)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.SpendingCourtAlert))
}
