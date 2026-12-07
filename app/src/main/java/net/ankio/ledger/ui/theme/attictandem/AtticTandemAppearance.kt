package net.ankio.ledger.ui.theme.attictandem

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

internal object AtticTandemAppearance : NativeAppearance {
    override val id = "theme-attic-tandem-savings"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.AtticTandemTheme
    override val canvas = 0xfffaf3e9.toInt()
    override val systemBar = 0xfff4e2ce.toInt()
    override val darkSystemIcons = true

    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf5.toInt(), surfaceBorder = 0xffd4b69a.toInt(), shadowColor = 0x387e5336,
        headerStart = 0xfff3dbc1.toInt(), headerEnd = 0xfffff5ea.toInt(), bookWellBg = 0xfff4e9dc.toInt(),
        okBadgeBg = 0xff347359.toInt(), timerStart = 0xffd96547.toInt(), timerEnd = 0xff416f90.toInt(),
        ink = 0xff2d241e.toInt(), inkSecondary = 0xff56493e.toInt(), muted = 0xff736457.toInt(),
        divider = 0xffe5d4c4.toInt(), expenseInk = 0xffac3c29.toInt(), incomeInk = 0xff276447.toInt(),
        collapsedPillBg = 0xffffe6d8.toInt(), collapsedPillInk = 0xff983729.toInt(),
        collapsedIncomeBg = 0xffdeeee2.toInt(), collapsedIncomeInk = 0xff235d44.toInt(),
        selectedCatStart = 0xff537e98.toInt(), selectedCatEnd = 0xff315b77.toInt(), selectedCatInk = -1,
        wellBg = 0xfff6eadd.toInt(), wellInk = 0xff554638.toInt(), rippleColor = 0x274b6e89,
        bookSelectedBg = 0xffe2edf3.toInt(), bookSelectedInk = 0xff295675.toInt(), bookSelectedBorder = 0xffa7c2d1.toInt(),
        reimburseActiveBg = 0xfffce6da.toInt(), reimburseActiveInk = 0xff963c2a.toInt(), reimburseActiveBorder = 0xffddae96.toInt(),
        undoBg = 0xffeee2d1.toInt(), undoInk = 0xff654b35.toInt()
    )

    private val pieces = LruCache<String, Bitmap>(12)

    private fun bitmap(context: Context, name: String): Bitmap =
        pieces.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { pieces.put(name, it) }
        }

    private fun piece(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val art = when (surface) {
                    NativePanelId.PRIVACY -> "sealed"
                    NativePanelId.CSV_IMPORT -> "reimburse"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.DISABLE_RECOGNITION -> "workbench"
                    NativePanelId.SHAKE_STATUS -> "iou"
                    NativePanelId.OFFLINE_NOTICE -> "tray"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "gear"
                    NativePanelId.ABOUT -> "attic"
                    NativePanelId.LICENSES -> "books"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(piece(context, art), 0, LinearLayout.LayoutParams(dp(38), dp(35)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(4), dp(14), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            elevation = dp(3).toFloat()
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.surface)).apply {
                    cornerRadius = dp(16).toFloat()
                    setStroke(dp(1), p.surfaceBorder)
                }
            addView(piece(context, if (loading) "iou" else "posted"), LinearLayout.LayoutParams(dp(37), dp(33)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(p.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(80)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.AtticTandemAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "journal")))
}
