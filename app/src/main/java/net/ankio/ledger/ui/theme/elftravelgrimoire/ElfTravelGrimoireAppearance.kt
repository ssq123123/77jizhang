package net.ankio.ledger.ui.theme.elftravelgrimoire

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

internal object ElfTravelGrimoireAppearance : NativeAppearance {
    override val id = "theme-elf-travel-grimoire"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.ElfTravelGrimoireAppTheme
    override val canvas = 0xfff8f1e7.toInt()
    override val systemBar = 0xffe8e5f2.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf3.toInt(), surfaceBorder = 0xffb79b6d.toInt(), shadowColor = 0x303d2b37,
        headerStart = 0xfff1e7da.toInt(), headerEnd = 0xffebe6f5.toInt(), bookWellBg = 0xfff5eadb.toInt(),
        okBadgeBg = 0xff356850.toInt(), timerStart = 0xffba9d68.toInt(), timerEnd = 0xff755195.toInt(),
        ink = 0xff322737.toInt(), inkSecondary = 0xff594d52.toInt(), muted = 0xff70636a.toInt(),
        divider = 0xffdfd1bd.toInt(), expenseInk = 0xffa24332.toInt(), incomeInk = 0xff31644f.toInt(),
        collapsedPillBg = 0xfffae5dd.toInt(), collapsedPillInk = 0xff913b2e.toInt(),
        collapsedIncomeBg = 0xffe2eee3.toInt(), collapsedIncomeInk = 0xff2e6049.toInt(),
        selectedCatStart = 0xff866298.toInt(), selectedCatEnd = 0xff573975.toInt(), selectedCatInk = -1,
        wellBg = 0xfff3ebdf.toInt(), wellInk = 0xff584852.toInt(), rippleColor = 0x2672528a,
        bookSelectedBg = 0xffeee5f3.toInt(), bookSelectedInk = 0xff593a71.toInt(), bookSelectedBorder = 0xffbfa7cb.toInt(),
        reimburseActiveBg = 0xfff9e6d8.toInt(), reimburseActiveInk = 0xff89422e.toInt(), reimburseActiveBorder = 0xffd4a388.toInt(),
        undoBg = 0xfff1e6cb.toInt(), undoInk = 0xff74532a.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val stamp = when (surface) {
                    NativePanelId.ABOUT, NativePanelId.LICENSES -> "books"
                    NativePanelId.CSV_IMPORT -> "installment"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "gear"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "credit"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "astrolabe"
                    NativePanelId.OFFLINE_NOTICE -> "reimburse"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(ElfTravelGrimoireArt.image(context, stamp), 0,
                    LinearLayout.LayoutParams(dp(35), dp(38)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(3).toFloat()
            setPadding(dp(8), dp(4), dp(12), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerEnd, p.surface, p.headerStart)).apply {
                cornerRadius = dp(15).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ElfTravelGrimoireArt.image(context, if (loading) "astrolabe" else "reimburse"),
                LinearLayout.LayoutParams(dp(32), dp(32)))
            addView(TextView(context).apply {
                text = message
                setTextColor(p.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(75)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ElfTravelGrimoireAlert))
            .setIcon(BitmapDrawable(context.resources, ElfTravelGrimoireArt.bitmap(context, "books")))
}

internal object ElfTravelGrimoireArt {
    const val CATEGORY_DIR = "web/themes/theme-elf-travel-grimoire/assets/category-icons"
    private val stamps = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap = stamps.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-elf-travel-grimoire/assets/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { stamps.put(name, it) }
        }

    fun image(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
}
