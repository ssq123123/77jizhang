package net.ankio.ledger.ui.theme.forestguild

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

internal object ForestGuildAppearance : NativeAppearance {
    override val id = "theme-forest-guild"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.ForestGuildAppTheme
    override val canvas = 0xfff7f8ed.toInt()
    override val systemBar = 0xffd9edee.toInt()
    override val darkSystemIcons = true

    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffcfaef.toInt(), surfaceBorder = 0xffa1bba4.toInt(), shadowColor = 0x34485948,
        headerStart = 0xffd6e9e1.toInt(), headerEnd = 0xffedf4e4.toInt(), bookWellBg = 0xffe0ebdc.toInt(),
        okBadgeBg = 0xff3a7555.toInt(), timerStart = 0xffa3b779.toInt(), timerEnd = 0xff4f826b.toInt(),
        ink = 0xff302e26.toInt(), inkSecondary = 0xff4c5b4b.toInt(), muted = 0xff657463.toInt(),
        divider = 0xffd6dccb.toInt(), expenseInk = 0xffae4633.toInt(), incomeInk = 0xff286446.toInt(),
        collapsedPillBg = 0xfff3e3d2.toInt(), collapsedPillInk = 0xff913d2e.toInt(),
        collapsedIncomeBg = 0xffdcead7.toInt(), collapsedIncomeInk = 0xff295e42.toInt(),
        selectedCatStart = 0xff526f51.toInt(), selectedCatEnd = 0xff355e4b.toInt(), selectedCatInk = -1,
        wellBg = 0xfff0f0e2.toInt(), wellInk = 0xff475346.toInt(), rippleColor = 0x294d7960,
        bookSelectedBg = 0xffdfedda.toInt(), bookSelectedInk = 0xff305e45.toInt(), bookSelectedBorder = 0xffa3bba0.toInt(),
        reimburseActiveBg = 0xfffcebdc.toInt(), reimburseActiveInk = 0xff99452e.toInt(), reimburseActiveBorder = 0xffdbb198.toInt(),
        undoBg = 0xffeadfc7.toInt(), undoInk = 0xff655030.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val mark = when (surface) {
                    NativePanelId.CSV_IMPORT -> "archive"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.DIAGNOSTICS, NativePanelId.DEBUG_CONNECTION -> "health-kit"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "search-lens"
                    NativePanelId.ABOUT, NativePanelId.LICENSES -> "guild-token"
                    NativePanelId.OFFLINE_NOTICE -> "messenger"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(ForestGuildArt.image(context, mark), 0,
                    LinearLayout.LayoutParams(dp(32), dp(36)).apply { marginEnd = dp(6) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(42)
            setPadding(dp(5), dp(4), dp(13), dp(4))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface)).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ForestGuildArt.image(context, if (loading) "search-lens" else "messenger"),
                LinearLayout.LayoutParams(dp(36), dp(32)))
            addView(TextView(context).apply {
                text = message
                setTextColor(p.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(76)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ForestGuildAlert))
            .setIcon(BitmapDrawable(context.resources, ForestGuildArt.bitmap(context, "archive")))
}

internal object ForestGuildArt {
    const val CATEGORY_DIR = "web/themes/theme-forest-guild/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-forest-guild/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun image(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
}
