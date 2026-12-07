package net.ankio.ledger.ui.theme.twelfth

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

internal object CloudPatisserieAppearance : NativeAppearance {
    override val id = "theme-12"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.CloudPatisserieTheme
    override val canvas = 0xfff2f9ff.toInt()
    override val systemBar = 0xffcceafb.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdff.toInt(), surfaceBorder = 0xffc6dded.toInt(), shadowColor = 0x365a829b,
        headerStart = 0xffdbf0ff.toInt(), headerEnd = 0xfffff7fa.toInt(), bookWellBg = 0xffe8f3fc.toInt(),
        okBadgeBg = 0xffb73555.toInt(), timerStart = 0xffeb839a.toInt(), timerEnd = 0xffba3455.toInt(),
        ink = 0xff29283a.toInt(), inkSecondary = 0xff485667.toInt(), muted = 0xff566a7a.toInt(),
        divider = 0xffdbe8f2.toInt(), expenseInk = 0xffb02c4b.toInt(), incomeInk = 0xff217452.toInt(),
        collapsedPillBg = 0xffffe6ee.toInt(), collapsedPillInk = 0xffaa2c4a.toInt(),
        collapsedIncomeBg = 0xffdef5eb.toInt(), collapsedIncomeInk = 0xff216c4d.toInt(),
        selectedCatStart = 0xffd95170.toInt(), selectedCatEnd = 0xffb32d4d.toInt(), selectedCatInk = -1,
        wellBg = 0xffeaf4fb.toInt(), wellInk = 0xff38536b.toInt(), rippleColor = 0x3286b9db,
        bookSelectedBg = 0xffe2f2ff.toInt(), bookSelectedInk = 0xff2b6082.toInt(), bookSelectedBorder = 0xffa5cbe5.toInt(),
        reimburseActiveBg = 0xffffe7ed.toInt(), reimburseActiveInk = 0xff9f2946.toInt(), reimburseActiveBorder = 0xffe8afbe.toInt(),
        undoBg = 0xffffecf0.toInt(), undoInk = 0xff9c2d47.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(42)
            setPadding(dp(6), dp(3), dp(16), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(CloudPatisserieArt.bitmap(context, if (loading) "search" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.CloudPatisserieAlert))
}
