package net.ankio.ledger.ui.theme.twentyeighth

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

internal object PawpsicleStandAppearance : NativeAppearance {
    override val id = "theme-28"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.PawpsicleStandTheme
    override val canvas = 0xffFFFDF9.toInt()
    override val systemBar = 0xff9DDEF0.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xffFFFDF9.toInt(), surfaceBorder = 0xffD0E6DE.toInt(), shadowColor = 0x34565D50,
        headerStart = 0xffE3F7F3.toInt(), headerEnd = 0xffFFF0D6.toInt(), bookWellBg = 0xffE0F3ED.toInt(),
        okBadgeBg = 0xffB93449.toInt(), timerStart = 0xffFF8290.toInt(), timerEnd = 0xffFF4757.toInt(),
        ink = 0xff28221F.toInt(), inkSecondary = 0xff4C4943.toInt(), muted = 0xff686960.toInt(),
        divider = 0xffDEEBE3.toInt(), expenseInk = 0xffAC2C41.toInt(), incomeInk = 0xff226949.toInt(),
        collapsedPillBg = 0xffFFE2E0.toInt(), collapsedPillInk = 0xff992A3B.toInt(),
        collapsedIncomeBg = 0xffDAF2E6.toInt(), collapsedIncomeInk = 0xff226348.toInt(),
        selectedCatStart = 0xffE75063.toInt(), selectedCatEnd = 0xffBB3046.toInt(), selectedCatInk = -1,
        wellBg = 0xffEBF6F1.toInt(), wellInk = 0xff425A50.toInt(), rippleColor = 0x30FF4757,
        bookSelectedBg = 0xffFFE9E5.toInt(), bookSelectedInk = 0xff9F293E.toInt(), bookSelectedBorder = 0xffF2B5B8.toInt(),
        reimburseActiveBg = 0xffDFF3E8.toInt(), reimburseActiveInk = 0xff22664B.toInt(),
        reimburseActiveBorder = 0xffADD5C2.toInt(), undoBg = 0xffFFE1DF.toInt(), undoInk = 0xff9D283A.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(3), dp(15), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(PawpsicleStandArt.bitmap(context, if (loading) "books" else "nick"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PawpsicleStandAlert))
}
