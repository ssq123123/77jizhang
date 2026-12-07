package net.ankio.ledger.ui.theme.jadebunshop

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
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

internal object JadeBunShopAppearance : NativeAppearance {
    override val id = "theme-jade-bun-shop"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.JadeBunShopTheme
    override val canvas = 0xfff3ecdf.toInt()
    override val systemBar = 0xfffff8ec.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaed.toInt(), surfaceBorder = 0xffc3ac78.toInt(), shadowColor = 0x38574931,
        headerStart = 0xffdfe8cc.toInt(), headerEnd = 0xfffff9e5.toInt(), bookWellBg = 0xfff1e7cc.toInt(),
        okBadgeBg = 0xff416848.toInt(), timerStart = 0xffd0a367.toInt(), timerEnd = 0xffb75838.toInt(),
        ink = 0xff302a20.toInt(), inkSecondary = 0xff564b3c.toInt(), muted = 0xff716550.toInt(),
        divider = 0xffdfd1b3.toInt(), expenseInk = 0xffa44129.toInt(), incomeInk = 0xff235b3c.toInt(),
        collapsedPillBg = 0xfff7e3d1.toInt(), collapsedPillInk = 0xff914330.toInt(),
        collapsedIncomeBg = 0xffe2eddb.toInt(), collapsedIncomeInk = 0xff355f40.toInt(),
        selectedCatStart = 0xff56805b.toInt(), selectedCatEnd = 0xff345b3f.toInt(), selectedCatInk = -1,
        wellBg = 0xfff5edda.toInt(), wellInk = 0xff514837.toInt(), rippleColor = 0x29476643,
        bookSelectedBg = 0xffe2ecd7.toInt(), bookSelectedInk = 0xff315a3b.toInt(), bookSelectedBorder = 0xffb7c6a4.toInt(),
        reimburseActiveBg = 0xfff9e6cf.toInt(), reimburseActiveInk = 0xff953d28.toInt(), reimburseActiveBorder = 0xffdcb78d.toInt(),
        undoBg = 0xffeee5cf.toInt(), undoInk = 0xff705333.toInt()
    )
    private val bitmaps = LruCache<String, Bitmap>(8)

    private fun piece(context: Context, name: String): Bitmap = bitmaps.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { bitmaps.put(name, it) }
        }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val mark = when (surface) {
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.CSV_IMPORT -> "archive"
                NativePanelId.WECHAT_RECOGNITION, NativePanelId.DISABLE_RECOGNITION -> "lens"
                NativePanelId.DIAGNOSTICS, NativePanelId.DEBUG_CONNECTION -> "survey"
                NativePanelId.SHAKE_STATUS -> "phone"
                NativePanelId.OFFLINE_NOTICE -> "bell"
                NativePanelId.ABOUT, NativePanelId.LICENSES -> "ledger"
            }
            content.background = LedgerMargin(piece(context, mark), context.resources.displayMetrics.density)
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            setPadding(dp(6), dp(3), dp(15), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.headerEnd)).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(piece(context, if (loading) "lens" else "stamp"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(36), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(p.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(84)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.JadeBunShopAlert))
}

private class LedgerMargin(private val mark: Bitmap, private val density: Float) : Drawable() {
    private val brush = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val target = RectF()
    private var opacity = 255

    override fun draw(canvas: Canvas) {
        brush.color = 0xffbda573.toInt()
        brush.alpha = opacity * 2 / 3
        val x = bounds.left + density * 6
        canvas.drawRect(x, bounds.top.toFloat(), x + density, bounds.bottom.toFloat(), brush)
        val side = minOf(density * 42, bounds.width() * .16f, bounds.height() * .27f)
        val scale = side / maxOf(mark.width, mark.height)
        val right = bounds.right - density * 4
        val bottom = bounds.bottom - density * 3
        target.set(right - mark.width * scale, bottom - mark.height * scale, right, bottom)
        brush.alpha = opacity / 7
        canvas.drawBitmap(mark, null, target, brush)
    }
    override fun setAlpha(alpha: Int) { opacity = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { brush.colorFilter = colorFilter; invalidateSelf() }
    @Deprecated("Required by Drawable") override fun getOpacity() = PixelFormat.TRANSLUCENT
}
