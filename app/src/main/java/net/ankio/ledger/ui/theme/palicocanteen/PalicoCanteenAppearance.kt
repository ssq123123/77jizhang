package net.ankio.ledger.ui.theme.palicocanteen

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

internal object PalicoCanteenAppearance : NativeAppearance {
    override val id = "theme-palico-canteen"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.PalicoCanteenTheme
    override val canvas = 0xfffff6e7.toInt()
    override val systemBar = 0xfff6e8d0.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaef.toInt(), surfaceBorder = 0xffb48e58.toInt(), shadowColor = 0x3d5e402c,
        headerStart = 0xfff0d5a4.toInt(), headerEnd = 0xfffff3dc.toInt(), bookWellBg = 0xfff3e5cd.toInt(),
        okBadgeBg = 0xff356c50.toInt(), timerStart = 0xffdd8d42.toInt(), timerEnd = 0xffac452a.toInt(),
        ink = 0xff32241b.toInt(), inkSecondary = 0xff63472e.toInt(), muted = 0xff79634d.toInt(),
        divider = 0xffe6d3b7.toInt(), expenseInk = 0xffa53e25.toInt(), incomeInk = 0xff236347.toInt(),
        collapsedPillBg = 0xfffce7cd.toInt(), collapsedPillInk = 0xff944024.toInt(),
        collapsedIncomeBg = 0xffdfeddb.toInt(), collapsedIncomeInk = 0xff2c6248.toInt(),
        selectedCatStart = 0xffbb6536.toInt(), selectedCatEnd = 0xff934226.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4eada.toInt(), wellInk = 0xff60472f.toInt(), rippleColor = 0x297b512f,
        bookSelectedBg = 0xffe1ecea.toInt(), bookSelectedInk = 0xff285d65.toInt(), bookSelectedBorder = 0xffabc7c4.toInt(),
        reimburseActiveBg = 0xffffe7cf.toInt(), reimburseActiveInk = 0xff913d26.toInt(), reimburseActiveBorder = 0xffd4a678.toInt(),
        undoBg = 0xfff0e2c8.toInt(), undoInk = 0xff654423.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        val icon = if (loading) "guild-flag" else "commission-stall"
        return LinearLayout(context).apply {
            minimumHeight = dp(44)
            gravity = Gravity.CENTER_VERTICAL
            elevation = dp(3).toFloat()
            setPadding(dp(7), dp(3), dp(13), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface)).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                val bitmap = net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-palico-canteen/assets/objects/$icon.webp")
                    .use { requireNotNull(BitmapFactory.decodeStream(it)) }
                setImageBitmap(bitmap)
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = resources.displayMetrics.widthPixels - dp(76)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PalicoCanteenAlert))
}
