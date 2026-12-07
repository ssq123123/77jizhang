package net.ankio.ledger.ui.theme.grapevinegoldseed

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Shader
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

internal object GrapevineGoldSeedAppearance : NativeAppearance {
    override val id = "theme-grapevine-gold-seed"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = true
    override val windowStyle = R.style.GrapevineGoldSeedTheme
    override val canvas = 0xfff7e8d1.toInt()
    override val systemBar = 0xffaed4e1.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff1db.toInt(), surfaceBorder = 0xffb1895d.toInt(), shadowColor = 0x48523622,
        headerStart = 0xfff2dbb5.toInt(), headerEnd = 0xfffff3e0.toInt(), bookWellBg = 0xffe3e9e4.toInt(),
        okBadgeBg = 0xff316349.toInt(), timerStart = 0xffb67d30.toInt(), timerEnd = 0xffaa452c.toInt(),
        ink = 0xff312419.toInt(), inkSecondary = 0xff5e4636.toInt(), muted = 0xff725d49.toInt(),
        divider = 0xffd8bf9b.toInt(), expenseInk = 0xff9e341f.toInt(), incomeInk = 0xff276244.toInt(),
        collapsedPillBg = 0xfff7e0cf.toInt(), collapsedPillInk = 0xff92371e.toInt(),
        collapsedIncomeBg = 0xffdeecd8.toInt(), collapsedIncomeInk = 0xff275a40.toInt(),
        selectedCatStart = 0xff38596b.toInt(), selectedCatEnd = 0xff294758.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2e2c8.toInt(), wellInk = 0xff533e2e.toInt(), rippleColor = 0x2b896135,
        bookSelectedBg = 0xffe1e9e6.toInt(), bookSelectedInk = 0xff2c5061.toInt(), bookSelectedBorder = 0xff9eafb0.toInt(),
        reimburseActiveBg = 0xfffbe0c8.toInt(), reimburseActiveInk = 0xff89381f.toInt(), reimburseActiveBorder = 0xffcca17d.toInt(),
        undoBg = 0xfff7e8b9.toInt(), undoInk = 0xff724c1b.toInt(),
    )

    private fun bitmap(context: Context, part: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$part.webp").use { requireNotNull(BitmapFactory.decodeStream(it)) }

    private fun prop(context: Context, part: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, part))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val piece = when (surface) {
                    NativePanelId.ABOUT -> "objects/donkey"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "objects/scales"
                    NativePanelId.CSV_IMPORT -> "objects/receipt"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "objects/privacy-lock"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "objects/inkstand"
                    NativePanelId.OFFLINE_NOTICE -> "entries/books"
                    NativePanelId.LICENSES -> "entries/installment"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(prop(context, piece), 0,
                    LinearLayout.LayoutParams(dp(40), dp(37)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(46)
            setPadding(dp(8), dp(4), dp(12), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            elevation = dp(3).toFloat()
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(capsulePalette.headerEnd, capsulePalette.surface, capsulePalette.headerStart)).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(View(context).apply {
                background = BitmapDrawable(resources, bitmap(context, "ikat")).apply {
                    tileModeX = Shader.TileMode.REPEAT
                    tileModeY = Shader.TileMode.REPEAT
                }
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(4), dp(27)))
            addView(prop(context, if (loading) "objects/recognition" else "objects/receipt"),
                LinearLayout.LayoutParams(dp(34), dp(33)).apply { marginStart = dp(3) })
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
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.GrapevineGoldSeedAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "objects/lockbox")))
}
