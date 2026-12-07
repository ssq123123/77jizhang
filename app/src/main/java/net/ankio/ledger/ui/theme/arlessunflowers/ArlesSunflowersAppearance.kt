package net.ankio.ledger.ui.theme.arlessunflowers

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

internal object ArlesSunflowersArt {
    const val CATEGORY_DIR = "web/themes/theme-arles-sunflowers/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun stillLife(context: Context, name: String): ImageView {
        val bitmap = cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-arles-sunflowers/art/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }
        return ImageView(context).apply {
            setImageBitmap(bitmap)
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
    }
}

internal object ArlesSunflowersAppearance : NativeAppearance {
    override val id = "theme-arles-sunflowers"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffff9ec.toInt()
    override val systemBar = 0xfffff7e4.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.ArlesSunflowersWindow
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf1.toInt(), surfaceBorder = 0xffd6ba78.toInt(), shadowColor = 0x346c4823,
        headerStart = 0xfffbe7ac.toInt(), headerEnd = 0xfffdf6e4.toInt(), bookWellBg = 0xfff5ecd6.toInt(),
        okBadgeBg = 0xff337052.toInt(), timerStart = 0xffeab23d.toInt(), timerEnd = 0xffb54d19.toInt(),
        ink = 0xff30291e.toInt(), inkSecondary = 0xff514b3e.toInt(), muted = 0xff6f6451.toInt(),
        divider = 0xffe5d5b4.toInt(), expenseInk = 0xffac401a.toInt(), incomeInk = 0xff246147.toInt(),
        collapsedPillBg = 0xffffe7cd.toInt(), collapsedPillInk = 0xff87391c.toInt(),
        collapsedIncomeBg = 0xffe1efdb.toInt(), collapsedIncomeInk = 0xff255b42.toInt(),
        selectedCatStart = 0xff3868a6.toInt(), selectedCatEnd = 0xff234b89.toInt(), selectedCatInk = -1,
        wellBg = 0xfff8f0df.toInt(), wellInk = 0xff554b36.toInt(), rippleColor = 0x28355791,
        bookSelectedBg = 0xffe4edf3.toInt(), bookSelectedInk = 0xff244d89.toInt(), bookSelectedBorder = 0xff8aa6c0.toInt(),
        reimburseActiveBg = 0xffe3eed7.toInt(), reimburseActiveInk = 0xff325f41.toInt(), reimburseActiveBorder = 0xffa2b88c.toInt(),
        undoBg = 0xfff9eac0.toInt(), undoInk = 0xff6e5018.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val art = when (surface) {
                NativePanelId.DEBUG_CONNECTION, NativePanelId.SHAKE_STATUS -> "microphone"
                NativePanelId.CSV_IMPORT -> "archive"
                NativePanelId.DISABLE_RECOGNITION -> "lens"
                NativePanelId.PRIVACY -> "lock"
                NativePanelId.DIAGNOSTICS -> "stats"
                NativePanelId.LICENSES -> "journal"
                NativePanelId.OFFLINE_NOTICE -> "envelope"
                NativePanelId.ABOUT -> "sunflowers"
                // Payment review installs its own header and receives the same palette.
                NativePanelId.WECHAT_RECOGNITION -> return@apply
            }
            val heading = requireNotNull(dialog.window).decorView.findViewWithTag<LinearLayout>("mint-heading")
            heading.addView(ArlesSunflowersArt.stillLife(context, art), 0,
                LinearLayout.LayoutParams(dp(39), dp(38)).apply { marginEnd = dp(6) })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(4), dp(14), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(ArlesSunflowersArt.stillLife(context, if (loading) "lens" else "envelope"),
                LinearLayout.LayoutParams(dp(37), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = (context.resources.displayMetrics.widthPixels - dp(80)).coerceAtLeast(dp(44))
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ArlesSunflowersAlert))
}
