package net.ankio.ledger.ui.theme.konohafrogpurse

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.LruCache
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

internal object KonohaFrogPurseAppearance : NativeAppearance {
    override val id = "theme-konoha-frog-purse"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.KonohaFrogPurseAppTheme
    override val canvas = 0xfffff2dd.toInt()
    override val systemBar = 0xffa6d9f6.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff7e7.toInt(), surfaceBorder = 0xffba9365.toInt(), shadowColor = 0x395c3920,
        headerStart = 0xfff3d5a5.toInt(), headerEnd = 0xfffff5df.toInt(), bookWellBg = 0xfff5e6c6.toInt(),
        okBadgeBg = 0xff436332.toInt(), timerStart = 0xffbe6539.toInt(), timerEnd = 0xff943920.toInt(),
        ink = 0xff35271d.toInt(), inkSecondary = 0xff5a4936.toInt(), muted = 0xff71604c.toInt(),
        divider = 0xffe4d1af.toInt(), expenseInk = 0xffac3622.toInt(), incomeInk = 0xff35632e.toInt(),
        collapsedPillBg = 0xffffe8d7.toInt(), collapsedPillInk = 0xff963720.toInt(),
        collapsedIncomeBg = 0xffe9efcf.toInt(), collapsedIncomeInk = 0xff38592b.toInt(),
        selectedCatStart = 0xffb74b28.toInt(), selectedCatEnd = 0xff97351f.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4e7ce.toInt(), wellInk = 0xff55442e.toInt(), rippleColor = 0x34ac4a2c,
        bookSelectedBg = 0xffe6edce.toInt(), bookSelectedInk = 0xff3f5e2d.toInt(), bookSelectedBorder = 0xff8fa974.toInt(),
        reimburseActiveBg = 0xffffead7.toInt(), reimburseActiveInk = 0xff8c3b22.toInt(), reimburseActiveBorder = 0xffce9a72.toInt(),
        undoBg = 0xfff6e7cd.toInt(), undoInk = 0xff704a2f.toInt()
    )

    private val illustrations = LruCache<String, Bitmap>(12)

    private fun bitmap(context: Context, asset: String): Bitmap =
        illustrations.get(asset) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$asset.webp").use { input ->
            requireNotNull(BitmapFactory.decodeStream(input)) { "Invalid Konoha artwork: $asset" }
                .also { illustrations.put(asset, it) }
        }

    private fun illustration(context: Context, asset: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, asset))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val asset = when (surface) {
                    NativePanelId.DEBUG_CONNECTION -> "objects/router"
                    NativePanelId.CSV_IMPORT -> "entries/books"
                    NativePanelId.DISABLE_RECOGNITION, NativePanelId.PRIVACY -> "objects/privacy-lock"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "objects/lens"
                    NativePanelId.DIAGNOSTICS -> "entries/gear"
                    NativePanelId.ABOUT -> "objects/purse-full"
                    NativePanelId.LICENSES -> "entries/subscriptions"
                    NativePanelId.OFFLINE_NOTICE -> "objects/messenger"
                }
                requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                    .addView(illustration(context, asset), 0,
                        LinearLayout.LayoutParams(dp(37), dp(34)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(42)
            setPadding(dp(6), dp(4), dp(14), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface)).apply {
                cornerRadius = dp(15).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(illustration(context, if (loading) "objects/lens" else "entries/reimburse"),
                LinearLayout.LayoutParams(dp(34), dp(30)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(p.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(76)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.KonohaFrogPurseAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "entries/books")))
}
