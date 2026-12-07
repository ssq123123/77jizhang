package net.ankio.ledger.ui.theme.neikuabacus

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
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

internal object NeikuAbacusAppearance : NativeAppearance {
    override val id = "theme-neiku-abacus"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffcf2e6.toInt()
    override val systemBar = 0xfffaf0e4.toInt()
    override val windowStyle = R.style.NeikuAbacusTheme
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff7e8.toInt(), surfaceBorder = 0xffc09a68.toInt(), shadowColor = 0x4a4b291a,
        headerStart = 0xffefd6a8.toInt(), headerEnd = 0xfffff5e1.toInt(), bookWellBg = 0xfff5e5ca.toInt(),
        okBadgeBg = 0xff316453.toInt(), timerStart = 0xffbf8539.toInt(), timerEnd = 0xffaa3b27.toInt(),
        ink = 0xff312319.toInt(), inkSecondary = 0xff624b38.toInt(), muted = 0xff80694f.toInt(),
        divider = 0xffe4cfab.toInt(), expenseInk = 0xffa4341f.toInt(), incomeInk = 0xff285c4c.toInt(),
        collapsedPillBg = 0xfff5e2cd.toInt(), collapsedPillInk = 0xff813421.toInt(),
        collapsedIncomeBg = 0xffe0eadb.toInt(), collapsedIncomeInk = 0xff295946.toInt(),
        selectedCatStart = 0xff985033.toInt(), selectedCatEnd = 0xff733122.toInt(), selectedCatInk = -1,
        wellBg = 0xfff1e5d0.toInt(), wellInk = 0xff543d2d.toInt(), rippleColor = 0x297c4528,
        bookSelectedBg = 0xffe1ece4.toInt(), bookSelectedInk = 0xff305a50.toInt(), bookSelectedBorder = 0xffabc0af.toInt(),
        reimburseActiveBg = 0xfff9e5d1.toInt(), reimburseActiveInk = 0xff923820.toInt(), reimburseActiveBorder = 0xffd5aa7c.toInt(),
        undoBg = 0xffecdec7.toInt(), undoInk = 0xff704a33.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val colors = capsulePalette
        val artRoot = "web/themes/$id/assets/objects"
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(46)
            elevation = dp(4).toFloat()
            setPadding(dp(8), dp(4), dp(14), dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(colors.headerStart, colors.surface, colors.surface)).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), colors.surfaceBorder)
            }
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                val name = if (loading) "suanpan" else "cinnabar"
                net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$artRoot/$name.webp").use {
                    setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it)))
                }
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                scaleType = ImageView.ScaleType.FIT_CENTER
            }, LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(colors.ink)
                maxLines = 2
                maxWidth = context.resources.displayMetrics.widthPixels - dp(84)
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(7) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.NeikuAbacusAlert))
}
