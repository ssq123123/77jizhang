package net.ankio.ledger.ui.theme.thirtythird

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

internal object VillageTillAppearance : NativeAppearance {
    override val id = "theme-33"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.VillageTillTheme
    override val canvas = 0xfff5f6f1.toInt()
    override val systemBar = 0xffaddcf5.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffefb.toInt(), surfaceBorder = 0xffd9ded6.toInt(), shadowColor = 0x38546859,
        headerStart = 0xffe4f3fa.toInt(), headerEnd = 0xffffedcc.toInt(), bookWellBg = 0xffd9ebf6.toInt(),
        okBadgeBg = 0xff3e7853.toInt(), timerStart = 0xfff49c60.toInt(), timerEnd = 0xffc14e31.toInt(),
        ink = 0xff2d302b.toInt(), inkSecondary = 0xff535a51.toInt(), muted = 0xff636c61.toInt(),
        divider = 0xffe2e1d8.toInt(), expenseInk = 0xffa63f27.toInt(), incomeInk = 0xff2f6c50.toInt(),
        collapsedPillBg = 0xffffeadf.toInt(), collapsedPillInk = 0xff943b26.toInt(),
        collapsedIncomeBg = 0xffdfefe2.toInt(), collapsedIncomeInk = 0xff2b6747.toInt(),
        selectedCatStart = 0xff326e96.toInt(), selectedCatEnd = 0xff205981.toInt(), selectedCatInk = -1,
        wellBg = 0xfff3f1e9.toInt(), wellInk = 0xff53594e.toInt(), rippleColor = 0x306486a2,
        bookSelectedBg = 0xffffedb4.toInt(), bookSelectedInk = 0xff725019.toInt(), bookSelectedBorder = 0xffddbd70.toInt(),
        reimburseActiveBg = 0xffe2eff6.toInt(), reimburseActiveInk = 0xff245f88.toInt(),
        reimburseActiveBorder = 0xffbad5e6.toInt(), undoBg = 0xffffe7da.toInt(), undoInk = 0xff984229.toInt()
    )
    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(3), dp(16), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(VillageTillArt.bitmap(context, if (loading) "scanner" else "journal"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(37), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(94)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }
    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.VillageTillAlert))
}
