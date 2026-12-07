package net.ankio.ledger.ui.theme.finishlinecrown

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

internal object FinishlineCrownAppearance : NativeAppearance {
    override val id = "theme-finishline-crown"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.FinishlineCrownAppTheme
    override val canvas = 0xfff5f1fc.toInt()
    override val systemBar = 0xff8cd7ff.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbff.toInt(), surfaceBorder = 0xffe2cdeb.toInt(), shadowColor = 0x373d235a,
        headerStart = 0xffffcddf.toInt(), headerEnd = 0xffe7e4ff.toInt(), bookWellBg = 0xfff2eefa.toInt(),
        okBadgeBg = 0xff16765a.toInt(), timerStart = 0xffffbc48.toInt(), timerEnd = 0xffc7542c.toInt(),
        ink = 0xff31203f.toInt(), inkSecondary = 0xff514059.toInt(), muted = 0xff6c5a74.toInt(),
        divider = 0xffe6dceb.toInt(), expenseInk = 0xffb23739.toInt(), incomeInk = 0xff107352.toInt(),
        collapsedPillBg = 0xffffe2e6.toInt(), collapsedPillInk = 0xff982a43.toInt(),
        collapsedIncomeBg = 0xffdcf6eb.toInt(), collapsedIncomeInk = 0xff146446.toInt(),
        selectedCatStart = 0xff9550ba.toInt(), selectedCatEnd = 0xff644095.toInt(), selectedCatInk = -1,
        wellBg = 0xfff8f0fa.toInt(), wellInk = 0xff4f345f.toInt(), rippleColor = 0x297a4b92,
        bookSelectedBg = 0xffede2fb.toInt(), bookSelectedInk = 0xff633484.toInt(), bookSelectedBorder = 0xffc6a7df.toInt(),
        reimburseActiveBg = 0xffffedcf.toInt(), reimburseActiveInk = 0xff804417.toInt(), reimburseActiveBorder = 0xffe9bd78.toInt(),
        undoBg = 0xffffefb9.toInt(), undoInk = 0xff704110.toInt(),
    )

    private val models = LruCache<String, Bitmap>(10)
    private fun model(context: Context, prop: String): Bitmap = models.get(prop)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$prop.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { bitmap -> models.put(prop, bitmap) }
        }

    private fun image(context: Context, prop: String) = ImageView(context).apply {
        setImageBitmap(model(context, prop))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val prop = when (surface) {
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.CSV_IMPORT -> "reimburse"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.SHAKE_STATUS -> "review"
                    NativePanelId.DIAGNOSTICS, NativePanelId.DEBUG_CONNECTION -> "obstacle"
                    NativePanelId.ABOUT, NativePanelId.LICENSES -> "gate"
                    NativePanelId.OFFLINE_NOTICE -> "rest"
                }
                val row = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                row.addView(image(context, prop), 0, LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginEnd = dp(6) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        val colors = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(4), dp(14), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(colors.headerEnd, colors.surface, colors.headerStart)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), colors.surfaceBorder)
            }
            addView(image(context, if (loading) "review" else "reimburse"), LinearLayout.LayoutParams(dp(34), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(colors.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(74)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.FinishlineCrownAlert))
            .setIcon(BitmapDrawable(context.resources, model(context, "books")))
}
