package net.ankio.ledger.ui.theme.pelletmaze

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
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

internal object PelletMazeAppearance : NativeAppearance {
    override val id = "theme-pellet-maze"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.PelletMazeTheme
    override val canvas = 0xfffff9f6.toInt()
    override val systemBar = 0xfffff3ee.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaf8.toInt(), surfaceBorder = 0xffd8cbdc.toInt(), shadowColor = 0x33453466,
        headerStart = 0xffffe9e0.toInt(), headerEnd = 0xffeeedff.toInt(), bookWellBg = 0xffeeedfe.toInt(),
        okBadgeBg = 0xff247052.toInt(), timerStart = 0xffffc72c.toInt(), timerEnd = 0xffdb6729.toInt(),
        ink = 0xff262133.toInt(), inkSecondary = 0xff51495a.toInt(), muted = 0xff6c6272.toInt(),
        divider = 0xffe5dce6.toInt(), expenseInk = 0xffaa3028.toInt(), incomeInk = 0xff176449.toInt(),
        collapsedPillBg = 0xffffede9.toInt(), collapsedPillInk = 0xffa03530.toInt(),
        collapsedIncomeBg = 0xffdcf5e8.toInt(), collapsedIncomeInk = 0xff1d6148.toInt(),
        selectedCatStart = 0xff485bc5.toInt(), selectedCatEnd = 0xff293c98.toInt(), selectedCatInk = -1,
        wellBg = 0xfffff1e8.toInt(), wellInk = 0xff584333.toInt(), rippleColor = 0x263546be,
        bookSelectedBg = 0xffe9e9ff.toInt(), bookSelectedInk = 0xff293e98.toInt(), bookSelectedBorder = 0xffb6b8e8.toInt(),
        reimburseActiveBg = 0xffffe9df.toInt(), reimburseActiveInk = 0xff982f27.toInt(), reimburseActiveBorder = 0xffeab5a6.toInt(),
        undoBg = 0xffffefbd.toInt(), undoInk = 0xff68450e.toInt(),
    )

    private fun bitmap(context: Context, piece: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$piece.webp").use { requireNotNull(BitmapFactory.decodeStream(it)) }

    private fun art(context: Context, piece: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, piece))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val piece = when (surface) {
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "entries/gear"
                    NativePanelId.CSV_IMPORT -> "entries/reimburse"
                    NativePanelId.DISABLE_RECOGNITION, NativePanelId.PRIVACY -> "objects/privacy-lock"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.SHAKE_STATUS -> "objects/widget-voice"
                    NativePanelId.OFFLINE_NOTICE -> "objects/router"
                    NativePanelId.ABOUT -> "objects/ghost-red"
                    NativePanelId.LICENSES -> "entries/books"
                }
                content.rootView.findViewWithTag<LinearLayout>("mint-heading").addView(
                    art(context, piece), 0, LinearLayout.LayoutParams(dp(38), dp(36)).apply { marginEnd = dp(8) }
                )
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(14), dp(4))
            minimumHeight = dp(44)
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(-1, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(art(context, if (loading) "objects/ghost-cyan" else "objects/receipt"), dp(36), dp(34))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(80)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PelletMazeAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "objects/privacy-lock")))
}
