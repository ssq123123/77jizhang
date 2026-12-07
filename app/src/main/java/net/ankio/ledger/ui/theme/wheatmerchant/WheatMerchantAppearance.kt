package net.ankio.ledger.ui.theme.wheatmerchant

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
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel
import kotlin.math.roundToInt

internal object WheatMerchantAppearance : NativeAppearance {
    override val id = "theme-wheat-merchant"
    override val windowStyle = R.style.WheatMerchantTheme
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffbf0da.toInt()
    override val systemBar = 0xfff7e9d1.toInt()
    override val darkSystemIcons = true

    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff7e8.toInt(), surfaceBorder = 0xffc3a074.toInt(), shadowColor = 0x36543522,
        headerStart = 0xfff9eacc.toInt(), headerEnd = 0xfff0ddba.toInt(), bookWellBg = 0xfff3e3c5.toInt(),
        okBadgeBg = 0xff3d6745.toInt(), timerStart = 0xffca994f.toInt(), timerEnd = 0xffa04429.toInt(),
        ink = 0xff39251b.toInt(), inkSecondary = 0xff604633.toInt(), muted = 0xff705843.toInt(),
        divider = 0xffdfcaac.toInt(), expenseInk = 0xff993824.toInt(), incomeInk = 0xff396147.toInt(),
        collapsedPillBg = 0xfff8e4cd.toInt(), collapsedPillInk = 0xff87331d.toInt(),
        collapsedIncomeBg = 0xffe4ebd7.toInt(), collapsedIncomeInk = 0xff365e42.toInt(),
        selectedCatStart = 0xffa34b30.toInt(), selectedCatEnd = 0xff7f321f.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4e8d3.toInt(), wellInk = 0xff654834.toInt(), rippleColor = 0x307b542f,
        bookSelectedBg = 0xfff5e4c6.toInt(), bookSelectedInk = 0xff824023.toInt(), bookSelectedBorder = 0xffbc925d.toInt(),
        reimburseActiveBg = 0xfff7dfc9.toInt(), reimburseActiveInk = 0xff8b3825.toInt(), reimburseActiveBorder = 0xffc79976.toInt(),
        undoBg = 0xffe9e4d6.toInt(), undoInk = 0xff5e5141.toInt()
    )

    private val marks = LruCache<String, Bitmap>(10)

    private fun mark(context: Context, key: String): Bitmap =
        marks.get(key) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$key.webp").use { input ->
            requireNotNull(BitmapFactory.decodeStream(input)).also { marks.put(key, it) }
        }

    private fun art(context: Context, key: String) = ImageView(context).apply {
        setImageBitmap(mark(context, key))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val parcel = when (surface) {
                    NativePanelId.PRIVACY -> "privacy-lock"
                    NativePanelId.CSV_IMPORT -> "reimburse"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "gear"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.DISABLE_RECOGNITION -> "journal"
                    NativePanelId.SHAKE_STATUS -> "widget-voice"
                    NativePanelId.ABOUT, NativePanelId.LICENSES -> "books"
                    NativePanelId.OFFLINE_NOTICE -> "cooling"
                }
                val header = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                header.addView(art(context, parcel), 0, LinearLayout.LayoutParams(dp(33), dp(35)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            minimumHeight = dp(44)
            setPadding(dp(7), dp(3), dp(14), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.headerEnd)).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            elevation = dp(3).toFloat()
            addView(art(context, if (loading) "journal" else "reimburse"), LinearLayout.LayoutParams(dp(35), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(p.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxLines = 2
                maxWidth = context.resources.displayMetrics.widthPixels - dp(80)
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.WheatMerchantAlert))
            .setIcon(BitmapDrawable(context.resources, mark(context, "books")))
}
