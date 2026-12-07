package net.ankio.ledger.ui.theme.thirtyseventh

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

internal object EggyIslandAppearance : NativeAppearance {
    override val id = "theme-37"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.EggyIslandTheme
    override val canvas = 0xfffffdfb.toInt()
    override val systemBar = 0xffb3dbff.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = canvas, surfaceBorder = 0xffeacbbc.toInt(), shadowColor = 0x386a5265,
        headerStart = 0xffffead3.toInt(), headerEnd = 0xffece5ff.toInt(), bookWellBg = 0xffffe9ae.toInt(),
        okBadgeBg = 0xff33755b.toInt(), timerStart = 0xffffb960.toInt(), timerEnd = 0xffe36b36.toInt(),
        ink = 0xff312738.toInt(), inkSecondary = 0xff554b53.toInt(), muted = 0xff796975.toInt(),
        divider = 0xffefe1e6.toInt(), expenseInk = 0xffae3f24.toInt(), incomeInk = 0xff21694f.toInt(),
        collapsedPillBg = 0xffffe6da.toInt(), collapsedPillInk = 0xff9e3d22.toInt(),
        collapsedIncomeBg = 0xffdef5ea.toInt(), collapsedIncomeInk = 0xff24684c.toInt(),
        selectedCatStart = 0xffbc5129.toInt(), selectedCatEnd = 0xffa44529.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4edf5.toInt(), wellInk = 0xff5d455e.toInt(), rippleColor = 0x32de8b64,
        bookSelectedBg = 0xffffefbe.toInt(), bookSelectedInk = 0xff765123.toInt(), bookSelectedBorder = 0xffe7c88f.toInt(),
        reimburseActiveBg = 0xffe3f4ff.toInt(), reimburseActiveInk = 0xff32617f.toInt(),
        reimburseActiveBorder = 0xffbedcea.toInt(), undoBg = 0xffffe4d6.toInt(), undoInk = 0xff994026.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        val density = context.resources.displayMetrics.density
        fun dp(n: Int) = (n * density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(3), dp(15), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, canvas, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(25).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            addView(ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageBitmap(EggyIslandArt.bitmap(context, if (loading) "eggy" else "reimburse"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(36), dp(35)))
            addView(TextView(context).apply {
                text = message
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                setSingleLine()
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.EggyIslandAlert))
}
