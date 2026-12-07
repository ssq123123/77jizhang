package net.ankio.ledger.ui.theme.changancrystalvault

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

internal object ChanganCrystalVaultAppearance : NativeAppearance {
    override val id = "theme-changan-crystal-vault"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.ChanganCrystalVaultTheme
    override val canvas = 0xfffaf3ef.toInt()
    override val systemBar = 0xffdaebfb.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf7.toInt(), surfaceBorder = 0xffd5ac70.toInt(), shadowColor = 0x38572b48,
        headerStart = 0xfff4ddee.toInt(), headerEnd = 0xfffff5df.toInt(), bookWellBg = 0xffffefde.toInt(),
        okBadgeBg = 0xff26715f.toInt(), timerStart = 0xffce9ae8.toInt(), timerEnd = 0xffa33c80.toInt(),
        ink = 0xff34262e.toInt(), inkSecondary = 0xff574653.toInt(), muted = 0xff736471.toInt(),
        divider = 0xffead8c3.toInt(), expenseInk = 0xffac3e2e.toInt(), incomeInk = 0xff226b54.toInt(),
        collapsedPillBg = 0xffffe7d9.toInt(), collapsedPillInk = 0xff913a26.toInt(),
        collapsedIncomeBg = 0xffdff2e7.toInt(), collapsedIncomeInk = 0xff256450.toInt(),
        selectedCatStart = 0xff9965a8.toInt(), selectedCatEnd = 0xff754075.toInt(), selectedCatInk = -1,
        wellBg = 0xfff6efee.toInt(), wellInk = 0xff544555.toInt(), rippleColor = 0x297d337f,
        bookSelectedBg = 0xfff1e4f5.toInt(), bookSelectedInk = 0xff723f82.toInt(), bookSelectedBorder = 0xffceb2d5.toInt(),
        reimburseActiveBg = 0xffffeadc.toInt(), reimburseActiveInk = 0xff963927.toInt(), reimburseActiveBorder = 0xffe3b69c.toInt(),
        undoBg = 0xffece7f6.toInt(), undoInk = 0xff63487b.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            // A gilt margin behind the real panel content, not an overlay or extra control.
            val margin = when (surface) {
                NativePanelId.PRIVACY, NativePanelId.OFFLINE_NOTICE -> 0xffe2f1eb.toInt()
                NativePanelId.CSV_IMPORT, NativePanelId.ABOUT, NativePanelId.LICENSES -> 0xffffecd9.toInt()
                else -> capsulePalette.headerStart
            }
            val rail = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(margin, capsulePalette.surface, capsulePalette.surface)).apply {
                cornerRadius = dp(11).toFloat()
                setStroke(dp(1), capsulePalette.divider)
            }
            val inset = android.graphics.drawable.InsetDrawable(rail, dp(9), dp(2), dp(9), dp(5))
            content.background = inset
            content.setPadding(dp(22), dp(12), dp(22), dp(20))
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(4), dp(14), dp(4))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.headerEnd)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            val seal = if (loading) "furnace" else "crystal-receipt"
            addView(ImageView(context).apply {
                net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$seal.webp").use {
                    setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it)))
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(palette.ink)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ChanganCrystalVaultAlert))
}
