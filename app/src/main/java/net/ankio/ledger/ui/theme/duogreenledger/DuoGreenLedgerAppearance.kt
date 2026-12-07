package net.ankio.ledger.ui.theme.duogreenledger

import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import android.text.TextUtils
import android.util.LruCache
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanel
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel

internal object DuoGreenLedgerAppearance : NativeAppearance {
    override val id = "theme-duo-green-ledger"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.DuoGreenLedgerAppTheme
    override val canvas = 0xfff6faef.toInt()
    override val systemBar = 0xffe1f5c7.toInt()
    override val darkSystemIcons = true

    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xffffffff.toInt(), surfaceBorder = 0xffbed6a9.toInt(), shadowColor = 0x34396026,
        headerStart = 0xffd9f6b7.toInt(), headerEnd = 0xfff3fce8.toInt(), bookWellBg = 0xffe8f6d7.toInt(),
        okBadgeBg = 0xff387b12.toInt(), timerStart = 0xff96d943.toInt(), timerEnd = 0xff469d19.toInt(),
        ink = 0xff1e2d18.toInt(), inkSecondary = 0xff42503a.toInt(), muted = 0xff617156.toInt(),
        divider = 0xffdce8d4.toInt(), expenseInk = 0xffb13d18.toInt(), incomeInk = 0xff277133.toInt(),
        collapsedPillBg = 0xfffff0e5.toInt(), collapsedPillInk = 0xff994019.toInt(),
        collapsedIncomeBg = 0xffe4f8d1.toInt(), collapsedIncomeInk = 0xff286423.toInt(),
        selectedCatStart = 0xff4b8c13.toInt(), selectedCatEnd = 0xff327407.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2f8ed.toInt(), wellInk = 0xff3d4f34.toInt(), rippleColor = 0x294b881a,
        bookSelectedBg = 0xffddf4c5.toInt(), bookSelectedInk = 0xff347214.toInt(), bookSelectedBorder = 0xff91c560.toInt(),
        reimburseActiveBg = 0xfffff0e2.toInt(), reimburseActiveInk = 0xffa03b11.toInt(), reimburseActiveBorder = 0xffedac7c.toInt(),
        undoBg = 0xffffe7ae.toInt(), undoInk = 0xff6b4a0e.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String): NativePanel {
        val panel = ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val mark = when (surface) {
                    NativePanelId.CSV_IMPORT -> "ledger-book"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "shield"
                    NativePanelId.DIAGNOSTICS, NativePanelId.DEBUG_CONNECTION -> "toolbox"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION -> "search"
                    NativePanelId.ABOUT, NativePanelId.LICENSES -> "widget-mark"
                    NativePanelId.OFFLINE_NOTICE -> "bird-wave"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(DuoGreenLedgerArt.image(context, mark), 0,
                    LinearLayout.LayoutParams(dp(32), dp(36)).apply { marginEnd = dp(6) })
            }
        }
        // Decorate the original controls after their action and accessibility wiring.
        return object : NativePanel by panel {
            override fun button(value: String, primary: Boolean) =
                raised(panel.button(value, primary), primary)

            override fun action(value: String, primary: Boolean, click: () -> Unit) =
                raised(panel.action(value, primary, click), primary)
        }
    }

    private fun raised(button: Button, primary: Boolean): Button = button.apply {
        val density = resources.displayMetrics.density
        val radius = 16f * density
        val depth = (3f * density).roundToInt()
        val edge = if (primary) 0xff336d13.toInt() else 0xffbfceb3.toInt()
        val top = if (primary) capsulePalette.selectedCatStart else capsulePalette.surface
        val bottom = if (primary) capsulePalette.selectedCatEnd else capsulePalette.wellBg
        fun face(a: Int, b: Int) = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(a, b)).apply {
            cornerRadius = radius
        }
        fun key(pressed: Boolean) = LayerDrawable(arrayOf(face(edge, edge), face(top, bottom))).apply {
            setLayerInset(1, 0, if (pressed) depth else 0, 0, if (pressed) 0 else depth)
        }
        val states = StateListDrawable().apply {
            addState(intArrayOf(-android.R.attr.state_enabled), face(capsulePalette.wellBg, capsulePalette.divider))
            addState(intArrayOf(android.R.attr.state_pressed), key(true))
            addState(intArrayOf(), key(false))
        }
        background = RippleDrawable(ColorStateList.valueOf(capsulePalette.rippleColor), states, face(-1, -1))
        setTextColor(ColorStateList(arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
            intArrayOf(capsulePalette.muted, if (primary) -1 else capsulePalette.ink)))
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
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(DuoGreenLedgerArt.image(context, if (loading) "search" else "bird-wave"),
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
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.DuoGreenLedgerAlert))
            .setIcon(BitmapDrawable(context.resources, DuoGreenLedgerArt.bitmap(context, "ledger-book")))
}

internal object DuoGreenLedgerArt {
    const val CATEGORY_DIR = "web/themes/theme-duo-green-ledger/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-duo-green-ledger/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun image(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
}
