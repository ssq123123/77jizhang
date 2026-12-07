package net.ankio.ledger.ui.theme.sixth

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

internal object QqFarmAppearance : NativeAppearance {
    override val id = "theme-6"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.QqFarmAppTheme
    override val canvas = 0xfff8faef.toInt()
    override val systemBar = canvas
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffef7.toInt(), surfaceBorder = 0xffbecfaa.toInt(), shadowColor = 0x36516c32,
        headerStart = 0xffe5f2c8.toInt(), headerEnd = 0xfffffae9.toInt(), bookWellBg = 0xffe3efc9.toInt(),
        okBadgeBg = 0xff38723c.toInt(), timerStart = 0xff91b94d.toInt(), timerEnd = 0xff427e3e.toInt(),
        ink = 0xff262b1f.toInt(), inkSecondary = 0xff505641.toInt(), muted = 0xff62675a.toInt(),
        divider = 0xffdce3cb.toInt(), expenseInk = 0xffae4123.toInt(), incomeInk = 0xff2a663a.toInt(),
        collapsedPillBg = 0xffffebd8.toInt(), collapsedPillInk = 0xff973a21.toInt(),
        collapsedIncomeBg = 0xffe3f2d6.toInt(), collapsedIncomeInk = 0xff2a663a.toInt(),
        selectedCatStart = 0xff628e44.toInt(), selectedCatEnd = 0xff3b723b.toInt(), selectedCatInk = -1,
        wellBg = 0xffeff2e5.toInt(), wellInk = 0xff404a35.toInt(), rippleColor = 0x38549340,
        bookSelectedBg = 0xffe7f1d1.toInt(), bookSelectedInk = 0xff385d32.toInt(), bookSelectedBorder = 0xffb6cf98.toInt(),
        reimburseActiveBg = 0xfffbeac2.toInt(), reimburseActiveInk = 0xff79511d.toInt(), reimburseActiveBorder = 0xffdfc186.toInt(),
        undoBg = 0xffffe6d6.toInt(), undoInk = 0xffa23d25.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(40)
            setPadding(dp(8), dp(4), dp(14), dp(4))
            elevation = dp(4).toFloat()
            background = GradientDrawable().apply {
                setColor(capsulePalette.surface)
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(QqFarmArt.objectBitmap(context, if (loading) "reimburse" else "penguin"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(32), dp(32)).apply { marginEnd = dp(6) })
            addView(TextView(context).apply {
                text = message
                textSize = 13f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                fontFeatureSettings = "tnum"
                setSingleLine(true)
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = context.resources.displayMetrics.widthPixels - dp(96)
            })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.QqFarmAlertDialog))
}
