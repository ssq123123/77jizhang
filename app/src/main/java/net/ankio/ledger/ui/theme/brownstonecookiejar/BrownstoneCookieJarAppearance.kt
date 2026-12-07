package net.ankio.ledger.ui.theme.brownstonecookiejar

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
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

internal object BrownstoneCookieJarAppearance : NativeAppearance {
    override val id = "theme-brownstone-cookie-jar"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.BrownstoneCookieJarTheme
    override val canvas = 0xfff6e7cd.toInt()
    override val systemBar = 0xff503124.toInt()
    override val darkSystemIcons = false
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff7e8.toInt(), surfaceBorder = 0xffc5a377.toInt(), shadowColor = 0x405d371c,
        headerStart = 0xffe5d4b7.toInt(), headerEnd = 0xfffff8e8.toInt(), bookWellBg = 0xffefe5d3.toInt(),
        okBadgeBg = 0xff306246.toInt(), timerStart = 0xffd9a14b.toInt(), timerEnd = 0xffa53a25.toInt(),
        ink = 0xff20283a.toInt(), inkSecondary = 0xff4b453e.toInt(), muted = 0xff706557.toInt(),
        divider = 0xffdfcaaa.toInt(), expenseInk = 0xffab3425.toInt(), incomeInk = 0xff285e3d.toInt(),
        collapsedPillBg = 0xfffae5d3.toInt(), collapsedPillInk = 0xff913321.toInt(),
        collapsedIncomeBg = 0xffdeecd6.toInt(), collapsedIncomeInk = 0xff2b5c3c.toInt(),
        selectedCatStart = 0xff456087.toInt(), selectedCatEnd = 0xff2e446a.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4e7cf.toInt(), wellInk = 0xff504535.toInt(), rippleColor = 0x29435778,
        bookSelectedBg = 0xffe0e7ef.toInt(), bookSelectedInk = 0xff2e466f.toInt(), bookSelectedBorder = 0xffa7b8cf.toInt(),
        reimburseActiveBg = 0xfff9e2cc.toInt(), reimburseActiveInk = 0xff963922.toInt(), reimburseActiveBorder = 0xffd5ac85.toInt(),
        undoBg = 0xffece2ce.toInt(), undoInk = 0xff644f35.toInt(),
    )

    private val marks = LruCache<String, Bitmap>(10)
    private fun mark(context: Context, name: String): Bitmap = marks[name]
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { bitmap -> marks.put(name, bitmap) }
        }

    private fun icon(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(mark(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val piece = when (surface) {
                    NativePanelId.PRIVACY -> "privacy-lock"
                    NativePanelId.CSV_IMPORT -> "reimburse"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.DISABLE_RECOGNITION -> "register"
                    NativePanelId.SHAKE_STATUS, NativePanelId.OFFLINE_NOTICE -> "bell"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "gear"
                    NativePanelId.ABOUT -> "store"
                    NativePanelId.LICENSES -> "journal"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(icon(context, piece), 0, LinearLayout.LayoutParams(dp(38), dp(34)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            minimumHeight = dp(44)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(4), dp(14), dp(4))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.surface)).apply {
                    cornerRadius = dp(14).toFloat()
                    setStroke(dp(1), capsulePalette.surfaceBorder)
                }
            addView(icon(context, if (loading) "register" else "reimburse"), LinearLayout.LayoutParams(dp(36), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(76)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.BrownstoneCookieJarAlert))
            .setIcon(BitmapDrawable(context.resources, mark(context, "journal")))
}
