package net.ankio.ledger.ui.theme.northseabirch

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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

internal object NorthseaBirchAppearance : NativeAppearance {
    override val id = "theme-northsea-birch-harbor"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.NorthseaBirchHarborTheme
    override val canvas = 0xfffbf7f1.toInt()
    override val systemBar = 0xffd4e9f4.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf4.toInt(), surfaceBorder = 0xffc4ac88.toInt(), shadowColor = 0x344b493b,
        headerStart = 0xffdfede5.toInt(), headerEnd = 0xfffff6e8.toInt(), bookWellBg = 0xfff3e5d0.toInt(),
        okBadgeBg = 0xff196749.toInt(), timerStart = 0xff45957f.toInt(), timerEnd = 0xff176246.toInt(),
        ink = 0xff28271f.toInt(), inkSecondary = 0xff564f43.toInt(), muted = 0xff71695f.toInt(),
        divider = 0xffe5dac8.toInt(), expenseInk = 0xffb03920.toInt(), incomeInk = 0xff146344.toInt(),
        collapsedPillBg = 0xffffe9db.toInt(), collapsedPillInk = 0xff9a391f.toInt(),
        collapsedIncomeBg = 0xffdceee1.toInt(), collapsedIncomeInk = 0xff175f44.toInt(),
        selectedCatStart = 0xff297e61.toInt(), selectedCatEnd = 0xff165d47.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4ebdc.toInt(), wellInk = 0xff4d463d.toInt(), rippleColor = 0x2c12795a,
        bookSelectedBg = 0xffe5f0e7.toInt(), bookSelectedInk = 0xff1a624b.toInt(), bookSelectedBorder = 0xffa0b9a7.toInt(),
        reimburseActiveBg = 0xffffe9d9.toInt(), reimburseActiveInk = 0xff943b23.toInt(), reimburseActiveBorder = 0xffdfb49b.toInt(),
        undoBg = 0xffe7edf0.toInt(), undoInk = 0xff385765.toInt()
    )

    private val pieces = LruCache<String, Bitmap>(12)

    private fun ornament(context: Context, name: String) = ImageView(context).apply {
        val image = pieces.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { decoded -> pieces.put(name, decoded) }
        }
        setImageBitmap(image)
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            // The payment review owns its own title, focus handling and confirmation controls.
            val name = when (surface) {
                NativePanelId.ABOUT -> "boathouse"
                NativePanelId.LICENSES -> "logbook"
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.DIAGNOSTICS -> "compass"
                NativePanelId.CSV_IMPORT -> "chart"
                NativePanelId.DEBUG_CONNECTION, NativePanelId.SHAKE_STATUS -> "widget-voice"
                NativePanelId.DISABLE_RECOGNITION -> "knot"
                NativePanelId.OFFLINE_NOTICE -> "boat"
                NativePanelId.WECHAT_RECOGNITION -> return@apply
            }
            val header = requireNotNull(dialog.window).decorView.findViewWithTag<LinearLayout>("mint-heading")
            header.addView(ornament(context, name), 0, LinearLayout.LayoutParams(dp(39), dp(39)).apply {
                marginEnd = dp(8)
            })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun px(d: Int) = (context.resources.displayMetrics.density * d).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = px(46)
            setPadding(px(7), px(4), px(15), px(4))
            elevation = px(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.headerEnd)).apply {
                cornerRadius = px(22).toFloat()
                setStroke(px(1), p.surfaceBorder)
            }
            // Neither reading a payment nor offering it for review means a bill was saved.
            addView(ornament(context, if (loading) "compass" else "logbook"), LinearLayout.LayoutParams(px(39), px(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(p.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - px(88)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = px(7) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.NorthseaBirchHarborAlert))
}
