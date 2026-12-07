package net.ankio.ledger.ui.theme.unicornchart

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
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

internal object UnicornChartAppearance : NativeAppearance {
    override val id = "theme-unicorn-chart-log"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffcf6e7.toInt()
    override val systemBar = 0xffabd9e6.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.UnicornChartWindow
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaed.toInt(), surfaceBorder = 0xff667779.toInt(), shadowColor = 0x45253e49,
        headerStart = 0xffd6e9e9.toInt(), headerEnd = 0xfffcf6e7.toInt(), bookWellBg = 0xffdcebee.toInt(),
        okBadgeBg = 0xff2f6950.toInt(), timerStart = 0xffe4a344.toInt(), timerEnd = 0xffb34029.toInt(),
        ink = 0xff252b2c.toInt(), inkSecondary = 0xff455055.toInt(), muted = 0xff5b6663.toInt(),
        divider = 0xffd3c8af.toInt(), expenseInk = 0xffa73624.toInt(), incomeInk = 0xff236048.toInt(),
        collapsedPillBg = 0xffffe2ca.toInt(), collapsedPillInk = 0xff91321f.toInt(),
        collapsedIncomeBg = 0xffdbecdf.toInt(), collapsedIncomeInk = 0xff255c45.toInt(),
        selectedCatStart = 0xff366d82.toInt(), selectedCatEnd = 0xff285468.toInt(), selectedCatInk = -1,
        wellBg = 0xfff3ead5.toInt(), wellInk = 0xff424d4f.toInt(), rippleColor = 0x35378aa2,
        bookSelectedBg = 0xffdcecf0.toInt(), bookSelectedInk = 0xff26536a.toInt(), bookSelectedBorder = 0xff8eafba.toInt(),
        reimburseActiveBg = 0xffffe5cf.toInt(), reimburseActiveInk = 0xff8b321f.toInt(), reimburseActiveBorder = 0xffc19175.toInt(),
        undoBg = 0xffeee2c6.toInt(), undoInk = 0xff634928.toInt()
    )

    private val pieces = LruCache<String, Bitmap>(12)
    private fun illustration(context: Context, name: String) = ImageView(context).apply {
        val piece = pieces.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/${UnicornChartAppearance.id}/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { bitmap -> pieces.put(name, bitmap) }
        }
        setImageBitmap(piece)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        scaleType = ImageView.ScaleType.FIT_CENTER
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val mark = when (surface) {
                NativePanelId.CSV_IMPORT -> "receipt"
                NativePanelId.DEBUG_CONNECTION, NativePanelId.SHAKE_STATUS -> "widget-voice"
                NativePanelId.DISABLE_RECOGNITION -> "buoy"
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.DIAGNOSTICS -> "lens"
                NativePanelId.ABOUT -> "ship"
                NativePanelId.LICENSES -> "logbook"
                NativePanelId.OFFLINE_NOTICE -> "beacon"
                // The payment review supplies its own themed heading.
                NativePanelId.WECHAT_RECOGNITION -> return@apply
            }
            val heading = requireNotNull(dialog.window).decorView.findViewWithTag<LinearLayout>("mint-heading")
            heading.addView(illustration(context, mark), 0,
                LinearLayout.LayoutParams(dp(40), dp(37)).apply { marginEnd = dp(8) })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(46)
            setPadding(dp(7), dp(4), dp(14), dp(4))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable().apply {
                setColor(capsulePalette.surface)
                setStroke(dp(1), capsulePalette.surfaceBorder)
                cornerRadius = dp(14).toFloat()
            }
            addView(illustration(context, if (loading) "lens" else "receipt"), LinearLayout.LayoutParams(dp(38), dp(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxLines = 2
                maxWidth = context.resources.displayMetrics.widthPixels - dp(84)
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(7) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.UnicornChartAlert))
}

