package net.ankio.ledger.ui.theme.bubblekart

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

internal object BubbleKartAppearance : NativeAppearance {
    override val id = "theme-bubble-kart"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.BubbleKartAppTheme
    override val canvas = 0xffeef8ff.toInt()
    override val systemBar = 0xffa8e2ff.toInt()
    override val darkSystemIcons = true

    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffbfdff.toInt(), surfaceBorder = 0xffa5cde6.toInt(), shadowColor = 0x3435607e,
        headerStart = 0xffcaeaff.toInt(), headerEnd = 0xfffff1cf.toInt(), bookWellBg = 0xffe8f4fc.toInt(),
        okBadgeBg = 0xff207a59.toInt(), timerStart = 0xff57addf.toInt(), timerEnd = 0xff1f669d.toInt(),
        ink = 0xff192f43.toInt(), inkSecondary = 0xff3e5263.toInt(), muted = 0xff546d80.toInt(),
        divider = 0xffcfdfeb.toInt(), expenseInk = 0xffa6391c.toInt(), incomeInk = 0xff166446.toInt(),
        collapsedPillBg = 0xffffefdf.toInt(), collapsedPillInk = 0xff96391e.toInt(),
        collapsedIncomeBg = 0xffe0f7ee.toInt(), collapsedIncomeInk = 0xff165f49.toInt(),
        selectedCatStart = 0xff2879af.toInt(), selectedCatEnd = 0xff194c87.toInt(), selectedCatInk = -1,
        wellBg = 0xffedf7ff.toInt(), wellInk = 0xff23465f.toInt(), rippleColor = 0x2a327bad,
        bookSelectedBg = 0xffd9effe.toInt(), bookSelectedInk = 0xff164d7a.toInt(), bookSelectedBorder = 0xff86b9d8.toInt(),
        reimburseActiveBg = 0xfffeebdb.toInt(), reimburseActiveInk = 0xff9a401f.toInt(), reimburseActiveBorder = 0xffeab18d.toInt(),
        undoBg = 0xffffefba.toInt(), undoInk = 0xff704918.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val sign = when (surface) {
                    NativePanelId.CSV_IMPORT -> "receipt"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.DIAGNOSTICS, NativePanelId.DEBUG_CONNECTION -> "lockers"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "lens"
                    NativePanelId.ABOUT, NativePanelId.LICENSES -> "cottage"
                    NativePanelId.OFFLINE_NOTICE -> "kart-blue"
                }
                val row = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                row.addView(BubbleKartArt.image(context, sign), 0,
                    LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginEnd = dp(6) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        val p = capsulePalette
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(4), dp(14), dp(4))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(p.surface, p.headerStart, p.surface)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(BubbleKartArt.image(context, if (loading) "lens" else "receipt"),
                LinearLayout.LayoutParams(dp(34), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(p.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(78)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.BubbleKartAlert))
            .setIcon(BitmapDrawable(context.resources, BubbleKartArt.bitmap(context, "logbook")))
}

internal object BubbleKartArt {
    const val CATEGORY_DIR = "web/themes/theme-bubble-kart/assets/category-icons"
    private val stamps = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap = stamps.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-bubble-kart/assets/objects/$name.webp").use { source ->
            requireNotNull(BitmapFactory.decodeStream(source)).also { stamps.put(name, it) }
        }

    fun image(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
}
