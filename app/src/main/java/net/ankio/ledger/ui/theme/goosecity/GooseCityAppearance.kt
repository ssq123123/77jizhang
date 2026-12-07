package net.ankio.ledger.ui.theme.goosecity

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

internal object GooseCityAppearance : NativeAppearance {
    override val id = "theme-goosecity-counter"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffff4e3.toInt()
    override val systemBar = 0xffc5e3f1.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.GooseCityWindow
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff7e9.toInt(), surfaceBorder = 0xffbb9060.toInt(), shadowColor = 0x47433127,
        headerStart = 0xffedd7ae.toInt(), headerEnd = 0xfffff3dd.toInt(), bookWellBg = 0xffe5eaeb.toInt(),
        okBadgeBg = 0xff286046.toInt(), timerStart = 0xffdf9e37.toInt(), timerEnd = 0xffae4827.toInt(),
        ink = 0xff2c2822.toInt(), inkSecondary = 0xff514639.toInt(), muted = 0xff725f4e.toInt(),
        divider = 0xffe4cda9.toInt(), expenseInk = 0xffa3321d.toInt(), incomeInk = 0xff246147.toInt(),
        collapsedPillBg = 0xfff5dfc8.toInt(), collapsedPillInk = 0xff943820.toInt(),
        collapsedIncomeBg = 0xffe0e9d8.toInt(), collapsedIncomeInk = 0xff285d45.toInt(),
        selectedCatStart = 0xff395a6a.toInt(), selectedCatEnd = 0xff203d4b.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2e5ce.toInt(), wellInk = 0xff4c4136.toInt(), rippleColor = 0x2c9e6a39,
        bookSelectedBg = 0xffe0e9ea.toInt(), bookSelectedInk = 0xff294755.toInt(), bookSelectedBorder = 0xff97aeb5.toInt(),
        reimburseActiveBg = 0xfffae3d4.toInt(), reimburseActiveInk = 0xff96331f.toInt(), reimburseActiveBorder = 0xffd4a480.toInt(),
        undoBg = 0xffecdac2.toInt(), undoInk = 0xff6d452d.toInt()
    )

    private val art = LruCache<String, Bitmap>(10)

    private fun objectView(context: Context, name: String): ImageView {
        val bitmap = art.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { decoded -> art.put(name, decoded) }
        }
        return ImageView(context).apply {
            setImageBitmap(bitmap)
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val badge = when (surface) {
                NativePanelId.DEBUG_CONNECTION, NativePanelId.SHAKE_STATUS -> "widget-voice"
                NativePanelId.DISABLE_RECOGNITION -> "lantern"
                NativePanelId.CSV_IMPORT -> "receipt"
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.DIAGNOSTICS -> "scale"
                NativePanelId.ABOUT -> "clerk"
                NativePanelId.LICENSES -> "journal"
                NativePanelId.OFFLINE_NOTICE -> "strongbox"
                // The payment confirmation owns a separate review header.
                NativePanelId.WECHAT_RECOGNITION -> return@apply
            }
            val heading = requireNotNull(dialog.window).decorView.findViewWithTag<LinearLayout>("mint-heading")
            heading.addView(objectView(context, badge), 0,
                LinearLayout.LayoutParams(dp(42), dp(38)).apply { marginEnd = dp(7) })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(46)
            setPadding(dp(7), dp(4), dp(14), dp(4))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface)).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(objectView(context, if (loading) "lantern" else "receipt"),
                LinearLayout.LayoutParams(dp(37), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxLines = 2
                maxWidth = context.resources.displayMetrics.widthPixels - dp(85)
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.GooseCityAlert))
}

