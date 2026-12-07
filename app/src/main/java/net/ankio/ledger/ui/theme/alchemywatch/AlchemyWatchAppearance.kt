package net.ankio.ledger.ui.theme.alchemywatch

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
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

internal object AlchemyWatchAppearance : NativeAppearance {
    override val id = "theme-alchemy-watch"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val canvas = 0xfff8f5ee.toInt()
    override val systemBar = 0xffbddff0.toInt()
    override val windowStyle = R.style.AlchemyWatchTheme
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf3.toInt(), surfaceBorder = 0xffa5aaa9.toInt(), shadowColor = 0x38414749,
        headerStart = 0xffd7e6ea.toInt(), headerEnd = 0xfffffaec.toInt(), bookWellBg = 0xffeceae2.toInt(),
        okBadgeBg = 0xff367355.toInt(), timerStart = 0xffda9257.toInt(), timerEnd = 0xffaf3f2d.toInt(),
        ink = 0xff2a2926.toInt(), inkSecondary = 0xff4a4b45.toInt(), muted = 0xff675f54.toInt(),
        divider = 0xffd7d0c2.toInt(), expenseInk = 0xffa83624.toInt(), incomeInk = 0xff256447.toInt(),
        collapsedPillBg = 0xfff7e6db.toInt(), collapsedPillInk = 0xff9e3523.toInt(),
        collapsedIncomeBg = 0xffdfeee0.toInt(), collapsedIncomeInk = 0xff285e44.toInt(),
        selectedCatStart = 0xff4b7383.toInt(), selectedCatEnd = 0xff295770.toInt(), selectedCatInk = -1,
        wellBg = 0xfff0ede3.toInt(), wellInk = 0xff385969.toInt(), rippleColor = 0x2a417c97,
        bookSelectedBg = 0xffe2edf1.toInt(), bookSelectedInk = 0xff285971.toInt(), bookSelectedBorder = 0xffa2bdc6.toInt(),
        reimburseActiveBg = 0xffffe6d9.toInt(), reimburseActiveInk = 0xff963b29.toInt(), reimburseActiveBorder = 0xffd7a38c.toInt(),
        undoBg = 0xfff0e6ce.toInt(), undoInk = 0xff73542a.toInt(),
    )

    private fun bitmap(ctx: Context, part: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(ctx, "web/themes/$id/assets/objects/$part.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)) { "Unreadable watch artwork: $part" }
        }

    private fun illustration(ctx: Context, part: String) = ImageView(ctx).apply {
        setImageBitmap(bitmap(ctx, part))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val part = when (surface) {
                    NativePanelId.ABOUT -> "closed-watch"
                    NativePanelId.LICENSES -> "notebook"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.CSV_IMPORT -> "repair-ticket"
                    NativePanelId.DIAGNOSTICS, NativePanelId.DEBUG_CONNECTION -> "automail"
                    NativePanelId.OFFLINE_NOTICE -> "station"
                    NativePanelId.SHAKE_STATUS -> "inspection"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(illustration(context, part), 0,
                    LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(3).toFloat()
            setPadding(dp(7), dp(3), dp(13), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(
                capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd
            )).apply {
                cornerRadius = dp(19).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(illustration(context, if (loading) "closed-watch" else "repair-ticket"),
                LinearLayout.LayoutParams(dp(34), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(capsulePalette.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(78)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.AlchemyWatchAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "strongbox")))
}
