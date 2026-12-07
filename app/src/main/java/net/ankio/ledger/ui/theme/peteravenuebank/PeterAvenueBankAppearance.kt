package net.ankio.ledger.ui.theme.peteravenuebank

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

internal object PeterAvenueBankAppearance : NativeAppearance {
    override val id = "theme-peter-avenue-bank"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.PeterAvenueBankAppTheme
    override val canvas = 0xfffff2df.toInt()
    override val systemBar = 0xffb4e6ff.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaef.toInt(), surfaceBorder = 0xffc89a59.toInt(), shadowColor = 0x343e2537,
        headerStart = 0xffffe2c7.toInt(), headerEnd = 0xfff8e6f4.toInt(), bookWellBg = 0xfffff0d9.toInt(),
        okBadgeBg = 0xff25744f.toInt(), timerStart = 0xffe6ab54.toInt(), timerEnd = 0xffbc4862.toInt(),
        ink = 0xff362334.toInt(), inkSecondary = 0xff60444d.toInt(), muted = 0xff795e5c.toInt(),
        divider = 0xffe6cda7.toInt(), expenseInk = 0xffad3833.toInt(), incomeInk = 0xff24734e.toInt(),
        collapsedPillBg = 0xffffe4d9.toInt(), collapsedPillInk = 0xff9c322d.toInt(),
        collapsedIncomeBg = 0xffdff2df.toInt(), collapsedIncomeInk = 0xff216643.toInt(),
        selectedCatStart = 0xffab3e66.toInt(), selectedCatEnd = 0xff77385e.toInt(), selectedCatInk = -1,
        wellBg = 0xfffff0de.toInt(), wellInk = 0xff51384a.toInt(), rippleColor = 0x2db3485c,
        bookSelectedBg = 0xffe8effc.toInt(), bookSelectedInk = 0xff355889.toInt(), bookSelectedBorder = 0xff9eafd2.toInt(),
        reimburseActiveBg = 0xffffe8d6.toInt(), reimburseActiveInk = 0xff92452a.toInt(), reimburseActiveBorder = 0xffcf9c70.toInt(),
        undoBg = 0xfff6e6c5.toInt(), undoInk = 0xff704923.toInt()
    )

    private val art = LruCache<String, Bitmap>(12)

    private fun bitmap(context: Context, name: String): Bitmap =
        art.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)) { "Invalid Peter Avenue artwork: $name" }
                .also { art.put(name, it) }
        }

    private fun emblem(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val name = when (surface) {
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.CSV_IMPORT -> "journal"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "lens"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "receipt"
                    NativePanelId.ABOUT -> "branch"
                    NativePanelId.LICENSES -> "books"
                    NativePanelId.OFFLINE_NOTICE -> "quill"
                }
                requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                    .addView(emblem(context, name), 0,
                        LinearLayout.LayoutParams(dp(38), dp(36)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(4), dp(12), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.headerEnd)).apply {
                cornerRadius = dp(19).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(emblem(context, if (loading) "lens" else "receipt"), LinearLayout.LayoutParams(dp(33), dp(33)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(p.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(76)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(7) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PeterAvenueBankAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "journal")))
}
