package net.ankio.ledger.ui.theme.grizzcogoldenegg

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

internal object GrizzcoGoldenEggAppearance : NativeAppearance {
    override val id = "theme-grizzco-golden-egg"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.GrizzcoGoldenEggTheme
    override val canvas = 0xfffbf8f2.toInt()
    override val systemBar = 0xfffbf8f2.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf7.toInt(), surfaceBorder = 0xff45464e.toInt(), shadowColor = 0x34312d30,
        headerStart = 0xfff0f69d.toInt(), headerEnd = 0xffd0f6f3.toInt(), bookWellBg = 0xffdbf5f3.toInt(),
        okBadgeBg = 0xff176342.toInt(), timerStart = 0xffba4b14.toInt(), timerEnd = 0xff9c2b16.toInt(),
        ink = 0xff181a22.toInt(), inkSecondary = 0xff3e4149.toInt(), muted = 0xff605f66.toInt(),
        divider = 0xffd6d2c9.toInt(), expenseInk = 0xffa2351c.toInt(), incomeInk = 0xff126347.toInt(),
        collapsedPillBg = 0xffffe4d4.toInt(), collapsedPillInk = 0xff952f1a.toInt(),
        collapsedIncomeBg = 0xffd5f6df.toInt(), collapsedIncomeInk = 0xff165c3b.toInt(),
        selectedCatStart = 0xffeff53d.toInt(), selectedCatEnd = 0xffd8e907.toInt(), selectedCatInk = 0xff181a22.toInt(),
        wellBg = 0xfff2efe7.toInt(), wellInk = 0xff222635.toInt(), rippleColor = 0x302a8487,
        bookSelectedBg = 0xffcaf5ef.toInt(), bookSelectedInk = 0xff00545b.toInt(), bookSelectedBorder = 0xff327c80.toInt(),
        reimburseActiveBg = 0xffffe5d8.toInt(), reimburseActiveInk = 0xff9d331b.toInt(), reimburseActiveBorder = 0xffbe846a.toInt(),
        undoBg = 0xffeee3ff.toInt(), undoInk = 0xff523a7f.toInt(),
    )

    private fun bitmap(context: Context, name: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$name.webp").use { requireNotNull(BitmapFactory.decodeStream(it)) }

    private fun sticker(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotBlank()) {
                val art = when (surface) {
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "entries/gear"
                    NativePanelId.CSV_IMPORT -> "entries/reimburse"
                    NativePanelId.DISABLE_RECOGNITION, NativePanelId.PRIVACY -> "objects/privacy-lock"
                    NativePanelId.SHAKE_STATUS -> "objects/widget-voice"
                    NativePanelId.WECHAT_RECOGNITION -> "objects/scanner"
                    NativePanelId.OFFLINE_NOTICE -> "objects/radio"
                    NativePanelId.ABOUT -> "objects/widget-mark"
                    NativePanelId.LICENSES -> "entries/books"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(sticker(context, art), 0,
                    LinearLayout.LayoutParams(dp(40), dp(38)).apply { marginEnd = dp(8) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(46)
            setPadding(dp(6), dp(4), dp(13), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.surface)).apply {
                cornerRadius = dp(19).toFloat()
                setStroke(dp(1), capsulePalette.ink)
            }
            elevation = dp(3).toFloat()
            addView(sticker(context, if (loading) "objects/scanner" else "objects/widget-mark"),
                LinearLayout.LayoutParams(dp(39), dp(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(82)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.GrizzcoGoldenEggAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "objects/archive")))
}
